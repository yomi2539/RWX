package io.github.rwx.app

import io.github.rwx.ui.viewmodel.*
import com.corrodinggames.rts.gameFramework.GameEngine
import io.github.rwx.geometry.Viewport
import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppScreen

internal class FrameDriver(
    private val gameSession: GameSession,
    private val currentScreen: () -> AppScreen,
    private val canvasViewport: () -> Viewport,
    private val coreEventDispatcher: CoreEventDispatcher,
    private val updateViewModel: UpdateViewModel,
    private val battleRoomViewModel: BattleRoomViewModel,
    private val battleRoomLaunchCommands: BattleRoomLaunchCommands,
    private val battleRoomJoinViewModel: BattleRoomJoinViewModel,
    private val p2pPreparation: P2PJoinPreparationViewModel,
    private val gameStartMonitor: GameStartMonitor,
    private val gameLifecycleObserver: GameLifecycleObserver,
    private val modsViewModel: ModsViewModel,
    private val gameFrameRenderer: GameFrameRenderer,
    private val gameReadyObserver: GameReadyObserver,
) {
    private var nextBattleRoomNetworkPollMillis: Long = 0L

    fun drive(deltaSeconds: Float, isRenderLoopFrame: Boolean = false) {
        p2pPreparation.drive()
        if (modsViewModel.driveReload()) {
            return
        }
        coreEventDispatcher.drain()
        battleRoomLaunchCommands.driveDeferredNetworkGameStart()
        updateViewModel.maybeRequestAutomatic(currentScreen() == AppScreen.MainMenu)
        updateViewModel.drive()
        driveBattleRoomNetworkPolling(isRenderLoopFrame)
        battleRoomJoinViewModel.drive()
        gameStartMonitor.drive()
        gameLifecycleObserver.drive(
            screen = currentScreen(),
            isStartingMap = gameStartMonitor.isPending ||
                    battleRoomJoinViewModel.isPending,
        )
        val isExternalBattleRoomJoinPending = battleRoomJoinViewModel.isPending
        val canResumeForFrame = !isExternalBattleRoomJoinPending && gameSession.canResume()
        gameFrameRenderer.render(
            screen = currentScreen(),
            isBattleRoomJoinPending = isExternalBattleRoomJoinPending,
            canResumeForFrame = canResumeForFrame,
            canvasViewport = canvasViewport(),
            deltaSeconds = deltaSeconds,
        )
        driveMusicOutsideRwFrame(currentScreen(), deltaSeconds)
        val isVisibleRwGameReady = currentScreen() == AppScreen.InGame &&
                !isExternalBattleRoomJoinPending &&
                gameSession.isReadyForDisplay()
        gameReadyObserver.drive(
            isRenderLoopFrame = isRenderLoopFrame,
            currentScreen = currentScreen(),
            isVisibleRwGameReady = isVisibleRwGameReady,
        )
    }

    private fun driveBattleRoomNetworkPolling(isRenderLoopFrame: Boolean) {
        val nowMillis = System.currentTimeMillis()
        val shouldPoll = shouldPollConnectedBattleRoomNetwork(
            isRenderLoopFrame = isRenderLoopFrame,
            screen = currentScreen(),
            nowMillis = nowMillis,
            nextPollMillis = nextBattleRoomNetworkPollMillis,
        )
        if (!shouldPoll) return

        nextBattleRoomNetworkPollMillis = nowMillis + BATTLE_ROOM_NETWORK_POLL_INTERVAL_MILLIS
        battleRoomViewModel.updateFromNetwork(refreshNetworkStatus = false)
    }

    private fun driveMusicOutsideRwFrame(screen: AppScreen, deltaSeconds: Float) {
        if (screen == AppScreen.InGame) return
        if (gameSession.isMenuBackgroundActive()) return
        val musicManager = GameEngine.getInstance()?.musicManager ?: return
        musicManager.update((deltaSeconds * 60f).coerceIn(0f, 3f))
    }
}

private const val BATTLE_ROOM_NETWORK_POLL_INTERVAL_MILLIS = 500L

internal fun shouldPollConnectedBattleRoomNetwork(
    isRenderLoopFrame: Boolean,
    screen: AppScreen,
    nowMillis: Long,
    nextPollMillis: Long,
): Boolean =
    isRenderLoopFrame &&
            screen == AppScreen.BattleRoom &&
            nowMillis >= nextPollMillis
