package io.github.rwx.app

import io.github.rwx.app.ScreenPresentation.Background
import io.github.rwx.app.ScreenPresentation.Game
import io.github.rwx.geometry.Viewport
import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.InGameOverlayState
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.SettingsModel
import io.github.rwx.ui.viewmodel.SettingsViewModel

internal class GameSurfaceCoordinator(
    private val gameSession: GameSession,
    private val settingsViewModel: SettingsViewModel,
    private val viewport: () -> Viewport,
) {
    var presentation: ScreenPresentation = ScreenPresentation.Hidden
        private set
    private var inGameOverlay: InGameOverlayState? = null

    fun updateInGameOverlay(overlay: InGameOverlayState?, state: AppFlowState) {
        inGameOverlay = overlay
        if (state is AppFlowState.Playing) apply(state)
    }

    fun apply(state: AppFlowState) {
        val canResume = gameSession.canResume()
        if (SettingsModel.showBackgroundBattleDemo.value && state.supportsBackgroundBattle && !canResume &&
            !gameSession.isMenuBackgroundActive()
        ) {
            gameSession.prepareMenuBackgroundAsync(viewport())
        }
        settingsViewModel.setActive(state.page == PageRoute.Settings)
        publish(present(state, canResume))
    }

    /** Preparation can finish without navigation or a UI event. */
    fun refresh(state: AppFlowState, canResume: Boolean) {
        val next = present(state, canResume)
        if (next != presentation) publish(next)
    }

    private fun present(state: AppFlowState, canResume: Boolean): ScreenPresentation = when (state) {
        is AppFlowState.Playing -> Game(
            overlay = inGameOverlay,
            hasHud = UiRegistry.hasActiveHudLayers()
        )

        is AppFlowState.ModWindow -> ScreenPresentation.ModWindow
        is AppFlowState.Loading -> ScreenPresentation.Hidden
        is AppFlowState.Pages -> when {
            !state.supportsBackgroundBattle -> ScreenPresentation.Hidden
            canResume -> ScreenPresentation.WorldSnapshot
            SettingsModel.showBackgroundBattleDemo.value -> Background(
                state = when {
                    gameSession.isMenuBackgroundActive() -> BackgroundBattleState.Active
                    gameSession.isPreparingMap() -> BackgroundBattleState.Preparing
                    else -> BackgroundBattleState.Inactive
                }
            )

            else -> ScreenPresentation.Hidden
        }
    }

    private fun publish(next: ScreenPresentation) {
        presentation = next
        gameSession.setMenuWorldSnapshotVisible(next == ScreenPresentation.WorldSnapshot)
        gameSession.setGameVisible(
            next.gameSurface != GameSurface.Hidden,
            viewport(),
            uiOverlay = next.uiOverlay != UiOverlay.None,
            pausedBackground = next.pausedBackground,
        )
    }
}
