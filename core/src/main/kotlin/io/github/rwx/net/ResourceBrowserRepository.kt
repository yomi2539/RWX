package io.github.rwx.net

import io.github.rwx.PlatformStorage
import io.github.rwx.i18n.I18n
import io.github.rwx.ui.model.ResourceBrowserItem
import io.github.rwx.ui.model.ResourceBrowserSearchPage
import io.github.rwx.ui.model.ResourceBrowserSource
import io.github.rwx.ui.model.ResourceBrowserType
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.utils.io.*
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import java.io.File
import java.net.URLDecoder
import java.nio.file.Files
import java.util.*

class ResourceBrowserRepository(
    private val storage: PlatformStorage,
    private val client: HttpClient = defaultResourceBrowserHttpClient(),
) {
    fun searchBlocking(
        source: ResourceBrowserSource,
        type: ResourceBrowserType,
        page: Int,
        keyword: String,
    ): Result<ResourceBrowserSearchPage> =
        runCatching {
            runBlocking {
                when (source) {
                    ResourceBrowserSource.RtsBoxSearch -> searchRtsBox(type, page, keyword).rtsBoxPage(page)
                    ResourceBrowserSource.RtsBoxWeeklyDownloads -> searchWeeklyDownloads(type, page).rtsBoxPage(page)
                    ResourceBrowserSource.SteamWorkshop -> searchWorkshop(type, page, keyword)
                }
            }
        }

    suspend fun download(
        item: ResourceBrowserItem,
        progress: (Float) -> Unit,
    ): Result<File> =
        runCatching {
            val url = if (item.workshopAssetId != null) {
                workshopDownloadUrl(item.workshopAssetId)
            } else {
                Url(requireNotNull(item.downloadUrl) { "Missing download URL" })
            }
            client.prepareGet(url) {
                timeout {
                    requestTimeoutMillis = RESOURCE_BROWSER_DOWNLOAD_TIMEOUT_MS
                    connectTimeoutMillis = RESOURCE_BROWSER_TIMEOUT_MS
                    socketTimeoutMillis = RESOURCE_BROWSER_DOWNLOAD_SOCKET_TIMEOUT_MS
                }
            }.execute { response ->
                check(response.status.isSuccess()) { "Download failed (HTTP ${response.status.value})" }
                saveDownload(item, response, progress)
            }
        }.onFailure {
            progress(-1.0f)
        }

    private suspend fun searchRtsBox(
        type: ResourceBrowserType,
        page: Int,
        keyword: String,
    ): List<ResourceBrowserItem> {
        val text = client.post(RTSBOX_SEARCH_URL) {
            setBody(
                FormDataContent(
                    Parameters.build {
                        append("bbs_id", if (type == ResourceBrowserType.Mod) "4" else "5")
                        append("keyword", keyword)
                        append("page", page.coerceAtLeast(1).toString())
                    }
                )
            )
        }.bodyAsText()
        val root = Json.parseToJsonElement(text).jsonObject
        val data = root["data"] as? JsonArray ?: return emptyList()
        return data.mapIndexedNotNull { index, element ->
            val info = element.jsonObjectOrNull() ?: return@mapIndexedNotNull null
            val title = info.string("title")?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
            ResourceBrowserItem(
                id = "rtsbox-search-${type.name}-$page-$index-${title.hashCode()}",
                title = title,
                type = type,
                sourceName = ResourceBrowserSource.RtsBoxSearch.displayName,
                bbsUrl = info.string("bbsurl"),
                imageUrl = info.string("img")?.resourcePreviewUrl(),
                downloadUrl = info.firstString("downurl", "file_url", "download_url", "downloadUrl"),
                downloadCount = info.firstInt("download_num", "downloadNum", "download", "downnum", "downloads"),
            )
        }
    }

    private suspend fun searchWeeklyDownloads(
        type: ResourceBrowserType,
        page: Int,
    ): List<ResourceBrowserItem> {
        val text = client.post(RTSBOX_WEEKLY_DOWNLOADS_URL) {
            setBody(
                FormDataContent(
                    Parameters.build {
                        append("catID", if (type == ResourceBrowserType.Mod) "mod" else "map")
                        append("type", "WeekDownload")
                        append("page", page.coerceAtLeast(1).toString())
                    }
                )
            )
        }.bodyAsText()
        val data = Json.parseToJsonElement(text).jsonArray
        return data.mapNotNull { element ->
            val info = element.jsonObjectOrNull() ?: return@mapNotNull null
            val postId = info.int("postID") ?: return@mapNotNull null
            val title = info.string("title")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            ResourceBrowserItem(
                id = "rtsbox-weekly-${type.name}-$postId",
                title = title,
                type = type,
                sourceName = ResourceBrowserSource.RtsBoxWeeklyDownloads.displayName,
                bbsUrl = "https://www.rtsbox.cn/$postId.html",
                imageUrl = info.string("img_url")?.resourcePreviewUrl(),
                downloadUrl = info.firstString("file_url", "downurl", "download_url", "downloadUrl"),
                downloadCount = info.firstInt("download_num", "downloadNum", "download", "downnum", "downloads"),
            )
        }
    }

    private suspend fun searchWorkshop(
        type: ResourceBrowserType,
        page: Int,
        keyword: String,
    ): ResourceBrowserSearchPage {
        val category = when (type) {
            ResourceBrowserType.Mod -> WORKSHOP_MOD_CATEGORY
            ResourceBrowserType.Map -> WORKSHOP_MAP_CATEGORY
        }
        var currentPage = page.coerceAtLeast(1)
        do {
            val data = client.get("$WORKSHOP_API/assets/browse") {
                parameter("category_id", category)
                parameter("current_page", currentPage)
                if (keyword.isNotBlank()) {
                    parameter("query", keyword.take(100))
                    parameter("search_mode", "lexical")
                }
            }.workshopData()
            val entries = data["items"] as? JsonArray ?: error("Invalid Steam Workshop items")
            val totalPages = (data["pagination"] as? JsonObject)?.int("total_pages")
                ?: error("Invalid Steam Workshop pagination")
            val items = entries.mapNotNull { (it as? JsonObject)?.workshopItem(type) }
            val nextPage = (currentPage + 1).takeIf { currentPage < totalPages }
            if (items.isNotEmpty() || nextPage == null) return ResourceBrowserSearchPage(items, nextPage)
            currentPage = nextPage
        } while (true)
    }

    private suspend fun workshopDownloadUrl(assetId: String): Url {
        val data = client.get("$WORKSHOP_API/assets/$assetId/download") {
            parameter("lang", if (I18n.currentLocale.language == "zh") "zh-CN" else "original")
        }.workshopData()
        val url = data.string("download_url")?.let(::Url)
        check(url?.protocol == URLProtocol.HTTPS && url.host.isNotBlank()) { "Invalid Steam Workshop download URL" }
        return url
    }

    private suspend fun saveDownload(item: ResourceBrowserItem, response: HttpResponse, progress: (Float) -> Unit): File {
        val fileName = if (item.workshopAssetId != null) response.workshopFileName(item) else response.downloadFileName(item)
        val root = if (item.type == ResourceBrowserType.Map && fileName.endsWith(".tmx", ignoreCase = true)) {
            storage.mapsDir.file
        } else {
            storage.unitsDir.file
        }
        root.mkdirs()
        val temporary = File.createTempFile(".download-", ".part", root)
        try {
            val contentLength = response.contentLength()
            val channel = response.bodyAsChannel()
            var downloaded = 0L
            val buffer = ByteArray(DOWNLOAD_BUFFER_SIZE)
            temporary.outputStream().buffered().use { output ->
                while (true) {
                    val read = channel.readAvailable(buffer, 0, buffer.size)
                    if (read == -1) break
                    if (read == 0) continue
                    output.write(buffer, 0, read)
                    downloaded += read
                    if (contentLength != null && contentLength > 0L) {
                        progress((downloaded.toFloat() / contentLength).coerceIn(0.0f, 1.0f))
                    }
                }
            }
            check(downloaded > 0 && (contentLength == null || downloaded == contentLength)) { "Incomplete download" }
            currentCoroutineContext().ensureActive()
            val target = synchronized(this) {
                uniqueDestination(root, fileName).also { Files.move(temporary.toPath(), it.toPath()) }
            }
            progress(1.0f)
            return target
        } finally {
            temporary.delete()
        }
    }
}

