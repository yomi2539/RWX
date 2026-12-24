package io.github.rwx.ui.viewmodel

import androidx.lifecycle.viewModelScope
import io.github.rwx.ui.data.ReplayCatalogFactory
import io.github.rwx.ui.model.ReplayEntry
import io.github.rwx.ui.model.ReplaySelectAction
import io.github.rwx.ui.model.ReplaySelectActionHandler
import io.github.rwx.ui.model.ReplaySelectUiState
import kotlinx.coroutines.*

class ReplaySelectViewModel(
    private val catalogFactory: ReplayCatalogFactory,
    private val onAction: ReplaySelectActionHandler = ReplaySelectActionHandler {},
) : StateViewModel<ReplaySelectUiState>(ReplaySelectUiState()) {
    private var loadJob: Job? = null
    private var loadRevision = 0L

    fun refresh() {
        if (cleared) return
        val revision = ++loadRevision
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            try {
                val entries = withContext(Dispatchers.IO) { catalogFactory.create().items() }
                if (!cleared && revision == loadRevision) updateReplays(entries)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                io.github.rwx.logger.warn(error) { "Unable to read replays" }
            }
        }
    }

    suspend fun resolveReplay(replayName: String): ReplayEntry? = withContext(Dispatchers.IO) {
        catalogFactory.create().items().singleOrNull { it.replayName == replayName }
    }

    fun updateReplays(entries: List<ReplayEntry>) {
        publish(ReplaySelectUiState(state.value.revision + 1, entries.toList()))
    }

    fun dispatch(action: ReplaySelectAction, revision: Long = state.value.revision) {
        if (!cleared) state.value.resolveAction(revision, action)?.let(onAction::onAction)
    }
}
