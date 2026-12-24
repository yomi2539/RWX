package io.github.rwx.app

import io.github.rwx.ui.viewmodel.*
import io.github.rwx.geometry.Viewport
import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppScreen
import io.github.rwx.session.SessionEventQueue

internal class FrameLoopInstaller(
    private val viewportProvider: () -> Viewport,
    private val scheduler: FrameScheduler,
    private val clock: FrameClock = SystemNanoFrameClock(),
    private val onFrame: () -> Unit,
    private val gameSession: GameSession,
    private val gameSurfaceCoordinator: GameSurfaceCoordinator,
    private val enginePreparation: EnginePreparation,
    private val presenter: GameFramePresenter,
    private val currentScreen: () -> AppScreen,
    private val multiplayerViewModel: MultiplayerViewModel,
    private val battleRoomViewModel: BattleRoomViewModel,
    private val battleRoomLaunchCommands: BattleRoomLaunchCommands,
    private val resourceBrowserViewModel: ResourceBrowserViewModel,
    private val gameDialogCommands: GameDialogCommands,
    private val sessionCommands: SessionCommands,
    private val updateViewModel: UpdateViewModel,
    private val battleRoomJoinViewModel: BattleRoomJoinViewModel,
    private val p2pPreparation: P2PJoinPreparationViewModel,
    private val gameStartMonitor: GameStartMonitor,
    private val modsViewModel: ModsViewModel,
    private val gameReadyObserver: GameReadyObserver,
    private val onBattleRoomClosed: (reason: String?, message: String?) -> Unit,
) {
    fun install(): OwnedFrameLoop {
        SessionEventQueue.setEventObserver(gameDialogCommands::requestOverlayForQueuedEvent)

        val coreEventDispatcher = CoreEventDispatcher(
            currentScreen = currentScreen,
            multiplayerViewModel = multiplayerViewModel,
            battleRoomViewModel = battleRoomViewModel,
            battleRoomLaunchCommands = battleRoomLaunchCommands,
            resourceBrowserViewModel = resourceBrowserViewModel,
            gameDialogCommands = gameDialogCommands,
            openInGameSettings = sessionCommands::openInGameSettings,
            requestInGameSurrender = sessionCommands::requestInGameSurrender,
            exitRwGameToMainMenu = sessionCommands::exitRwGameToMainMenu,
            returnRwGameToBattleRoom = sessionCommands::returnRwGameToBattleRoom,
            openInGameModWindow = sessionCommands::openInGameModWindow,
            closeInGameModWindow = sessionCommands::closeInGameModWindow,
            refreshMenuBackground = {
                gameSurfaceCoordinator.apply(currentScreen())
            },
            onBattleRoomClosed = onBattleRoomClosed,
        )
        val gameFrameRenderer = GameFrameRenderer(
            gameSession = gameSession,
            gameSurfaceCoordinator = gameSurfaceCoordinator,
            enginePreparation = enginePreparation,
            presenter = presenter,
        )
        val frameDriver = FrameDriver(
            gameSession = gameSession,
            currentScreen = currentScreen,
            canvasViewport = { viewportProvider() },
            coreEventDispatcher = coreEventDispatcher,
            updateViewModel = updateViewModel,
            battleRoomViewModel = battleRoomViewModel,
            battleRoomLaunchCommands = battleRoomLaunchCommands,
            battleRoomJoinViewModel = battleRoomJoinViewModel,
            p2pPreparation = p2pPreparation,
            gameStartMonitor = gameStartMonitor,
            gameLifecycleObserver = GameLifecycleObserver(gameSession, sessionCommands::exitRwGameToMainMenu),
            modsViewModel = modsViewModel,
            gameFrameRenderer = gameFrameRenderer,
            gameReadyObserver = gameReadyObserver,
        )
        return OwnedFrameLoop(scheduler, clock) { delta ->
            frameDriver.drive(delta, isRenderLoopFrame = true)
            onFrame()
        }.also { it.start() }
    }
}
