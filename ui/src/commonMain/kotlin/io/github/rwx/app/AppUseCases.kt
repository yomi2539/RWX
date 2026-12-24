package io.github.rwx.app

import io.github.rwx.PlatformBridge
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.session.BattleRoomLaunchConfig
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.MainMenuNavigation
import io.github.rwx.ui.MainMenuOutcome
import io.github.rwx.ui.model.*
import io.github.rwx.ui.settings.GameSettingsRepository
import io.github.rwx.ui.viewmodel.*

internal class AppUseCases(
    private val actions: ActionHandlers,
    private val navigator: AppNavigator,
    private val platformBridge: PlatformBridge?,
    private val settingsRepository: GameSettingsRepository,
    private val settingsModel: SettingsModel,
    private val refreshScreen: () -> Unit,
    private val levelSelectViewModel: LevelSelectViewModel,
    private val battleRoomViewModel: BattleRoomViewModel,
    private val multiplayerViewModel: MultiplayerViewModel,
    private val multiplayerConnectionCommands: MultiplayerConnectionCommands,
    private val battleRoomAdminCommands: BattleRoomAdminCommands,
    private val battleRoomLaunchCommands: BattleRoomLaunchCommands,
    private val modsViewModel: ModsViewModel,
    private val resourceBrowserViewModel: ResourceBrowserViewModel,
    private val resumeRwGame: () -> Unit,
    private val enterRwGame: (startNew: Boolean, launchConfig: BattleRoomLaunchConfig?) -> Unit,
    private val enterReplay: (ReplayEntry) -> Unit,
    private val enterSavedGame: (String) -> Unit,
    private val quitApp: () -> Unit,
    private val discardGame: () -> Unit,
    private val showAboutDialog: () -> Unit,
    private val clearPendingStartState: () -> Unit,
    private val showUnavailableDialog: (String) -> Unit,
    private val canResume: () -> Boolean,
    private val showStartNewGameDialog: (() -> Unit) -> Unit,
) {
    fun install() {
        actions.menu = ::handleMenuAction
        actions.menuReplay = { replay ->
            if (navigator.current == AppScreen.MainMenu) enterReplay(replay)
        }
        actions.discardGame = discardGame
        actions.levelSelect = ::handleLevelSelectAction
        actions.replaySelect = ::handleReplaySelectAction
        actions.settings = ::handleSettingsAction
        actions.battleRoom = ::handleBattleRoomAction
        actions.multiplayer = ::handleMultiplayerAction
        actions.mods = ::handleModsAction
        actions.resourceBrowser = ::handleResourceBrowserAction
    }

    private fun handleMenuAction(action: MainMenuAction) {
        when (val outcome = MainMenuNavigation.outcomeFor(action)) {
            is MainMenuOutcome.Navigate -> {
                if (action == MainMenuAction.Continue && outcome.screen == AppScreen.InGame) {
                    resumeRwGame()
                } else if (action == MainMenuAction.Sandbox) {
                    if (canResume()) {
                        showStartNewGameDialog {
                            enterSandboxRoom()
                        }
                    } else {
                        enterSandboxRoom()
                    }
                } else if (outcome.screen == AppScreen.InGame) {
                    enterRwGame(true, null)
                } else {
                    navigator.push(outcome.screen)
                }
            }

            is MainMenuOutcome.NavigateToLevelSelect -> {
                val mode = outcome.mode ?: battleRoomViewModel.selectedMode
                battleRoomViewModel.selectedMode = mode
                levelSelectViewModel.updateMaps(mode)
                navigator.push(AppScreen.LevelSelect)
            }

            MainMenuOutcome.QuitApp -> quitApp()
            MainMenuOutcome.ShowAboutDialog -> showAboutDialog()
        }
    }

    private fun handleLevelSelectAction(action: LevelSelectAction) {
        if (action is LevelSelectAction.SelectMode) {
            battleRoomViewModel.selectedMode = action.mode
            levelSelectViewModel.updateMaps(action.mode)
            return
        }
        when (val outcome = LevelSelectNavigation.outcomeFor(action)) {
            is LevelSelectOutcome.Navigate -> {
                if (battleRoomViewModel.isSelectingMapForBattleRoom) {
                    battleRoomViewModel.isSelectingMapForBattleRoom = false
                    if (!navigator.popTo(AppScreen.BattleRoom)) navigator.replace(AppScreen.BattleRoom)
                } else {
                    if (!navigator.pop()) navigator.resetTo(outcome.screen)
                }
            }

            is LevelSelectOutcome.StartGame -> handleLevelSelectStartGame(outcome.map)
        }
    }

    private fun handleLevelSelectStartGame(map: MapEntry) {
        if (map.isSavedGame) {
            if (battleRoomViewModel.isSelectingMapForBattleRoom) {
                battleRoomViewModel.selectBattleRoomMap(map)
                if (!navigator.popTo(AppScreen.BattleRoom)) navigator.replace(AppScreen.BattleRoom)
            } else {
                enterSavedGame(map.fileName)
            }
            return
        }
        logger.info { "Entering battle room for map: ${map.fileName}" }
        if (battleRoomViewModel.isSelectingMapForBattleRoom) {
            battleRoomViewModel.selectBattleRoomMap(map)
            if (!navigator.popTo(AppScreen.BattleRoom)) navigator.replace(AppScreen.BattleRoom)
            return
        }
        if (canResume()) {
            showStartNewGameDialog {
                proceedToBattleRoom(map)
            }
            return
        }
        proceedToBattleRoom(map)
    }

    private fun proceedToBattleRoom(map: MapEntry) {
        battleRoomViewModel.prepareForMap(map)
        navigator.push(AppScreen.BattleRoom)
    }

    private fun enterSandboxRoom() {
        if (battleRoomViewModel.prepareSandboxGame()) {
            navigator.push(AppScreen.BattleRoom)
        }
    }

    private fun handleReplaySelectAction(action: ReplaySelectAction) {
        if (navigator.current != AppScreen.ReplaySelect) return
        when (val outcome = ReplaySelectNavigation.outcomeFor(action)) {
            is ReplaySelectOutcome.Navigate -> if (!navigator.pop()) navigator.resetTo(outcome.screen)
            is ReplaySelectOutcome.WatchReplay -> enterReplay(outcome.replay)
        }
    }

    private fun handleSettingsAction(action: SettingsAction) {
        when (val outcome = SettingsNavigation.outcomeFor(action, navigator.previous)) {
            SettingsOutcome.PreviewChanges -> settingsRepository.applyLive(settingsModel)
            SettingsOutcome.ApplyChanges -> {
                settingsRepository.saveFrom(settingsModel)
                refreshScreen()
            }

            is SettingsOutcome.Navigate -> {
                settingsRepository.saveFrom(settingsModel)
                if (!navigator.pop()) navigator.resetTo(outcome.screen)
            }
        }
    }

    private fun handleBattleRoomAction(action: BattleRoomAction) {
        if (navigator.current != AppScreen.BattleRoom) {
            return
        }
        val allowedAction = battleRoomViewModel.resolveCurrentAction(action) ?: return
        when (val outcome = BattleRoomNavigation.outcomeFor(allowedAction)) {
            BattleRoomOutcome.Close -> {
                clearPendingStartState()
                val returnScreen = battleRoomViewModel.closeRoom()
                if (!navigator.popTo(returnScreen)) navigator.resetTo(returnScreen)
            }

            BattleRoomOutcome.StartGame -> battleRoomLaunchCommands.startBattleRoomGame()
            is BattleRoomOutcome.SendChat -> battleRoomAdminCommands.sendBattleRoomChatMessage(outcome.message)
            BattleRoomOutcome.AddAI -> battleRoomAdminCommands.addAiToBattleRoom()
            BattleRoomOutcome.OpenGameOptions -> battleRoomAdminCommands.showBattleRoomOptionsDialog()
            BattleRoomOutcome.OpenMapSelect -> {
                val mode = battleRoomViewModel.openMapSelect()
                levelSelectViewModel.updateMaps(mode, battleRoomViewModel.allowedMapSelectModes())
                navigator.push(AppScreen.LevelSelect)
            }

            is BattleRoomOutcome.OpenPlayerConfig -> battleRoomAdminCommands.showPlayerConfigDialog(outcome.playerId)
            is BattleRoomOutcome.OpenPlayersConfig -> battleRoomAdminCommands.showPlayersConfigDialog(
                outcome.playerIds,
                outcome.operation
            )
        }
    }

    private fun handleMultiplayerAction(action: MultiplayerAction) {
        when (val outcome = MultiplayerNavigation.outcomeFor(action)) {
            is MultiplayerOutcome.Navigate -> if (!navigator.pop()) navigator.resetTo(outcome.screen)
            MultiplayerOutcome.RefreshRequested -> multiplayerViewModel.requestRefresh()
            is MultiplayerOutcome.SwitchLobby -> multiplayerViewModel.switchLobby(outcome.lobbyKind)
            MultiplayerOutcome.HostGameRequested -> multiplayerConnectionCommands.hostMultiplayerGame()
            MultiplayerOutcome.JoinDirectRequested -> multiplayerConnectionCommands.showJoinDirectDialog()
            is MultiplayerOutcome.JoinDirectWithAddressRequested ->
                multiplayerConnectionCommands.joinDirectWithAddress(outcome.address)

            MultiplayerOutcome.JoinLastGameRequested -> multiplayerConnectionCommands.joinLastGame()
            MultiplayerOutcome.ConfigurePlayerNameRequested -> multiplayerConnectionCommands.showPlayerNameDialog()
            is MultiplayerOutcome.JoinRoom -> multiplayerConnectionCommands.showJoinRoomDialog(outcome.roomId)
        }
    }

    private fun handleModsAction(action: ModsAction) {
        if (action is ModsAction.ConsumeNotice) {
            modsViewModel.consumeNotice(action.noticeRevision)
            return
        }
        if (navigator.current != AppScreen.Mods) return
        when (val outcome = ModsNavigation.outcomeFor(action)) {
            is ModsOutcome.Navigate -> {
                modsViewModel.applyChangesAndRefresh()
                if (!navigator.pop()) navigator.resetTo(outcome.screen)
            }

            ModsOutcome.ReloadRequested -> modsViewModel.reloadWithDialog()
            ModsOutcome.ImportRequested -> modsViewModel.showImportDialog()
            ModsOutcome.DisableAllRequested -> modsViewModel.disableAllAndRefresh()
            ModsOutcome.ApplyRequested -> {
                modsViewModel.applyChangesAndRefresh()
                if (!navigator.pop()) navigator.resetTo(AppScreen.MainMenu)
            }

            is ModsOutcome.ToggleEnable -> modsViewModel.toggleEnabledAndRefresh(outcome.modId)
            is ModsOutcome.Delete -> modsViewModel.deleteAndRefresh(outcome.modId)
            is ModsOutcome.ShowDescription -> modsViewModel.showDetails(outcome.modId, error = false)
            is ModsOutcome.ShowError -> modsViewModel.showDetails(outcome.modId, error = true)
            is ModsOutcome.OpenSettings -> modsViewModel.showSettings(outcome.modId)
            is ModsOutcome.ConsumeNotice -> modsViewModel.consumeNotice(outcome.noticeRevision)
        }
    }

    private fun handleResourceBrowserAction(action: ResourceBrowserAction) {
        if (navigator.current != AppScreen.ResourceBrowser) return
        when (val outcome = ResourceBrowserNavigation.outcomeFor(action)) {
            is ResourceBrowserOutcome.Navigate -> if (!navigator.pop()) navigator.resetTo(outcome.screen)
            ResourceBrowserOutcome.SearchRequested -> resourceBrowserViewModel.requestSearch(append = false)
            is ResourceBrowserOutcome.SearchSubmitted -> resourceBrowserViewModel.submitSearch(outcome.keyword)
            ResourceBrowserOutcome.LoadMoreRequested -> resourceBrowserViewModel.requestSearch(append = true)
            is ResourceBrowserOutcome.TypeSelected -> resourceBrowserViewModel.selectType(outcome.type)
            is ResourceBrowserOutcome.SourceSelected -> resourceBrowserViewModel.selectSource(outcome.provider)
            is ResourceBrowserOutcome.OpenLink -> {
                val url = outcome.item.bbsUrl
                if (url.isNullOrBlank() || platformBridge?.openUrl(url) != true) {
                    showUnavailableDialog(I18n.mainmenu.about.openLinkFailed(url.orEmpty()))
                }
            }

            is ResourceBrowserOutcome.Download -> resourceBrowserViewModel.download(outcome.item)
        }
    }
}
