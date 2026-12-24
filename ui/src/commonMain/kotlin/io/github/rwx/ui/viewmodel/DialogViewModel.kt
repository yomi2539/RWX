package io.github.rwx.ui.viewmodel

import androidx.lifecycle.viewModelScope
import io.github.rwx.ui.model.*
import kotlinx.coroutines.launch

class DialogViewModel(
    private val onVisibilityChanged: (Boolean) -> Unit = {},
) : StateViewModel<DialogUiState?>(null) {
    private val choiceLock = Any()
    private val pendingChoices = mutableSetOf<DialogInputChoice>()

    @Volatile
    private var closed = false
    private var composeOwned = false
    private val store = DialogStateStore(onChanged = ::syncPresentation)

    /** Logical visibility is independent of which renderer owns the modal. */
    val isVisible: Boolean get() = !closed && store.isVisible
    fun refreshValidity() {
        if (!closed) store.refreshValidity()
    }

    fun show(dialog: Dialog, isValid: () -> Boolean = { true }) {
        if (closed) return
        val input = dialog.textInput
        val choose = input?.onChooseInput
        val ownedDialog = if (choose == null) dialog else dialog.copy(
            textInput = input.copy(onChooseInput = { complete ->
                choose { choice -> postChoice(choice, complete) }
            }),
        )
        store.show(ownedDialog, isValid)
    }

    fun hide() {
        if (!closed) store.hide()
    }

    fun hide(revision: Long) {
        if (!closed) store.hide(revision)
    }

    fun dispatch(revision: Long, action: DialogUiAction): Boolean = !closed && store.dispatch(revision, action)

    /** Terminal, frontend-confined close. Chooser callbacks may still arrive on other threads. */
    override fun dispose() {
        val pending = synchronized(choiceLock) {
            if (closed) return
            closed = true
            pendingChoices.toList().also { pendingChoices.clear() }
        }
        try {
            store.hide()
        } finally {
            // A cancelled Main task may never run. Its resource cleanup cannot live only in its body.
            pending.forEach { it.dispose() }
        }
    }

    private fun postChoice(choice: DialogInputChoice?, complete: (DialogInputChoice?) -> Unit) {
        val accepted = synchronized(choiceLock) {
            if (closed) false else {
                choice?.let(pendingChoices::add)
                true
            }
        }
        if (!accepted) {
            choice?.dispose()
            return
        }
        viewModelScope.launch {
            val deliver = synchronized(choiceLock) {
                pendingChoices.remove(choice)
                !closed
            }
            if (deliver) complete(choice) else choice?.dispose()
        }.invokeOnCompletion { error ->
            if (error != null) {
                synchronized(choiceLock) { pendingChoices.remove(choice) }
                choice?.dispose()
            }
        }
    }

    fun setComposeOwned(owned: Boolean) {
        if (closed || composeOwned == owned) return
        composeOwned = owned
        notifyVisibility()
    }

    private fun syncPresentation() {
        publish(if (closed) null else store.snapshot())
        notifyVisibility()
    }

    private fun notifyVisibility(notifyVisibility: Boolean = true) {
        if (notifyVisibility) onVisibilityChanged(isVisible && !composeOwned)
    }
}
