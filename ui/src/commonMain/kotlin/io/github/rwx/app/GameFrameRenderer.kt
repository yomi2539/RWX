package io.github.rwx.app

import io.github.rwx.geometry.Viewport
import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppScreen

internal class GameFrameRenderer(
    private val gameSession: GameSession,
    private val gameSurfaceCoordinator: GameSurfaceCoordinator,
    private val enginePreparation: EnginePreparation,
    private val presenter: GameFramePresenter,
) {
    fun render(
        screen: AppScreen,
        isBattleRoomJoinPending: Boolean,
        canResumeForFrame: Boolean,
        canvasViewport: Viewport,
        deltaSeconds: Float,
    ) {
        gameSurfaceCoordinator.refresh(screen, canResumeForFrame)
        val source = FrameSource.from(
            presentation = gameSurfaceCoordinator.presentation,
            isJoinPending = isBattleRoomJoinPending,
            isStartupMenuBackgroundLoading = enginePreparation.isStartupMenuBackgroundLoading(screen),
            isEngineLoading = enginePreparation.isEngineLoading(screen),
        )
        when (source) {
            FrameSource.Game -> gameSession.updateFrame(canvasViewport, deltaSeconds)
            FrameSource.BackgroundBattle ->
                gameSession.updateFrame(canvasViewport, deltaSeconds, drainVisibleLayerBuffers = true)

            FrameSource.Loading -> when {
                enginePreparation.isStartupMenuBackgroundLoading(screen) ->
                    enginePreparation.renderStartupMenuBackgroundLoadingFrame(canvasViewport, deltaSeconds)
                enginePreparation.isEngineLoading(screen) ->
                    enginePreparation.renderEngineLoadingFrame(canvasViewport)
                else -> Unit
            }
            FrameSource.Empty -> Unit
        }
        enginePreparation.updateLoadingStatus(screen)
        presenter.present()
    }
}