private suspend fun HttpResponse.workshopData(): JsonObject {
    check(status.isSuccess()) { "Steam Workshop request failed (HTTP ${status.value})" }
    val response = Json.parseToJsonElement(bodyAsText()).jsonObject
    check(response.int("code") == 200) { "Steam Workshop request failed" }
    return response["data"] as? JsonObject ?: error("Invalid Steam Workshop response")
}

private fun JsonObject.workshopItem(type: ResourceBrowserType): ResourceBrowserItem? {
    val metadata = this["metadata"] as? JsonObject ?: return null
    val publishedId = metadata.string("steam_workshop_id")?.takeIf { it.toULongOrNull() != null } ?: return null
    val title = workshopText("title") ?: return null
    val stats = this["stats"] as? JsonObject
    val assetId = string("id")?.takeIf { runCatching { UUID.fromString(it).toString() == it }.getOrDefault(false) }
    return ResourceBrowserItem(
        id = "steam-workshop-$publishedId",
        title = title,
        type = type,
        sourceName = ResourceBrowserSource.SteamWorkshop.displayName,
        description = workshopText("description"),
        downloadCount = stats?.int("downloads_count"),
        bbsUrl = "https://steamcommunity.com/sharedfiles/filedetails/?id=$publishedId",
        version = string("version"),
        author = metadata.string("steam_author"),
        imageUrl = string("cover_url"),
        workshopAssetId = assetId.takeIf { string("file_id") != null },
    )
}

