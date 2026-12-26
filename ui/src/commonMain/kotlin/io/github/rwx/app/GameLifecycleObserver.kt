package io.github.rwx.app

import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.GamePhase

internal class GameLifecycleObserver(
    private val gameSession: GameSession,
    private val navigator: AppNavigator,
    private val onGameClosed: () -> Unit,
) {
    fun drive(isJoinPending: Boolean) {
        val playing = navigator.snapshot as? AppFlowState.Playing ?: return
        if (isJoinPending || playing.phase is GamePhase.Starting ||
            gameSession.isPreparingEngine() || gameSession.isPreparingMap()) return
        if (gameSession.canResume()) navigator.markGameReady()
        else if (playing.phase == GamePhase.Running || gameSession.mapLoadError() != null) onGameClosed()
    }
}
