package io.github.rwx.ui.viewmodel

import io.github.rwx.session.GameLoadingStatus
import io.github.rwx.ui.model.LoadingUiState

class LoadingViewModel : StateViewModel<LoadingUiState>(LoadingUiState()) {

    fun update(status: GameLoadingStatus) {
        publish(LoadingUiState.from(status).copy(uiTexturesWarmingUp = state.value.uiTexturesWarmingUp))
    }

    fun showUiTextureWarmup() {
        publish(state.value.copy(uiTexturesWarmingUp = true))
    }

    fun hideUiTextureWarmup() {
        publish(state.value.copy(uiTexturesWarmingUp = false))
    }

    fun isUiTextureWarmupVisible(): Boolean = state.value.uiTexturesWarmingUp

    companion object {
        const val LOADING_SCENE_NAME: String = "loading-scene"
        const val GAME_LOADING_SCENE_NAME: String = "game-loading-scene"
        const val LOADING_LABEL: String = "Loading..."
    }
}