private fun JsonObject.workshopText(key: String): String? {
    val translations = this[key] as? JsonObject ?: return string(key)
    return translations.firstString(if (I18n.currentLocale.language == "zh") "zh" else "en", "en", "zh")
}

private fun HttpResponse.workshopFileName(item: ResourceBrowserItem): String {
    val extension = request.url.encodedPath.substringAfterLast('/').substringAfterLast('.', "").lowercase(Locale.ROOT)
    val installedExtension = when {
        extension in item.type.allowedExtensions -> extension
        item.type == ResourceBrowserType.Map && extension in setOf("rwmod", "zip") -> "rwmod"
        else -> error("Unsupported Steam Workshop file type")
    }
    val name = item.title.safeResourceFileName()
        .take(60)
        .trimEnd { it == '.' || it == ' ' || it.isHighSurrogate() }
        .ifBlank { "resource" }
    val safeName = if (WINDOWS_DEVICE_NAME.matches(name.substringBefore('.').trimEnd())) "_$name" else name
    return "$safeName.$installedExtension"
}

private fun defaultResourceBrowserHttpClient(): HttpClient =
    HttpClient(CIO) {
        install(HttpTimeout) {
            requestTimeoutMillis = RESOURCE_BROWSER_TIMEOUT_MS
            connectTimeoutMillis = RESOURCE_BROWSER_TIMEOUT_MS
            socketTimeoutMillis = RESOURCE_BROWSER_TIMEOUT_MS
        }
    }

private fun List<ResourceBrowserItem>.rtsBoxPage(page: Int): ResourceBrowserSearchPage =
    ResourceBrowserSearchPage(this, (page.coerceAtLeast(1) + 1).takeIf { isNotEmpty() })

private fun JsonElement.jsonObjectOrNull(): JsonObject? = this as? JsonObject

private fun JsonObject.string(name: String): String? =
    (this[name] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }

private fun JsonObject.int(name: String): Int? =
    (this[name] as? JsonPrimitive)?.intOrNull

private fun JsonObject.firstString(vararg names: String): String? =
    names.firstNotNullOfOrNull { string(it) }

private fun JsonObject.firstInt(vararg names: String): Int? =
    names.firstNotNullOfOrNull { int(it) }

private fun String.resourcePreviewUrl(): String =
    removeSuffix("!webp")

