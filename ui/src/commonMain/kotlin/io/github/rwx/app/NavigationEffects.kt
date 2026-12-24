package io.github.rwx.app

import io.github.rwx.ui.viewmodel.*
import io.github.rwx.ui.settings.GameSettingsRepository
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.model.LevelSelectAction
import io.github.rwx.ui.model.MainMenuAction
import io.github.rwx.ui.model.SettingsModel
import io.github.rwx.ui.viewmodel.ReplaySelectViewModel

internal class NavigationEffects(
    private val gameSurfaceCoordinator: GameSurfaceCoordinator,
    private val actions: ActionHandlers,
    private val battleRoomViewModel: BattleRoomViewModel,
    private val battleRoomLaunchCommands: BattleRoomLaunchCommands,
    private val replaySelectViewModel: ReplaySelectViewModel,
    private val multiplayerViewModel: MultiplayerViewModel,
    private val modsViewModel: ModsViewModel,
    private val resourceBrowserViewModel: ResourceBrowserViewModel,
    private val settingsRepository: GameSettingsRepository,
    private val settingsModel: SettingsModel,
    private val refreshMainMenu: () -> Unit,
    autoStartSinglePlayerFromUi: Boolean,
    autoStartBattleRoom: Boolean,
) {
    private var pendingAutoStartSinglePlayerFromUi = autoStartSinglePlayerFromUi
    private var pendingAutoSelectSinglePlayerMap = false
    private var pendingAutoStartBattleRoom = autoStartBattleRoom

    fun onScreenChanged(screen: AppScreen) {
        if (screen != AppScreen.ResourceBrowser) resourceBrowserViewModel.leaveScreen()
        gameSurfaceCoordinator.apply(screen)
        if (screen == AppScreen.MainMenu) {
            modsViewModel.refresh()
            refreshMainMenu()
            if (pendingAutoStartSinglePlayerFromUi) {
                pendingAutoStartSinglePlayerFromUi = false
                pendingAutoSelectSinglePlayerMap = true
                actions.menu(MainMenuAction.SinglePlayer)
            }
        }
        if (screen == AppScreen.LevelSelect && pendingAutoSelectSinglePlayerMap) {
            pendingAutoSelectSinglePlayerMap = false
            pendingAutoStartBattleRoom = true
            battleRoomViewModel.selectDefaultMap()?.let { map ->
                actions.levelSelect(LevelSelectAction.SelectMap(map))
            }
        }
        if (screen == AppScreen.ReplaySelect) replaySelectViewModel.refresh()
        if (screen == AppScreen.Multiplayer) multiplayerViewModel.requestRefresh()
        if (screen == AppScreen.Mods) modsViewModel.refresh()
        if (screen == AppScreen.ResourceBrowser) {
            resourceBrowserViewModel.beginVisit()
            resourceBrowserViewModel.requestInitialSearchIfEmpty()
        }
        if (screen == AppScreen.Settings) settingsRepository.loadInto(settingsModel)
        if (screen == AppScreen.BattleRoom && pendingAutoStartBattleRoom) {
            pendingAutoStartBattleRoom = false
            battleRoomLaunchCommands.startBattleRoomGame()
        }
    }

}
