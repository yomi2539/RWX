package io.github.rwx.app


import io.github.rwx.geometry.Viewport
import io.github.rwx.net.ResourceType
import io.github.rwx.session.GameMenuCallbacks
import io.github.rwx.session.SessionEventQueue
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.model.BattleRoomAction
import io.github.rwx.ui.model.LevelSelectAction
import io.github.rwx.ui.model.LevelSelectMode
import io.github.rwx.ui.model.ReplayEntry
import io.github.rwx.ui.viewmodel.BattleRoomJoinViewModel
import io.github.rwx.ui.viewmodel.P2PJoinPreparationViewModel
import io.github.rwx.ui.viewmodel.UiViewModelOwner
import io.github.rwx.ui.viewmodel.UpdateViewModel
import kotlinx.coroutines.flow.StateFlow

class AppSession internal constructor(
    private val appViewModel: AppViewModel,
    val viewModelOwner: UiViewModelOwner,
    private val onClose: () -> Unit = {},
) : AutoCloseable {
    private var closed = false
    override fun close() {
        if (closed) return
        closed = true
        viewModelOwner.use {
            onClose()
        }
    }

    fun dispatch(action: AppAction) = appViewModel.dispatch(action)
    val uiState: StateFlow<AppUiState> get() = appViewModel.state
    fun navigateBack() = appViewModel.navigateBack()
    fun setComposeUiEnabled(enabled: Boolean) = appViewModel.setComposeEnabled(enabled)

}