private fun HttpResponse.downloadFileName(item: ResourceBrowserItem): String {
    val dispositionName = headers["Content-Disposition"]?.let(::contentDispositionFileName)
    val urlName = request.url.encodedPath.substringAfterLast('/').substringBefore('?').takeIf { it.isNotBlank() }
    val decoded = (dispositionName ?: urlName)
        ?.let { runCatching { URLDecoder.decode(it, Charsets.UTF_8.name()) }.getOrDefault(it) }
        ?.substringBefore('?')
        ?.takeIf { it.isNotBlank() }
    val safeDecoded = decoded?.safeResourceFileName()
    if (safeDecoded != null && safeDecoded.extensionFor(item.type) != null) {
        return safeDecoded
    }

    val extension = safeDecoded?.extensionFor(item.type) ?: item.type.defaultExtension
    return "${item.title.safeResourceFileName().substringBeforeLast('.', item.title.safeResourceFileName())}.$extension"
}

private fun contentDispositionFileName(value: String): String? {
    val parts = value.split(';').map { it.trim() }
    val encoded = parts.firstOrNull { it.startsWith("filename*=", ignoreCase = true) }
        ?.substringAfter('=')
        ?.substringAfter("''")
        ?.trim('"')
        ?.takeIf { it.isNotBlank() }
    if (encoded != null) return encoded
    return parts.firstOrNull { it.startsWith("filename=", ignoreCase = true) }
        ?.substringAfter('=')
        ?.trim('"')
        ?.takeIf { it.isNotBlank() }
}

private fun String.safeResourceFileName(): String =
    replace(Regex("""[\\/:*?"<>|\p{Cntrl}]"""), "_").trim().ifBlank { "resource" }

private fun String.extensionFor(type: ResourceBrowserType): String? {
    val extension = substringAfterLast('.', "").lowercase(Locale.ROOT).takeIf { it.isNotBlank() } ?: return null
    return extension.takeIf { it in type.allowedExtensions }
}

private val ResourceBrowserType.defaultExtension: String
    get() = when (this) {
        ResourceBrowserType.Mod -> "rwmod"
        ResourceBrowserType.Map -> "tmx"
    }

private val ResourceBrowserType.allowedExtensions: Set<String>
    get() = when (this) {
        ResourceBrowserType.Mod -> setOf("rwmod", "zip", "jar", "ini")
        ResourceBrowserType.Map -> setOf("tmx")
    }

private fun uniqueDestination(root: File, fileName: String): File {
    val first = File(root, fileName)
    if (!first.exists()) return first
    val base = first.nameWithoutExtension.ifBlank { first.name }
    val extension = first.extension.takeIf { it.isNotBlank() }?.let { ".$it" }.orEmpty()
    for (index in 1..999) {
        val candidate = File(root, "$base-$index$extension")
        if (!candidate.exists()) return candidate
    }
    return File(root, "$base-${System.currentTimeMillis()}$extension")
}

private const val RESOURCE_BROWSER_TIMEOUT_MS: Long = 10000L
private const val RESOURCE_BROWSER_DOWNLOAD_TIMEOUT_MS: Long = 10 * 60 * 1000L
private const val RESOURCE_BROWSER_DOWNLOAD_SOCKET_TIMEOUT_MS: Long = 60 * 1000L
private const val DOWNLOAD_BUFFER_SIZE: Int = 64 * 1024
private const val RTSBOX_SEARCH_URL = "https://www.rtsbox.cn/api/search_bbs.php"
private const val RTSBOX_WEEKLY_DOWNLOADS_URL = "https://www.rtsbox.cn/api/lt_api/data.php"
private const val WORKSHOP_API = "https://rw-api.denox.cc"
private const val WORKSHOP_MOD_CATEGORY = "59aa3466-6b2e-44e0-a6af-a28b151b383c"
private const val WORKSHOP_MAP_CATEGORY = "0c507fb9-2347-4f89-b074-38a6bf4aa346"
private val WINDOWS_DEVICE_NAME = Regex("""CON|PRN|AUX|NUL|COM[1-9¹²³]|LPT[1-9¹²³]""", RegexOption.IGNORE_CASE)
