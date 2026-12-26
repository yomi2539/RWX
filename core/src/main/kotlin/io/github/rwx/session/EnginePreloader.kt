package io.github.rwx.session

import io.github.rwx.geometry.Viewport
import io.github.rwx.logger
import kotlinx.coroutines.Job
import java.util.concurrent.atomic.AtomicReference

internal sealed interface EnginePreloadState {
    data object Idle : EnginePreloadState
    data class Loading(val ticket: EngineWorkTracker.Ticket) : EnginePreloadState
    data object Ready : EnginePreloadState
    data class Failed(val error: Throwable) : EnginePreloadState
}

/** Owns preload lifetime and its work lease independently of engine creation and viewport setup. */
internal class EnginePreloader(
    private val work: EngineWorkTracker,
    private val prepare: (Viewport) -> Unit,
    private val onStarted: (Viewport) -> Unit,
    private val taskName: () -> String,
    private val launch: (String, suspend () -> Unit) -> Job = { name, task -> launchOnIO(name) { task() } },
) {
    private val state = AtomicReference<EnginePreloadState>(EnginePreloadState.Idle)
    val snapshot: EnginePreloadState get() = state.get()
    val isPreparing: Boolean get() = snapshot is EnginePreloadState.Loading

    fun prepare(viewport: Viewport) {
        while (true) {
            val current = snapshot
            if (current is EnginePreloadState.Loading) return
            val loading = EnginePreloadState.Loading(work.begin(EngineWorkTracker.Kind.Preload))
            if (!state.compareAndSet(current, loading)) {
                work.end(loading.ticket)
                continue
            }
            try {
                onStarted(viewport)
                logger.info { "Preparing engine asynchronously" }
                launch(taskName()) {
                    val startedAt = System.nanoTime()
                    runCatching { prepare.invoke(viewport) }
                        .onSuccess {
                            state.compareAndSet(loading, EnginePreloadState.Ready)
                            logger.info { "Prepared engine asynchronously: ${(System.nanoTime() - startedAt) / 1_000_000L}ms" }
                        }
                        .onFailure { error -> fail(loading, error) }
                }.invokeOnCompletion { error ->
                    if (error != null) fail(loading, error)
                    work.end(loading.ticket)
                }
            } catch (error: Throwable) {
                fail(loading, error)
                work.end(loading.ticket)
            }
            return
        }
    }

    fun engineReady() {
        while (true) {
            val current = snapshot
            if (current is EnginePreloadState.Loading || current == EnginePreloadState.Ready) return
            if (state.compareAndSet(current, EnginePreloadState.Ready)) return
        }
    }

    fun reset(engineAvailable: Boolean) {
        state.set(if (engineAvailable) EnginePreloadState.Ready else EnginePreloadState.Idle)
    }

    private fun fail(loading: EnginePreloadState.Loading, error: Throwable) {
        if (state.compareAndSet(loading, EnginePreloadState.Failed(error))) {
            logger.error(error) { "Async engine preload failed" }
        }
    }
}
