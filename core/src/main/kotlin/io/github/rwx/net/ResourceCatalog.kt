package io.github.rwx.net

enum class ResourceType { Mod, Map }

enum class ResourceSource { RtsBoxSearch, RtsBoxWeeklyDownloads, SteamWorkshop }

data class ResourceItem(
    val id: String,
    val title: String,
    val type: ResourceType,
    val sourceName: String,
    val description: String? = null,
    val downloadCount: Int? = null,
    val bbsUrl: String? = null,
    val downloadUrl: String? = null,
    val version: String? = null,
    val author: String? = null,
    val imageUrl: String? = null,
    val workshopAssetId: String? = null,
) {
    val canDownload: Boolean
        get() = !downloadUrl.isNullOrBlank() || workshopAssetId != null
}

data class ResourcePage(
    val items: List<ResourceItem>,
    val nextPage: Int?,
)

