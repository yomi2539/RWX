package io.github.rwx.app

import io.github.rwx.geometry.Viewport
import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppFlowState

internal class GameFrameRenderer(
    private val gameSession: GameSession,
    private val gameSurfaceCoordinator: GameSurfaceCoordinator,
    private val enginePreparation: EnginePreparation,
    private val presenter: GameFramePresenter,
) {
    fun render(
        state: AppFlowState,
        isBattleRoomJoinPending: Boolean,
        canResumeForFrame: Boolean,
        canvasViewport: Viewport,
        deltaSeconds: Float,
    ) {
        gameSurfaceCoordinator.refresh(state, canResumeForFrame)
        when (FrameSource.from(state, gameSurfaceCoordinator.presentation, isBattleRoomJoinPending)) {
            FrameSource.Game -> gameSession.updateFrame(canvasViewport, deltaSeconds)
            FrameSource.BackgroundBattle, FrameSource.WorldSnapshot ->
                gameSession.updateFrame(canvasViewport, deltaSeconds, drainVisibleLayerBuffers = true)
            FrameSource.Loading -> enginePreparation.renderLoadingFrame(canvasViewport, deltaSeconds)
            FrameSource.Empty -> Unit
        }
        presenter.present()
    }
}
