package io.github.rwx.app

import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.model.LevelSelectAction
import io.github.rwx.ui.model.MainMenuAction

internal class NavigationEffects(
    private val models: AppModels,
    private val game: AppGame,
    private val multiplayer: AppMultiplayer,
    private val settings: AppSettings,
    options: AppOptions,
) {
    private var pendingAutoStartSinglePlayerFromUi = options.autoStartSinglePlayerFromUi
    private var pendingAutoSelectSinglePlayerMap = false
    private var pendingAutoStartBattleRoom = options.autoStartBattleRoom

    fun onStateChanged(state: AppFlowState) {
        val screen = state.page
        if (screen != PageRoute.ResourceBrowser) models.resourceBrowser.leaveScreen()
        game.surface.apply(state)
        if (screen == PageRoute.MainMenu) {
            models.mods.refresh()
            game.refreshMainMenu()
            if (pendingAutoStartSinglePlayerFromUi) {
                pendingAutoStartSinglePlayerFromUi = false
                pendingAutoSelectSinglePlayerMap = true
                models.dispatch(AppCommand.Menu(MainMenuAction.SinglePlayer))
            }
        }
        if (screen == PageRoute.LevelSelect && pendingAutoSelectSinglePlayerMap) {
            pendingAutoSelectSinglePlayerMap = false
            pendingAutoStartBattleRoom = true
            models.battleRoom.selectDefaultMap()?.let { map ->
                models.dispatch(AppCommand.LevelSelect(LevelSelectAction.SelectMap(map)))
            }
        }
        if (screen == PageRoute.ReplaySelect) models.replaySelect.refresh()
        if (screen == PageRoute.Multiplayer) models.multiplayer.requestRefresh()
        if (screen == PageRoute.Mods) models.mods.refresh()
        if (screen == PageRoute.ResourceBrowser) {
            models.resourceBrowser.beginVisit()
            models.resourceBrowser.requestInitialSearchIfEmpty()
        }
        if (screen == PageRoute.Settings) settings.repository.loadInto()
        if (screen == PageRoute.BattleRoom && pendingAutoStartBattleRoom) {
            pendingAutoStartBattleRoom = false
            multiplayer.launcher.startBattleRoomGame()
        }
    }

}