fun installApp(
    viewportProvider: () -> Viewport,
    scheduler: FrameScheduler,
    presenter: GameFramePresenter,
    options: AppOptions = AppOptions(),
    onQuit: () -> Unit = {},
): AppSession {
    val bootstrap = createAppBootstrap(options)
    val platformBridge = bootstrap.platformBridge
    val appMetadata = bootstrap.appMetadata
    val gameSession = bootstrap.gameSession
    val modRepository = bootstrap.modRepository
    val resourceBrowserRepository = bootstrap.resourceBrowserRepository
    val updateRepository = bootstrap.updateRepository
    val settingsRepository = bootstrap.settingsRepository
    val actions = bootstrap.actions
    val settingsModel = bootstrap.settingsModel
    val loadingViewModel = bootstrap.loadingViewModel
    val mainMenuViewModel = bootstrap.mainMenuViewModel
    val levelSelectViewModel = bootstrap.levelSelectViewModel
    val mapCatalogFactory = bootstrap.mapCatalogFactory
    val replaySelectViewModel = bootstrap.replaySelectViewModel
    val settingsViewModel = bootstrap.settingsViewModel
    val multiplayerViewModel = bootstrap.multiplayerViewModel
    val modsViewModel = bootstrap.modsViewModel
    val resourceBrowserViewModel = bootstrap.resourceBrowserViewModel
    val loadingDialogViewModel = bootstrap.loadingDialogViewModel
    val battleRoomViewModel = bootstrap.battleRoomViewModel
    val dialogViewModel = bootstrap.dialogViewModel

    lateinit var p2pPreparation: P2PJoinPreparationViewModel

    val startupTargetScreen = if (options.initialScreen == AppScreen.Loading) {
        AppScreen.MainMenu
    } else {
        options.initialScreen
    }
    lateinit var navigator: AppNavigator
    lateinit var gameStartMonitor: GameStartMonitor

    fun rwGameViewport(): Viewport = viewportProvider()

    val gameSurfaceCoordinator = GameSurfaceCoordinator(
        bootstrap = bootstrap,
        viewport = ::rwGameViewport,
    )

    val enginePreparation = EnginePreparation(
        gameSession = gameSession,
        loadingViewModel = loadingViewModel,
        navigator = { navigator },
        isBackgroundBattleDemoEnabled = { settingsModel.showBackgroundBattleDemo.value },
    )

    lateinit var updateViewModel: UpdateViewModel
    val appDialogCommands = AppDialogCommands(
        platformBridge = platformBridge,
        appMetadata = appMetadata,
        dialogViewModel = dialogViewModel,
        requestManualUpdateCheck = { updateViewModel.request(manual = true) },
    )

    battleRoomViewModel.configure(
        gameSession = gameSession,
        mapCatalogFactory = mapCatalogFactory,
        initialMode = options.levelSelectMode ?: LevelSelectMode.Skirmish,
        showUnavailableDialog = appDialogCommands::showUnavailable,
        onRoomClosed = { p2pPreparation.onRoomClosed() },

    )

    fun refreshMainMenu() {
        mainMenuViewModel.updateItems(gameSession.canResume())
    }

    gameStartMonitor = GameStartMonitor(
        gameSession = gameSession,
        dialogViewModel = dialogViewModel,
        refreshMainMenu = ::refreshMainMenu,
        navigator = { navigator },
    )

    val gameLaunchCommands = GameLaunchCommands(
        gameSession = gameSession,
        battleRoomViewModel = battleRoomViewModel,
        enginePreparation = enginePreparation,
        gameStartMonitor = gameStartMonitor,
        dialogViewModel = dialogViewModel,
        viewport = ::rwGameViewport,
        currentScreen = { navigator.current },
        navigator = { navigator },
    )

    updateViewModel = bootstrap.viewModelOwner.get(UpdateViewModel::class) {
        UpdateViewModel(
            appMetadata = appMetadata,
            checkLatestRelease = updateRepository::checkLatestRelease,
            loadingDialogViewModel = loadingDialogViewModel,
            dialogViewModel = dialogViewModel,
            openLink = appDialogCommands::openLink,
        )
    }
    val gameDialogCommands = GameDialogCommands(
        gameSession = gameSession,
        dialogViewModel = dialogViewModel,
        loadingDialogViewModel = loadingDialogViewModel,
        currentScreen = { navigator.current },
        viewport = ::rwGameViewport,
        showUnavailableDialog = appDialogCommands::showUnavailable
    )

    val battleRoomJoinViewModel = bootstrap.viewModelOwner.get(BattleRoomJoinViewModel::class) {
        BattleRoomJoinViewModel(
            gameSession = gameSession,
            loadingDialogViewModel = loadingDialogViewModel,
            onStarted = battleRoomViewModel::markJoinedRoomStarted,
            onConnected = { snapshot ->
                if (battleRoomViewModel.updateConnectedRoom(snapshot)) navigator.push(AppScreen.BattleRoom)
            },
            onFailed = { message ->
                if (!p2pPreparation.recordJoinError(message)) appDialogCommands.showUnavailable(message)
            },
        )
    }
    p2pPreparation = bootstrap.viewModelOwner.get(P2PJoinPreparationViewModel::class) {
        P2PJoinPreparationViewModel(
            gameSession,
            { platformBridge?.storage ?: error("Platform storage is unavailable") }, battleRoomJoinViewModel,
            loadingDialogViewModel, dialogViewModel, appDialogCommands::showUnavailable
        )
    }
    battleRoomJoinViewModel.onSettled = p2pPreparation::onGameJoinFinished
    val multiplayerConnectionCommands = MultiplayerConnectionCommands(
        gameSession = gameSession,
        lobbyController = multiplayerViewModel,
        battleRoomJoinViewModel = battleRoomJoinViewModel,
        p2pPreparation = p2pPreparation,
        dialogViewModel = dialogViewModel,
        multiplayerViewModel = multiplayerViewModel,
        selectHostMap = battleRoomViewModel::selectedOrDefaultMap,
        onHostPreparing = battleRoomViewModel::prepareHostRoom,
        updateBattleRoomFromNetwork = battleRoomViewModel::updateFromNetwork,
        openBattleRoom = { navigator.push(AppScreen.BattleRoom) },
        showUnavailableDialog = appDialogCommands::showUnavailable,
    )
    multiplayerConnectionCommands.refreshLastJoinState()
    val battleRoomAdminCommands = BattleRoomAdminCommands(
        currentRoomRevision = { battleRoomViewModel.state.value.revision },
        gameSession = gameSession,
        dialogViewModel = dialogViewModel,
        updateBattleRoomFromNetwork = battleRoomViewModel::updateFromNetwork,
        showUnavailableDialog = appDialogCommands::showUnavailable,
    )
    val battleRoomLaunchCommands = BattleRoomLaunchCommands(
        gameSession = gameSession,
        viewport = ::rwGameViewport,
        currentScreen = { navigator.current },
        enterRwGame = gameLaunchCommands::enterRwGame,
        clearPendingRwStartState = enginePreparation::clear,
        clearPendingStartState = gameStartMonitor::clear,
        setPendingStartState = gameStartMonitor::set,
        showGame = { navigator.push(AppScreen.InGame) },
        showUnavailableDialog = appDialogCommands::showUnavailable,
    )

    gameSession.setInGameMenuCallbacks(object : GameMenuCallbacks {
        override fun requestSettings() {
            gameDialogCommands.requestInGameOverlay { SessionEventQueue.requestInGameSettings() }
        }

        override fun requestSave() {
            gameDialogCommands.requestInGameOverlay { SessionEventQueue.requestInGameSave() }
        }

        override fun requestExportMap() {
            gameDialogCommands.requestInGameOverlay { SessionEventQueue.requestInGameExportMap() }
        }

        override fun requestChat(teamOnly: Boolean) {
            gameDialogCommands.requestInGameOverlay { SessionEventQueue.requestInGameChat(teamOnly) }
        }

        override fun requestPlayerList() {
            gameDialogCommands.requestInGameOverlay { SessionEventQueue.requestInGamePlayerList() }
        }

        override fun requestSurrender() {
            gameDialogCommands.requestInGameOverlay { SessionEventQueue.requestInGameSurrender() }
        }

        override fun requestExit() {
            gameDialogCommands.requestInGameOverlay { SessionEventQueue.requestInGameExit() }
        }

        override fun requestBattleRoomRefresh() {
            SessionEventQueue.requestBattleRoomRefresh()
        }

        override fun requestReturnToBattleRoom() {
            SessionEventQueue.requestInGameReturnToBattleRoom()
        }
    })

    modsViewModel.configure(
        modRepository = modRepository,
        gameSession = gameSession,
        loadingDialogViewModel = loadingDialogViewModel,
        dialogViewModel = dialogViewModel,
        onModsReloaded = {
            mapCatalogFactory.invalidateCaches()
        },

    )

    val sessionCommands = SessionCommands(
        gameSession = gameSession,
        enginePreparation = enginePreparation,
        gameStartMonitor = gameStartMonitor,
        settingsViewModel = settingsViewModel,
        settingsRepository = settingsRepository,
        settingsModel = settingsModel,
        modsViewModel = modsViewModel,
        navigator = { navigator },
        refreshMainMenu = ::refreshMainMenu,
        onQuit = onQuit,
    )
    val gameReadyObserver = GameReadyObserver(
        gameLaunchCommands = gameLaunchCommands,
        exitRwGameToMainMenu = sessionCommands::exitRwGameToMainMenu,
        autoReturnMainMenuAfterGameReady = options.autoReturnMainMenuAfterGameReady,
        autoStartSecondBattleRoom = options.autoStartBattleRoomTwice
    )

    resourceBrowserViewModel.configure(
        searchResources = resourceBrowserRepository::searchBlocking,
        downloadResource = resourceBrowserRepository::download,
        loadingDialogViewModel = loadingDialogViewModel,
        dialogViewModel = dialogViewModel,
        showUnavailableDialog = appDialogCommands::showUnavailable,
        onDownloaded = { type ->
            when (type) {
                ResourceType.Mod -> {
                    modsViewModel.reloadAvailableAndRefresh()
                    // A downloaded mod may bundle maps; drop cached built-in lists so they appear.
                    mapCatalogFactory.invalidateCaches()
                }

                ResourceType.Map -> {
                    levelSelectViewModel.updateMaps(LevelSelectMode.CustomMaps)
                }
            }
        },

    )

    val navigationEffects = NavigationEffects(
        gameSurfaceCoordinator = gameSurfaceCoordinator,
        actions = actions,
        battleRoomViewModel = battleRoomViewModel,
        battleRoomLaunchCommands = battleRoomLaunchCommands,
        replaySelectViewModel = replaySelectViewModel,
        multiplayerViewModel = multiplayerViewModel,
        modsViewModel = modsViewModel,
        resourceBrowserViewModel = resourceBrowserViewModel,
        settingsRepository = settingsRepository,
        settingsModel = settingsModel,
        refreshMainMenu = ::refreshMainMenu,
        autoStartSinglePlayerFromUi = options.autoStartSinglePlayerFromUi,
        autoStartBattleRoom = options.autoStartBattleRoom,
    )
    navigator = AppNavigator(
        initialScreen = AppScreen.Loading,
        onScreenChanged = navigationEffects::onScreenChanged,
    )
    val onBack: () -> Unit = {
        when (backActionForScreen(navigator.current)) {
            BackNavigationAction.ShowExitDialog -> {
                gameDialogCommands.showExitGameDialog(sessionCommands::exitRwGameToMainMenu)
            }

            BackNavigationAction.MainMenu -> {
                sessionCommands.saveCurrentScreenStateBeforeMainMenu()
                if (!navigator.pop()) navigator.resetTo(AppScreen.MainMenu)
            }

            BackNavigationAction.LevelSelect -> actions.levelSelect(LevelSelectAction.Back)
            BackNavigationAction.BattleRoom -> actions.battleRoom(BattleRoomAction.Back)
            BackNavigationAction.CloseModWindow -> sessionCommands.closeInGameModWindow()
        }
    }
    val appViewModel = bootstrap.viewModelOwner.get(AppViewModel::class) {
        AppViewModel(
            bootstrap = bootstrap,
            navigator = navigator,
            canResumeMainMenu = gameSession::canResume,
            menuBackgroundVisible = { gameSurfaceCoordinator.presentation.menuBackgroundVisible },
            onBack = onBack,
            closeModWindow = sessionCommands::closeInGameModWindow,
            refreshInGameOverlay = { gameSurfaceCoordinator.updateInGameOverlay(it, navigator.current) },
        )
    }
    var frameLoop: OwnedFrameLoop? = null
    val session = AppSession(
        appViewModel = appViewModel,
        onClose = {
            p2pPreparation.close()
            frameLoop?.close()
            scheduler.stop()
            SessionEventQueue.setEventObserver(null)
        },
        viewModelOwner = bootstrap.viewModelOwner,
    )
    StartupCoordinator(
        battleRoomViewModel = battleRoomViewModel,
        enginePreparation = enginePreparation,
    ).start(startupTargetScreen)

    AppUseCases(
        actions = actions,
        navigator = navigator,
        platformBridge = platformBridge,
        settingsRepository = settingsRepository,
        settingsModel = settingsModel,
        refreshScreen = { gameSurfaceCoordinator.apply(navigator.current) },
        levelSelectViewModel = levelSelectViewModel,
        battleRoomViewModel = battleRoomViewModel,
        multiplayerViewModel = multiplayerViewModel,
        multiplayerConnectionCommands = multiplayerConnectionCommands,
        battleRoomAdminCommands = battleRoomAdminCommands,
        battleRoomLaunchCommands = battleRoomLaunchCommands,
        modsViewModel = modsViewModel,
        resourceBrowserViewModel = resourceBrowserViewModel,
        resumeRwGame = gameLaunchCommands::resumeRwGame,
        enterRwGame = gameLaunchCommands::enterRwGame,
        enterReplay = gameLaunchCommands::enterReplay,
        enterSavedGame = gameLaunchCommands::enterSavedGame,
        quitApp = sessionCommands::quitApp,
        discardGame = { gameLaunchCommands.showDiscardGameDialog(sessionCommands::discardRunningGame) },
        showAboutDialog = appDialogCommands::showAboutDialog,
        clearPendingStartState = gameStartMonitor::clear,
        showUnavailableDialog = appDialogCommands::showUnavailable,
        canResume = gameSession::canResume,
        showStartNewGameDialog = gameLaunchCommands::showStartNewGameDialog,
    ).install()

    gameSurfaceCoordinator.apply(navigator.current)
    appViewModel.observeModels()

    frameLoop = FrameLoopInstaller(
        viewportProvider = ::rwGameViewport,
        scheduler = scheduler,
        onFrame = { appViewModel.refresh() },
        gameSession = gameSession,
        gameSurfaceCoordinator = gameSurfaceCoordinator,
        enginePreparation = enginePreparation,
        presenter = presenter,
        currentScreen = { navigator.current },
        multiplayerViewModel = multiplayerViewModel,
        battleRoomViewModel = battleRoomViewModel,
        battleRoomLaunchCommands = battleRoomLaunchCommands,
        resourceBrowserViewModel = resourceBrowserViewModel,
        gameDialogCommands = gameDialogCommands,
        sessionCommands = sessionCommands,
        updateViewModel = updateViewModel,
        battleRoomJoinViewModel = battleRoomJoinViewModel,
        p2pPreparation = p2pPreparation,
        gameStartMonitor = gameStartMonitor,
        modsViewModel = modsViewModel,
        gameReadyObserver = gameReadyObserver,
        onBattleRoomClosed = { reason, message ->
            battleRoomJoinViewModel.handleBattleRoomClosed()
            battleRoomLaunchCommands.clearPendingGameStart()
            val showingRoom =
                isBattleRoomOwnedScreen(navigator.current, battleRoomViewModel.isSelectingMapForBattleRoom)
            val returnScreen = battleRoomViewModel.closeRoom()
            if (showingRoom && !navigator.popTo(returnScreen)) navigator.resetTo(returnScreen)
            val text = listOfNotNull(reason, message).joinToString("\n").ifBlank { null }
            text?.let { appDialogCommands.showUnavailable(it) }
        },
    ).install()

    StartupFinalizer(
        currentScreen = { navigator.current },
        multiplayerViewModel = multiplayerViewModel,
        resourceBrowserViewModel = resourceBrowserViewModel,
    ).finish()
    options.joinServer?.let { address ->
        multiplayerConnectionCommands.joinOriginalServer(address, roomLabel = address)
    }
    options.autoReplay?.let { replayName ->
        gameLaunchCommands.enterReplay(
            ReplayEntry(
                id = 0,
                fileName = replayName,
                displayName = replayName,
                replayName = replayName,
                modifiedAt = "",
                sizeLabel = "",
            ),
            startNew = true,
        )
    }
    appViewModel.refresh(force = true)
    return session
}
