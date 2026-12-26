package io.github.rwx.ui.model

import io.github.rwx.i18n.I18n
import io.github.rwx.i18n.I18nText
import io.github.rwx.mod.registry.GameModeRegistry
import io.github.rwx.ui.PageRoute


enum class LevelSelectMode(
    private val text: I18nText,
    val assetSubdir: String?,
) {
    Campaign(I18n.singleplayer.campaign, "normal"),
    Skirmish(I18n.singleplayer.skirmish, "skirmish"),
    Challenge(I18n.singleplayer.challenge, "challenge"),
    Survival(I18n.singleplayer.survival, "survival"),
    CustomMaps(I18n.singleplayer.customMaps, null),
    SavedGames(I18n.singleplayer.loadSave, null),
    ;

    val label: String
        get() = text()

    override fun toString(): String = label
}

data class MapEntry(
    val mapAssetPath: String,
    val playerCount: Int? = null,
    val requiredRwxFeatures: List<String> = emptyList(),
    val type: LevelSelectMode = LevelSelectMode.Skirmish,
    val previewOverride: String? = null,
    val hasSiblingIndex: Boolean = false,
) {
    val previewAssetPath: String? =
        if (type == LevelSelectMode.SavedGames) {
            null
        } else if (hasSiblingIndex) {
            previewOverride
        } else {
            previewOverride ?: cachedPreview(mapAssetPath)
        }
    val fileName: String
        get() = mapAssetPath.trimEnd('/', '\\').substringAfterLast('/')
    val displayName: String
        get() = displayName(fileName)
    val isSavedGame: Boolean get() = type == LevelSelectMode.SavedGames
    val isScriptedScenario: Boolean
        get() = type in listOf(LevelSelectMode.Campaign, LevelSelectMode.Challenge, LevelSelectMode.Survival)

    companion object {
        private val previewCacheLock = Any()
        private val previewCache = HashMap<String, String?>()

        internal fun cachedPreview(mapPath: String): String? = synchronized(previewCacheLock) {
            if (previewCache.containsKey(mapPath)) previewCache[mapPath] else null
        }

        internal fun cachePreview(mapPath: String, preview: String?) = synchronized(previewCacheLock) {
            previewCache[mapPath] = preview
        }

        private val leadingPlayerTagRegex = Regex("""^\[(?:z;)?[po]\d+]\s*""", RegexOption.IGNORE_CASE)
        private val sortPrefixRegex = Regex("""^[a-z]\d+;""", RegexOption.IGNORE_CASE)
        private val whitespaceRegex = Regex("""\s+""")

        /** Strip the sort prefix (e.g. "l030;") and replace underscores with spaces. */
        fun displayName(fileName: String): String {
            val withoutExt = fileName.removeSuffix(".tmx")
            val afterPrefix = withoutExt.replace(sortPrefixRegex, "")
            return afterPrefix
                .replace(leadingPlayerTagRegex, "")
                .replace('_', ' ')
                .replace(whitespaceRegex, " ")
                .trim()
        }
    }
}

data class LevelSelectFilterOption(
    val label: String,
    val playerCount: Int? = null,
    val rwxOnly: Boolean = false,
) {
    override fun toString(): String = label

    companion object {
        val All: LevelSelectFilterOption
            get() = LevelSelectFilterOption(I18n.levelselect.filter.all())
    }
}

enum class LevelSelectSortOption(private val text: I18nText) {
    Default(I18n.levelselect.sort.default),
    Name(I18n.levelselect.sort.name),
    Players(I18n.levelselect.sort.players),
    ;

    override fun toString(): String = text()
}

object LevelSelectMapBrowser {
    fun filterOptions(maps: List<MapEntry>): List<LevelSelectFilterOption> {
        val playerCounts = maps.mapNotNull { it.playerCount }.distinct().sorted()
        return buildList {
            addAll(listOf(LevelSelectFilterOption.All))
            playerCounts.mapTo(this) { count -> LevelSelectFilterOption("$count ${I18n.levelselect.players()}", count) }
            addAll(listOf(LevelSelectFilterOption(I18n.levelselect.filter.rwxModes(), rwxOnly = true)))
        }
    }

    fun visibleMaps(
        maps: List<MapEntry>,
        query: String,
        filter: LevelSelectFilterOption,
        sort: LevelSelectSortOption,
    ): List<MapEntry> {
        val trimmedQuery = query.trim()
        val textFiltered = if (trimmedQuery.isBlank()) {
            maps
        } else {
            maps.filter {
                it.displayName.contains(trimmedQuery, ignoreCase = true) ||
                        it.fileName.contains(trimmedQuery, ignoreCase = true)
            }
        }
        val filtered = when {
            filter.rwxOnly -> textFiltered.filter { it.requiredRwxFeatures.isNotEmpty() }
            filter.playerCount != null -> textFiltered.filter { it.playerCount == filter.playerCount }
            else -> textFiltered
        }

        return when (sort) {
            LevelSelectSortOption.Default -> filtered
            LevelSelectSortOption.Name -> filtered.sortedBy { it.displayName.lowercase() }
            LevelSelectSortOption.Players -> filtered.sortedWith(
                compareBy<MapEntry> { it.playerCount ?: Int.MAX_VALUE }
                    .thenBy { it.displayName.lowercase() }
            )
        }
    }
}



fun MapEntry.playerLabel(): String =
    if (isSavedGame) {
        I18n.singleplayer.loadSave()
    } else {
        CompatibilityLabel() ?: playerCount?.let { "${it}p" } ?: I18n.levelselect.scenario()
    }


fun MapEntry.ModeLabel(): String? = requiredRwxFeatures.ModeLabel()

fun MapEntry.CompatibilityLabel(): String? =
    ModeLabel()?.let { "${I18n.levelselect.compatibility.singlePlayer()} / ${I18n.levelselect.compatibility.p2p()}" }

fun List<String>.ModeLabel(): String? =
    firstOrNull { it.startsWith("mode:") }
            ?.substringAfter("mode:")
            ?.takeIf { it.isNotBlank() }
        ?.let { id ->
            GameModeRegistry.displayName(id)?.resolve(I18n.currentLocale.toLanguageTag())
        }



fun interface LevelSelectActionHandler {
    fun onAction(action: LevelSelectAction)
}

sealed interface LevelSelectAction {
    data class SelectMap(val map: MapEntry) : LevelSelectAction
    data class SelectMode(val mode: LevelSelectMode) : LevelSelectAction
    data object Back : LevelSelectAction
}

sealed interface LevelSelectOutcome {
    data class Navigate(val screen: PageRoute) : LevelSelectOutcome
    data class StartGame(val map: MapEntry) : LevelSelectOutcome
}

object LevelSelectNavigation {
    fun outcomeFor(action: LevelSelectAction): LevelSelectOutcome = when (action) {
        is LevelSelectAction.SelectMap -> LevelSelectOutcome.StartGame(action.map)
        is LevelSelectAction.SelectMode -> LevelSelectOutcome.Navigate(PageRoute.LevelSelect)
        LevelSelectAction.Back -> LevelSelectOutcome.Navigate(PageRoute.MainMenu)
    }
}
