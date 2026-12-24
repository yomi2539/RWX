package io.github.rwx.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Session-owned presentation state. Only this owner can publish immutable snapshots. */
abstract class StateViewModel<S>(initialState: S) : ViewModel() {
    protected val mutableState = MutableStateFlow(initialState)
    val state: StateFlow<S> = mutableState.asStateFlow()
    @Volatile
    protected var cleared = false
        private set

    protected fun publish(next: S) {
        if (!cleared) mutableState.value = next
    }

    final override fun onCleared() {
        cleared = true
        dispose()
    }

    protected open fun dispose() {}
}
