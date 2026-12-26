package io.github.rwx.app

import io.github.rwx.geometry.Viewport
import io.github.rwx.logger
import io.github.rwx.session.GameSession
import io.github.rwx.ui.*
import io.github.rwx.ui.model.SettingsModel
import io.github.rwx.ui.viewmodel.LoadingViewModel

internal class EnginePreparation(
    private val gameSession: GameSession,
    private val loadingViewModel: LoadingViewModel,
    private val navigator: AppNavigator,
) {
    fun request(mapPath: String?, target: LaunchTarget) {
        if (mapPath != null) {
            gameSession.requestMap(mapPath)
            navigator.startGame(mapPath, PageRoute.MainMenu)
            return
        }
        val phase =
            if (target == LaunchTarget.Page(PageRoute.MainMenu) && SettingsModel.showBackgroundBattleDemo.value) {
                StartupPhase.BackgroundDeferred
            } else StartupPhase.EngineDeferred
        loadingViewModel.update(gameSession.loadingStatus())
        navigator.beginStartup(target, phase)
    }

    fun renderLoadingFrame(canvasViewport: Viewport, deltaSeconds: Float) {
        val loading = navigator.snapshot as? AppFlowState.Loading ?: return
        when (loading.phase) {
            StartupPhase.EngineDeferred -> navigator.advanceStartup(StartupPhase.EngineRequested)
            StartupPhase.EngineRequested -> {
                gameSession.prepareEngineAsync(canvasViewport)
                navigator.advanceStartup(StartupPhase.EngineAwaiting)
            }

            StartupPhase.EngineAwaiting -> {
                if (gameSession.isPreparingEngine()) return
                val engine = gameSession.preload(canvasViewport)
                engine.settingsEngine.numIncompleteLoadAttempts = 0
                engine.settingsEngine.numLoadsSinceRunningGameOrNormalExit = 0
                engine.settingsEngine.save()
                navigator.completeStartup()
            }

            StartupPhase.BackgroundDeferred -> navigator.advanceStartup(StartupPhase.BackgroundRequested)
            StartupPhase.BackgroundRequested -> {
                gameSession.prepareMenuBackgroundAsync(canvasViewport)
                gameSession.setGameVisible(true, canvasViewport, uiOverlay = true)
                navigator.advanceStartup(StartupPhase.BackgroundAwaiting)
                renderBackgroundFrame(canvasViewport, deltaSeconds)
            }

            StartupPhase.BackgroundAwaiting, StartupPhase.BackgroundReadyFrame ->
                renderBackgroundFrame(canvasViewport, deltaSeconds)
        }
        if (navigator.snapshot is AppFlowState.Loading) loadingViewModel.update(gameSession.loadingStatus())
    }

    private fun renderBackgroundFrame(viewport: Viewport, deltaSeconds: Float) {
        gameSession.mapLoadError(null)?.let { error ->
            logger.warn(error) { "Unable to prepare menu background" }
            navigator.resetTo(PageRoute.MainMenu)
            return
        }
        gameSession.updateFrame(viewport, deltaSeconds, drainVisibleLayerBuffers = true)
        val phase = (navigator.snapshot as? AppFlowState.Loading)?.phase ?: return
        if (!gameSession.isPreparingMap() && gameSession.isMenuBackgroundActive()) {
            if (phase == StartupPhase.BackgroundReadyFrame) navigator.completeStartup()
            else navigator.advanceStartup(StartupPhase.BackgroundReadyFrame)
        } else navigator.advanceStartup(StartupPhase.BackgroundAwaiting)
    }
}
