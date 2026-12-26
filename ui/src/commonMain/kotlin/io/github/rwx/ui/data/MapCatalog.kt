package io.github.rwx.ui.data

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.GameSaver
import com.corrodinggames.rts.gameFramework.file.FileHelper
import io.github.rwx.PlatformStorage
import io.github.rwx.p2p.MapFeatureDetector
import io.github.rwx.ui.model.LevelSelectMode
import io.github.rwx.ui.model.MapEntry
import java.io.File

class MapCatalog(
    val mode: LevelSelectMode,
    private val storage: PlatformStorage,
    private val savedGamesDirectory: () -> File = {
        GameSaver.getSaveFile("", "saves/", false)
    },
    private val customMapPathsProvider: (() -> List<String>)? = null,

    ) : MapCatalogSource {
    @Volatile
    private var builtInItems: List<MapEntry>? = null

    override fun items(): List<MapEntry> {
        if (mode == LevelSelectMode.SavedGames) {
            return savedGameItems()
        }
        if (mode == LevelSelectMode.CustomMaps) {
            return customMapItems()
        }
        builtInItems?.let { return it }
        return synchronized(this) {
            builtInItems ?: builtInMapItems().also { builtInItems = it }
        }
    }

    override fun invalidateCache() {
        synchronized(this) {
            builtInItems = null
        }
    }

    private fun builtInMapItems(): List<MapEntry> {
        val prefix = "maps/${requireNotNull(mode.assetSubdir)}"
        val all = storage.listAssets(prefix)
            .map { it.replace('\\', '/').trim('/') }
        val lowerIndex = HashMap<String, String>(all.size)
        for (path in all) {
            lowerIndex.getOrPut(path.lowercase()) { path }
        }
        return all.asSequence()
            .filter { it.endsWith(".tmx") }
            .sortedBy { it.substringAfterLast('/') }
            .map { mapPath ->
                val preview = findBuiltInPreview(mapPath, lowerIndex)
                MapEntry.cachePreview(mapPath, preview)
                val fileName = mapPath.substringAfterLast('/')
                MapEntry(
                    mapAssetPath = mapPath,
                    type = mode,
                    playerCount = playerCount(fileName),
                    requiredRwxFeatures = MapFeatureDetector.requiredFeaturesForMap(mapPath),
                    previewOverride = preview,
                    hasSiblingIndex = true,
                )
            }
            .toList()
    }

    private fun findBuiltInPreview(tmxPath: String, lowerIndex: Map<String, String>): String? {
        val base = tmxPath.removeSuffix(".tmx")
        for (suffix in SIBLING_PREVIEW_SUFFIXES) {
            lowerIndex[(base + "_map" + suffix).lowercase()]?.let { return it }
        }
        return null
    }

    private fun customMapItems(): List<MapEntry> {
        val providerPaths = customMapPathsProvider?.invoke()
        if (providerPaths != null) {
            val distinctSorted = providerPaths.distinct().sortedBy { it.lowercase() }
            val dirSiblings = HashMap<String, Set<String>>()
            for (path in distinctSorted) {
                val dir = path.substringBeforeLast('/', "")
                dirSiblings.getOrPut(dir) {
                    if (dir.isEmpty()) emptySet()
                    else runCatching { FileHelper.listFiles(dir)?.toSet() }.getOrNull() ?: emptySet()
                }
            }
            val fileMaps = distinctSorted
                .map { path -> engineCustomMapEntry(path, dirSiblings[path.substringBeforeLast('/', "")]) }
            return fileMaps + modMapItems()
        }
        val fileMaps = engineCustomMapPaths(ENGINE_CUSTOM_MAP_ROOT, depth = 0)
            .distinctBy { it.first }
            .sortedBy { it.first.lowercase() }
            .map { [mapPath, siblings] -> engineCustomMapEntry(mapPath, siblings) }
        return fileMaps + modMapItems()
    }

    private fun engineCustomMapPaths(folder: String, depth: Int): List<Pair<String, Set<String>>> {
        if (depth > MAX_CUSTOM_MAP_SCAN_DEPTH) return emptyList()
        val entries = runCatching { FileHelper.listFiles(folder) }.getOrNull() ?: return emptyList()
        val siblingSet: Set<String> = entries.toSet()
        val result = mutableListOf<Pair<String, Set<String>>>()
        for (entry in entries) {
            if (entry.startsWith('.')) continue
            val childPath = folder.trimEnd('/') + "/" + entry
            if (entry.endsWith(".tmx", ignoreCase = true)) {
                result += childPath to siblingSet
            } else if (runCatching { FileHelper.isDirectory(childPath) }.getOrDefault(false)) {
                result += engineCustomMapPaths(childPath, depth + 1)
            }
        }
        return result
    }

    private fun engineCustomMapEntry(mapPath: String, siblingNames: Set<String>? = null): MapEntry {
        val fileName = mapPath.substringAfterLast('/')
        val siblingPreview = if (siblingNames != null) {
            resolveSiblingPreview(mapPath, siblingNames)
        } else {
            null
        }
        if (siblingNames != null) {
            MapEntry.cachePreview(mapPath, siblingPreview)
        }
        return MapEntry(
            mapAssetPath = mapPath,
            type = mode,
            playerCount = playerCount(fileName),
            requiredRwxFeatures = MapFeatureDetector.requiredFeaturesForMap(mapPath),
            previewOverride = siblingPreview,
            hasSiblingIndex = siblingNames != null,
        )
    }

    private fun resolveSiblingPreview(mapPath: String, siblingNames: Set<String>): String? {
        val cleanMapPath = mapPath.stripMergedTag()
        val fileName = cleanMapPath.substringAfterLast('/')
        if (fileName.length < 4) return null
        val fileBase = fileName.substring(0, fileName.length - 4)
        val dirPrefix = cleanMapPath.substringBeforeLast('/', "")
        val prefix = if (dirPrefix.isEmpty()) "" else dirPrefix + "/"
        val cleanSiblings = siblingNames.map { it.stripMergedTag().substringAfterLast('/') }
        for (suffix in SIBLING_PREVIEW_SUFFIXES) {
            val candidate = fileBase + "_map" + suffix
            val realName = cleanSiblings.firstOrNull { it.equals(candidate, ignoreCase = true) }
            if (realName != null) return prefix + realName
        }
        return null
    }

    private fun String.stripMergedTag(): String {
        var result = this
        for (tag in MERGED_PATH_TAGS) {
            result = result.replace(tag, "")
        }
        return result
    }

    private fun savedGameItems(): List<MapEntry> {
        val saveRoot = savedGamesDirectory()
        val rootPath = saveRoot.absolutePath
        return FileHelper.listFiles(rootPath)
            ?.asSequence()
            ?.filter { it.endsWith(".rwsave", ignoreCase = true) }
            ?.map { name ->
                val path = rootPath.trimEnd('/', '\\') + "/" + name
                MapEntry(
                    mapAssetPath = path,
                    playerCount = null,
                    type = LevelSelectMode.SavedGames
                ) to FileHelper.getLastModified(path)
            }
            ?.sortedByDescending { [_, modifiedAt] -> modifiedAt }
            ?.map { [entry, _] -> entry }
            ?.toList()
            ?: emptyList()
    }

    private fun modMapItems(): List<MapEntry> {
        val manager = GameEngine.getInstance()?.modManager ?: return emptyList()
        val entries = manager.addExtraMapsForPath(null, CUSTOM_LEVELS_DIR) ?: return emptyList()
        return entries
            .filter { it.startsWith(MOD_PATH_PREFIX) }
            .map {
                val mapPath = "$CUSTOM_LEVELS_DIR/$it"
                val directory = mapPath.substringBeforeLast('/', "")
                val siblingNames = runCatching { FileHelper.listFiles(directory)?.toSet() }.getOrNull()
                engineCustomMapEntry(mapPath, siblingNames)
            }
    }

    override fun mapEntry(mapAssetPath: String): MapEntry {
        val fileName = mapAssetPath.substringAfterLast('/')
        return MapEntry(
            mapAssetPath = mapAssetPath,
            type = mode,
            playerCount = playerCount(fileName),
            requiredRwxFeatures = MapFeatureDetector.requiredFeaturesForMap(mapAssetPath),
            previewOverride = MapEntry.cachedPreview(mapAssetPath),
            hasSiblingIndex = true,
        )
    }

    companion object {
        private const val MAX_CUSTOM_MAP_SCAN_DEPTH: Int = 8
        private const val ENGINE_CUSTOM_MAP_ROOT: String = "/SD/rustedWarfare/maps"

        /** `LevelGroupSelectActivity.customLevelsDir` — the path mod maps get registered against. */
        private const val CUSTOM_LEVELS_DIR: String = "/SD/rusted_warfare_maps"
        private const val MOD_PATH_PREFIX: String = "MOD|"

        private val SIBLING_PREVIEW_SUFFIXES: List<String> = listOf(".png", ".jpg", ".jpeg")

        private val MERGED_PATH_TAGS: List<String> = listOf(
            "[INTERNAL-PATH]/",
            "[EXTERNAL-PATH]/",
            "[NULL-PATH]/",
            "[INTERNAL-PATH]",
            "[EXTERNAL-PATH]",
            "[NULL-PATH]",
        )

        private val playerCountRegex = Regex("""p(\d+)|(\d+)p""", RegexOption.IGNORE_CASE)

        fun playerCount(fileName: String): Int? {
            val match = playerCountRegex.find(fileName) ?: return null
            return (match.groupValues.getOrNull(1)?.takeIf { it.isNotEmpty() }
                ?: match.groupValues.getOrNull(2))?.toIntOrNull()
        }
    }
}

interface MapCatalogSource {
    fun items(): List<MapEntry>
    fun mapEntry(mapAssetPath: String): MapEntry
    fun invalidateCache() {}
}

interface MapCatalogFactory {
    fun create(mode: LevelSelectMode): MapCatalogSource

    /** Drops any cached built-in map lists so the next [create] re-scans (e.g. after a mod reload). */
    fun invalidateCaches() {}
}
