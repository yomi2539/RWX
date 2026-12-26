package io.github.rwx.app

import com.corrodinggames.rts.gameFramework.GameEngine
import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.viewmodel.ModsViewModel
import io.github.rwx.ui.viewmodel.UpdateViewModel

internal class FrameDriver(
    private val modsViewModel: ModsViewModel,
    private val navigator: AppNavigator,
    private val host: AppHost,
    private val game: AppGame,
    private val multiplayer: AppMultiplayer,
    private val updateViewModel: UpdateViewModel,
    private val coreEventDispatcher: CoreEventDispatcher,
    private val gameFrameRenderer: GameFrameRenderer,
) {
    fun drive(deltaSeconds: Float, isRenderLoopFrame: Boolean = false) {
        multiplayer.preparation.drive()
        if (modsViewModel.driveReload()) {
            return
        }
        coreEventDispatcher.drain()
        multiplayer.launcher.driveDeferredNetworkGameStart()
        updateViewModel.maybeRequestAutomatic(navigator.snapshot.page == PageRoute.MainMenu)
        updateViewModel.drive()
        multiplayer.pollNetwork(isRenderLoopFrame)
        multiplayer.joining.drive()
        game.startMonitor.drive()
        game.lifecycleObserver.drive(
            isJoinPending = multiplayer.joining.isPending,
        )
        val isExternalBattleRoomJoinPending = multiplayer.joining.isPending
        val canResumeForFrame = !isExternalBattleRoomJoinPending && game.gameSession.canResume()
        gameFrameRenderer.render(
            state = navigator.snapshot,
            isBattleRoomJoinPending = isExternalBattleRoomJoinPending,
            canResumeForFrame = canResumeForFrame,
            canvasViewport = host.viewport(),
            deltaSeconds = deltaSeconds,
        )
        driveMusicOutsideRwFrame(navigator.snapshot, deltaSeconds)
        val isVisibleRwGameReady = navigator.snapshot is AppFlowState.Playing &&
                !isExternalBattleRoomJoinPending &&
                game.gameSession.isReadyForDisplay()
        game.readyObserver.drive(
            isRenderLoopFrame = isRenderLoopFrame,
            currentState = navigator.snapshot,
            isVisibleRwGameReady = isVisibleRwGameReady,
        )
    }

    private fun driveMusicOutsideRwFrame(state: AppFlowState, deltaSeconds: Float) {
        if (state is AppFlowState.Playing) return
        if (game.gameSession.isMenuBackgroundActive()) return
        val musicManager = GameEngine.getInstance()?.musicManager ?: return
        musicManager.update((deltaSeconds * 60f).coerceIn(0f, 3f))
    }
}
