package io.github.rwx.ui.component

import androidx.compose.runtime.Composable
import io.github.rwx.app.AppAction
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.screen.*
import io.github.rwx.ui.style.StyleScreen

/** Render the retained page's own models and revisions, including pages supplied by UI styles. */
@Composable
internal fun PageContent(state: AppUiState, dispatch: (AppAction) -> Unit) {
    StyleScreen(state, dispatch) {
        when (state.screen) {
            PageRoute.Loading -> state.loading?.let { LoadingScreen(it) }
            PageRoute.MainMenu -> MainMenuScreen(state, dispatch)
            PageRoute.Settings -> state.settings?.let { settings ->
                SettingsScreen(settings, state.settingsPages, { dispatch(AppAction.Settings(it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            PageRoute.LevelSelect -> state.levelSelect?.let { page ->
                LevelSelectScreen(page, { dispatch(AppAction.LevelSelect(page.revision, it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            PageRoute.Multiplayer -> state.multiplayer?.let { page ->
                MultiplayerScreen(page, { dispatch(AppAction.Multiplayer(page.lobbyKind, page.revision, it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            PageRoute.BattleRoom -> state.battleRoom?.let { page ->
                BattleRoomScreen(page, { dispatch(AppAction.BattleRoom(page.revision, it)) }, enableAnimations = state.enableAnimations)
            }
            PageRoute.Mods -> state.mods?.let { page ->
                ModsScreen(page, { dispatch(AppAction.Mods(page.revision, it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            PageRoute.ResourceBrowser -> state.resourceBrowser?.let { page ->
                ResourceBrowserScreen(page, { dispatch(AppAction.ResourceBrowser(page.revision, it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            PageRoute.ReplaySelect -> state.replaySelect?.let { page ->
                ReplaySelectScreen(page, { dispatch(AppAction.ReplaySelect(page.revision, it)) },
                    menuBackgroundVisible = state.menuBackgroundVisible, enableAnimations = state.enableAnimations)
            }
            null -> Unit
        }
    }
}
