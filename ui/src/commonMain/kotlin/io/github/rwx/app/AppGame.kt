package io.github.rwx.app

import io.github.rwx.logger
import io.github.rwx.session.GameMenuCallbacks
import io.github.rwx.session.GameSession
import io.github.rwx.session.SessionEventQueue
import io.github.rwx.ui.*
import io.github.rwx.ui.model.*
import org.koin.mp.KoinPlatform.getKoin

internal class AppGame(
    private val models: AppModels,
    private val navigator: AppNavigator,
    host: AppHost,
    private val aboutDialog: AboutDialog,
    options: AppOptions,
    settings: AppSettings,
) {
    val gameSession = getKoin().get<GameSession>()
    val viewport = host.viewport
    val surface = GameSurfaceCoordinator(gameSession, models.settings, host.viewport)
    val preparation = EnginePreparation(gameSession, models.loading, navigator)
    val startMonitor = GameStartMonitor(
        gameSession = gameSession,
        dialogViewModel = models.dialog,
        refreshMainMenu = ::refreshMainMenu,
        navigator = navigator,
    )
    val launcher = GameLauncher(
        gameSession = gameSession,
        battleRoomViewModel = models.battleRoom,
        gameStartMonitor = startMonitor,
        dialogViewModel = models.dialog,
        viewport = host.viewport,
        navigator = navigator,
    )
    val dialogs = GameDialogController(
        gameSession = gameSession,
        dialogViewModel = models.dialog,
        loadingDialogViewModel = models.loadingDialog,
        currentState = { navigator.snapshot },
        viewport = host.viewport,
        showUnavailableDialog = aboutDialog::showUnavailable,
    )
    val session = SessionController(
        gameSession = gameSession,
        gameStartMonitor = startMonitor,
        settingsViewModel = models.settings,
        settingsRepository = settings.repository,
        modsViewModel = models.mods,
        navigator = navigator,
        refreshMainMenu = ::refreshMainMenu,
        onQuit = host.onQuit,
    )
    val readyObserver = GameReadyObserver(
        gameLauncher = launcher,
        exitRwGameToMainMenu = session::exitRwGameToMainMenu,
        autoReturnMainMenuAfterGameReady = options.autoReturnMainMenuAfterGameReady,
        autoStartSecondBattleRoom = options.autoStartBattleRoomTwice,
    )
    val lifecycleObserver = GameLifecycleObserver(gameSession, navigator, session::exitRwGameToMainMenu)

    init {
        models.mainMenu.configure(
            gameSession,
            { models.replaySelect.state.value.replays },
            models.replaySelect::refresh,
        )
    }

    fun start(target: LaunchTarget) {
        val mapPath = when (target) {
            LaunchTarget.Game -> models.battleRoom.selectedOrDefaultMap()?.mapAssetPath
            LaunchTarget.Page(PageRoute.BattleRoom) -> {
                models.battleRoom.selectedOrDefaultMap()?.let(models.battleRoom::prepareForMap)
                null
            }

            else -> null
        }
        preparation.request(mapPath, target)
    }

    fun refreshMainMenu() = models.mainMenu.updateItems(gameSession.canResume())

    fun navigateBack() {
        when (val state = navigator.snapshot) {
            is AppFlowState.Loading -> Unit
            is AppFlowState.Playing -> dialogs.showExitGameDialog(session::exitRwGameToMainMenu)
            is AppFlowState.ModWindow -> session.closeInGameModWindow()
            is AppFlowState.Pages -> when (state.page) {
                PageRoute.LevelSelect -> models.dispatch(AppCommand.LevelSelect(LevelSelectAction.Back))
                PageRoute.BattleRoom -> models.dispatch(AppCommand.BattleRoom(BattleRoomAction.Back))
                else -> {
                    session.saveCurrentScreenStateBeforeMainMenu()
                    navigator.popOrReset(PageRoute.MainMenu)
                }
            }
        }
    }

    fun discardGame() = launcher.showDiscardGameDialog(session::discardRunningGame)

    fun installMenuCallbacks() {
        gameSession.setInGameMenuCallbacks(object : GameMenuCallbacks {
            override fun requestSettings() {
                dialogs.requestInGameOverlay { SessionEventQueue.requestInGameSettings() }
            }

            override fun requestSave() {
                dialogs.requestInGameOverlay { SessionEventQueue.requestInGameSave() }
            }

            override fun requestExportMap() {
                dialogs.requestInGameOverlay { SessionEventQueue.requestInGameExportMap() }
            }

            override fun requestChat(teamOnly: Boolean) {
                dialogs.requestInGameOverlay { SessionEventQueue.requestInGameChat(teamOnly) }
            }

            override fun requestPlayerList() {
                dialogs.requestInGameOverlay { SessionEventQueue.requestInGamePlayerList() }
            }

            override fun requestSurrender() {
                dialogs.requestInGameOverlay { SessionEventQueue.requestInGameSurrender() }
            }

            override fun requestExit() {
                dialogs.requestInGameOverlay { SessionEventQueue.requestInGameExit() }
            }

            override fun requestBattleRoomRefresh() {
                SessionEventQueue.requestBattleRoomRefresh()
            }

            override fun requestReturnToBattleRoom() {
                SessionEventQueue.requestInGameReturnToBattleRoom()
            }
        })
    }

    fun replayFromMenu(replay: ReplayEntry) {
        if (navigator.current == PageRoute.MainMenu) launcher.enterReplay(replay)
    }

    fun handle(action: MainMenuAction) {
        when (val outcome = MainMenuNavigation.outcomeFor(action)) {
            is MainMenuOutcome.Navigate -> {
                if (action == MainMenuAction.Sandbox) {
                    confirmNewGame(::enterSandboxRoom)
                } else {
                    navigator.push(outcome.screen)
                }
            }

            is MainMenuOutcome.NavigateToLevelSelect -> {
                val mode = outcome.mode ?: models.battleRoom.selectedMode
                models.battleRoom.selectedMode = mode
                models.levelSelect.updateMaps(mode)
                navigator.push(PageRoute.LevelSelect)
            }

            MainMenuOutcome.ResumeGame -> launcher.resumeRwGame()
            MainMenuOutcome.QuitApp -> session.quitApp()
            MainMenuOutcome.ShowAboutDialog -> aboutDialog.showAboutDialog()
        }
    }

    fun handle(action: LevelSelectAction) {
        if (action is LevelSelectAction.SelectMode) {
            models.battleRoom.selectedMode = action.mode
            models.levelSelect.updateMaps(action.mode)
            return
        }
        when (val outcome = LevelSelectNavigation.outcomeFor(action)) {
            is LevelSelectOutcome.Navigate -> {
                if (models.battleRoom.isSelectingMapForBattleRoom) {
                    models.battleRoom.isSelectingMapForBattleRoom = false
                    if (!navigator.popTo(PageRoute.BattleRoom)) navigator.replace(PageRoute.BattleRoom)
                } else {
                    navigator.popOrReset(outcome.screen)
                }
            }

            is LevelSelectOutcome.StartGame -> handleLevelSelectStartGame(outcome.map)
        }
    }

    private fun handleLevelSelectStartGame(map: MapEntry) {
        if (models.battleRoom.isSelectingMapForBattleRoom) {
            models.battleRoom.selectBattleRoomMap(map)
            if (!navigator.popTo(PageRoute.BattleRoom)) navigator.replace(PageRoute.BattleRoom)
            return
        }
        if (map.isSavedGame) {
            launcher.enterSavedGame(map.fileName)
            return
        }
        logger.info { "Entering battle room for map: ${map.fileName}" }
        confirmNewGame { proceedToBattleRoom(map) }
    }

    private fun confirmNewGame(action: () -> Unit) {
        if (gameSession.canResume()) launcher.showStartNewGameDialog(action) else action()
    }

    private fun proceedToBattleRoom(map: MapEntry) {
        models.battleRoom.prepareForMap(map)
        navigator.push(PageRoute.BattleRoom)
    }

    private fun enterSandboxRoom() {
        if (models.battleRoom.prepareSandboxGame()) {
            navigator.push(PageRoute.BattleRoom)
        }
    }

    fun handle(action: ReplaySelectAction) {
        if (navigator.current != PageRoute.ReplaySelect) return
        when (val outcome = ReplaySelectNavigation.outcomeFor(action)) {
            is ReplaySelectOutcome.Navigate -> navigator.popOrReset(outcome.screen)
            is ReplaySelectOutcome.WatchReplay -> launcher.enterReplay(outcome.replay)
        }
    }

}
