package io.github.rwx.ui.component

import androidx.compose.runtime.Composable
import io.github.rwx.app.AppAction
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.screen.*
import io.github.rwx.ui.style.StyleScreen

/** Render the retained page's own models and revisions, including pages supplied by UI styles. */
@Composable
internal fun AppScreenContent(state: AppUiState, dispatch: (AppAction) -> Unit) {
    StyleScreen(state, dispatch) {
        when (state.screen) {
            AppScreen.Loading -> state.loading?.let { LoadingScreen(it) }
            AppScreen.MainMenu -> MainMenuScreen(
                items = state.mainMenuItems,
                colorSchemeId = state.colorSchemeId,
                menuBackgroundVisible = state.menuBackgroundVisible,
                enableAnimations = state.enableAnimations,
                overview = state.mainMenuOverview,
                onReplayAction = { revision, name -> dispatch(AppAction.MenuReplay(revision, name)) },
                onMenuAction = { dispatch(AppAction.Menu(it)) },
                onDiscardGame = { dispatch(AppAction.DiscardGame) },
            )
            AppScreen.Settings -> state.settings?.let { settings ->
                SettingsScreen(settings, state.settingsPages, { dispatch(AppAction.Settings(it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            AppScreen.LevelSelect -> state.levelSelect?.let { page ->
                LevelSelectScreen(page, { dispatch(AppAction.LevelSelect(page.revision, it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            AppScreen.Multiplayer -> state.multiplayer?.let { page ->
                MultiplayerScreen(page, { dispatch(AppAction.Multiplayer(page.lobbyKind, page.revision, it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            AppScreen.BattleRoom -> state.battleRoom?.let { page ->
                BattleRoomScreen(page, { dispatch(AppAction.BattleRoom(page.revision, it)) }, enableAnimations = state.enableAnimations)
            }
            AppScreen.Mods -> state.mods?.let { page ->
                ModsScreen(page, { dispatch(AppAction.Mods(page.revision, it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            AppScreen.ResourceBrowser -> state.resourceBrowser?.let { page ->
                ResourceBrowserScreen(page, { dispatch(AppAction.ResourceBrowser(page.revision, it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            AppScreen.ReplaySelect -> state.replaySelect?.let { page ->
                ReplaySelectScreen(page, { dispatch(AppAction.ReplaySelect(page.revision, it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            AppScreen.ModWindow, AppScreen.InGame -> Unit
        }
    }
}
