package io.github.rwx.ui.viewmodel

import io.github.rwx.app.OverlayGameInputSink
import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.GameInputEvent
import io.github.rwx.ui.model.ModHudUiState
import io.github.rwx.ui.model.ModWindowUiState

data class GameOverlayUiState(
    val hud: ModHudUiState? = null,
    val window: ModWindowUiState? = null,
    val inputEnabled: Boolean = false,
)

class GameOverlayViewModel(gameSession: GameSession) : StateViewModel<GameOverlayUiState>(GameOverlayUiState()) {
    private val input = OverlayGameInputSink(gameSession)

    fun refresh(screen: AppScreen, inputEnabled: Boolean) {
        val hud =
            UiRegistry.hudSnapshot().takeIf { screen == AppScreen.InGame && it.layers.isNotEmpty() }
        val window = UiRegistry.windowSnapshot().takeIf { screen == AppScreen.ModWindow }
        val enabled = screen == AppScreen.InGame && inputEnabled
        if (!enabled) input.release()
        publish(GameOverlayUiState(hud, window, enabled))
    }

    fun dispatch(event: GameInputEvent) {
        if (cleared || !state.value.inputEnabled || event == GameInputEvent.ReleaseAll) input.release()
        else input.handle(event)
    }

    override fun dispose() {
        input.release()
    }
}
