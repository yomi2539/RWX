package io.github.rwx.ui.viewmodel

import androidx.lifecycle.viewModelScope
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.ui.data.MapCatalogFactory
import io.github.rwx.ui.model.LevelSelectAction
import io.github.rwx.ui.model.LevelSelectActionHandler
import io.github.rwx.ui.model.LevelSelectMode
import io.github.rwx.ui.model.LevelSelectUiState
import kotlinx.coroutines.*

class LevelSelectViewModel(
    private val catalogFactory: MapCatalogFactory,
    private val onAction: LevelSelectActionHandler = LevelSelectActionHandler {},
) : StateViewModel<LevelSelectUiState>(LevelSelectUiState()) {
    private var loadJob: Job? = null

    fun updateMaps(mode: LevelSelectMode, availableModes: List<LevelSelectMode>? = null) {
        if (cleared) return
        val modes = availableModes?.takeIf { it.isNotEmpty() } ?: state.value.availableModes
        val effectiveMode = mode.takeIf { it in modes } ?: modes.first()
        val revision = state.value.revision + 1
        loadJob?.cancel()
        publish(LevelSelectUiState(revision, effectiveMode, availableModes = modes, isLoading = true))
        loadJob = viewModelScope.launch {
            try {
                val entries = withContext(Dispatchers.IO) { catalogFactory.create(effectiveMode).items() }
                if (!cleared && state.value.revision == revision) publish(
                    state.value.copy(
                        maps = entries.toList(),
                        isLoading = false
                    )
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (!cleared && state.value.revision == revision) {
                    logger.warn(error) { "Failed to load maps for ${effectiveMode.name}" }
                    publish(state.value.copy(isLoading = false, loadError = I18n.levelselect.loadError()))
                }
            }
        }
    }

    fun dispatch(action: LevelSelectAction, revision: Long = state.value.revision) {
        if (!cleared) state.value.resolveAction(revision, action)?.let(onAction::onAction)
    }
}
