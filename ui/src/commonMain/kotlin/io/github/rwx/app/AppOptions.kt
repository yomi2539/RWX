package io.github.rwx.app

import io.github.rwx.ui.*
import io.github.rwx.ui.model.LevelSelectMode
import io.github.rwx.ui.model.SettingsPage

data class AppOptions(
    val initialTarget: LaunchTarget = LaunchTarget.Page(PageRoute.MainMenu),
    val colorSchemeId: ColorSchemeId = ColorSchemeRegistry.defaultSchemeId,
    val levelSelectMode: LevelSelectMode? = null,
    val showDemoDialog: Boolean = false,
    val settingsPage: SettingsPage? = null,
    val autoStartSinglePlayerFromUi: Boolean = false,
    val autoStartBattleRoom: Boolean = false,
    val autoStartBattleRoomTwice: Boolean = false,
    val autoReturnMainMenuAfterGameReady: Boolean = false,
    val joinServer: String? = null,
    val isDesktop: Boolean = false,
    val noSteam: Boolean = false,
    val backendId: String? = null,
    val autoReplay: String? = null,
    val headlessMapPath: String? = null,
    val headlessTickLimit: Int? = null,
) {
    val headless: Boolean get() = backendId == "headless"

    companion object {
        private const val SCREEN_PREFIX = "--screen="
        private const val COLOR_SCHEME_PREFIX = "--color-scheme="
        private const val LEVEL_MODE_PREFIX = "--level-mode="
        private const val DEMO_DIALOG_ARG = "--demo-dialog"
        private const val NO_STEAM_ARG = "--no-steam"
        private const val SETTINGS_PAGE_PREFIX = "--settings-page="
        private const val AUTO_START_SINGLE_PLAYER_UI_ARG = "--auto-start-singleplayer-ui"
        private const val AUTO_START_BATTLE_ROOM_ARG = "--auto-start-battleroom"
        private const val AUTO_START_BATTLE_ROOM_TWICE_ARG = "--auto-start-battleroom-twice"
        private const val AUTO_RETURN_MAIN_MENU_AFTER_GAME_READY_ARG = "--auto-return-main-menu-after-game-ready"
        private const val JOIN_SERVER_PREFIX = "--join-server="
        private const val BACKEND_PREFIX = "--render-backend="
        private const val AUTO_REPLAY_PREFIX = "--auto-replay="
        private const val HEADLESS_ARG = "--headless"
        private const val MAP_PREFIX = "--map="
        private const val TICKS_PREFIX = "--ticks="

        private val screensByArgument = mapOf(
            "main-menu" to LaunchTarget.Page(PageRoute.MainMenu),
            "single-player" to LaunchTarget.Page(PageRoute.MainMenu),
            "level-select" to LaunchTarget.Page(PageRoute.LevelSelect),
            "replay-select" to LaunchTarget.Page(PageRoute.ReplaySelect),
            "replays" to LaunchTarget.Page(PageRoute.ReplaySelect),
            "settings" to LaunchTarget.Page(PageRoute.Settings),
            "loading" to LaunchTarget.Page(PageRoute.MainMenu),
            "in-game" to LaunchTarget.Game,
            "multiplayer" to LaunchTarget.Page(PageRoute.Multiplayer),
            "mods" to LaunchTarget.Page(PageRoute.Mods),
            "resource-browser" to LaunchTarget.Page(PageRoute.ResourceBrowser),
            "resources" to LaunchTarget.Page(PageRoute.ResourceBrowser),
            "battleroom" to LaunchTarget.Page(PageRoute.BattleRoom),
        )
        private val levelModesByArgument = mapOf(
            "campaign" to LevelSelectMode.Campaign,
            "skirmish" to LevelSelectMode.Skirmish,
            "challenge" to LevelSelectMode.Challenge,
            "survival" to LevelSelectMode.Survival,
            "custom" to LevelSelectMode.CustomMaps,
            "custom-maps" to LevelSelectMode.CustomMaps,
        )
        private val settingsPagesByArgument = mapOf(
            "display" to SettingsPage.Display,
            "audio" to SettingsPage.Audio,
            "gameplay" to SettingsPage.Gameplay,
            "keys" to SettingsPage.KeyBindings,
            "keybindings" to SettingsPage.KeyBindings,
            "key-bindings" to SettingsPage.KeyBindings,
            "theme" to SettingsPage.Theme,
        )

        fun parseArgs(args: Array<String>, isDesktop: Boolean = false): AppOptions {
            var initialTarget: LaunchTarget = LaunchTarget.Page(PageRoute.MainMenu)
            var colorSchemeId = ColorSchemeRegistry.defaultSchemeId
            var levelSelectMode: LevelSelectMode? = null
            var showDemoDialog = false
            var settingsPage: SettingsPage? = null
            var autoStartSinglePlayerFromUi = false
            var autoStartBattleRoom = false
            var autoStartBattleRoomTwice = false
            var autoReturnMainMenuAfterGameReady = false
            var joinServer: String? = null
            var noSteam = false
            var rendererId: String? = null
            var autoReplay: String? = null
            var headless = false
            var headlessMapPath: String? = null
            var headlessTickLimit: Int? = null

            args.forEach { arg ->
                when {
                    arg.startsWith(SCREEN_PREFIX) -> initialTarget = parseScreen(arg.removePrefix(SCREEN_PREFIX))
                    arg.startsWith(COLOR_SCHEME_PREFIX) -> {
                        colorSchemeId = parseColorScheme(arg.removePrefix(COLOR_SCHEME_PREFIX))
                    }

                    arg.startsWith(LEVEL_MODE_PREFIX) -> {
                        levelSelectMode = parseLevelMode(arg.removePrefix(LEVEL_MODE_PREFIX))
                    }

                    arg == DEMO_DIALOG_ARG -> showDemoDialog = true
                    arg == NO_STEAM_ARG -> noSteam = true
                    arg == HEADLESS_ARG -> headless = true
                    arg.startsWith(MAP_PREFIX) -> {
                        headlessMapPath = arg.removePrefix(MAP_PREFIX).trim().also {
                            require(it.isNotEmpty()) { "Map path must not be empty" }
                        }
                    }
                    arg.startsWith(TICKS_PREFIX) -> {
                        headlessTickLimit = arg.removePrefix(TICKS_PREFIX).toIntOrNull().also {
                            require(it != null && it > 0) { "Tick limit must be a positive integer" }
                        }
                    }
                    arg == AUTO_START_SINGLE_PLAYER_UI_ARG -> autoStartSinglePlayerFromUi = true
                    arg == AUTO_START_BATTLE_ROOM_ARG -> autoStartBattleRoom = true
                    arg == AUTO_START_BATTLE_ROOM_TWICE_ARG -> {
                        autoStartBattleRoom = true
                        autoStartBattleRoomTwice = true
                    }

                    arg == AUTO_RETURN_MAIN_MENU_AFTER_GAME_READY_ARG -> autoReturnMainMenuAfterGameReady = true
                    arg.startsWith(JOIN_SERVER_PREFIX) -> {
                        joinServer = arg.removePrefix(JOIN_SERVER_PREFIX).trim().also {
                            require(it.isNotEmpty()) { "Server address must not be empty" }
                        }
                    }

                    arg.startsWith(SETTINGS_PAGE_PREFIX) -> {
                        settingsPage = parseSettingsPage(arg.removePrefix(SETTINGS_PAGE_PREFIX))
                    }

                    arg.startsWith(BACKEND_PREFIX) -> {
                        rendererId = parseRendererId(arg.removePrefix(BACKEND_PREFIX))
                    }

                    arg.startsWith(AUTO_REPLAY_PREFIX) -> {
                        autoReplay = arg.removePrefix(AUTO_REPLAY_PREFIX).trim().also {
                            require(it.isNotEmpty()) { "Replay file name must not be empty" }
                        }
                    }

                    else -> throw IllegalArgumentException("Unsupported app argument: $arg")
                }
            }

            if (headless) {
                require(rendererId == null || rendererId == "headless") {
                    "--headless conflicts with the selected render backend"
                }
                rendererId = "headless"
            }
            if (rendererId == "headless" || headlessMapPath != null || headlessTickLimit != null) {
                require(isDesktop && rendererId == "headless") { "Headless arguments require desktop headless mode" }
                require(listOfNotNull(headlessMapPath, autoReplay, joinServer).size <= 1) {
                    "Select only one headless map, replay or server"
                }
            }

            return AppOptions(
                initialTarget = initialTarget,
                colorSchemeId = colorSchemeId,
                levelSelectMode = levelSelectMode,
                showDemoDialog = showDemoDialog,
                settingsPage = settingsPage,
                autoStartSinglePlayerFromUi = autoStartSinglePlayerFromUi,
                autoStartBattleRoom = autoStartBattleRoom,
                autoStartBattleRoomTwice = autoStartBattleRoomTwice,
                autoReturnMainMenuAfterGameReady = autoReturnMainMenuAfterGameReady,
                joinServer = joinServer,
                isDesktop = isDesktop,
                noSteam = noSteam,
                backendId = rendererId,
                autoReplay = autoReplay,
                headlessMapPath = headlessMapPath,
                headlessTickLimit = headlessTickLimit,
            )
        }

        private fun parseScreen(value: String): LaunchTarget = requireNotNull(screensByArgument[value]) {
            "Unsupported app screen: $value"
        }

        private fun parseColorScheme(value: String): ColorSchemeId {
            val id = ColorSchemeId(value)
            require(ColorSchemeRegistry.schemes.any { it.id == id }) {
                "Unsupported app color scheme: $value"
            }
            return id
        }

        private fun parseLevelMode(value: String): LevelSelectMode = requireNotNull(levelModesByArgument[value]) {
            "Unsupported app level mode: $value"
        }

        private fun parseSettingsPage(value: String): SettingsPage = requireNotNull(settingsPagesByArgument[value]) {
            "Unsupported app settings page: $value"
        }

        private fun parseRendererId(value: String): String {
            val normalized = value.trim().lowercase()
            require(normalized.isNotEmpty()) { "Render backend id must not be empty" }
            return normalized
        }
    }
}
