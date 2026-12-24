package io.github.rwx.ui.viewmodel

import io.github.rwx.ui.model.LoadingDialogHandle
import io.github.rwx.ui.model.LoadingDialogStateStore
import io.github.rwx.ui.model.LoadingDialogSuspension
import io.github.rwx.ui.model.LoadingDialogUiState

class LoadingDialogViewModel(
    private val onVisibilityChanged: (Boolean) -> Unit = {},
) : StateViewModel<LoadingDialogUiState?>(null) {
    private var composeOwned = false
    private val store = LoadingDialogStateStore(::syncPresentation)
    val isVisible: Boolean get() = !cleared && store.isVisible

    fun showProgress(
        title: String,
        message: String,
        progress: Float,
        onDismiss: (() -> Unit)? = null
    ): LoadingDialogHandle =
        if (cleared) LoadingDialogHandle(0L) else store.show(title, message, progress, onDismiss)

    fun showCircular(title: String, message: String, onDismiss: (() -> Unit)? = null): LoadingDialogHandle =
        if (cleared) LoadingDialogHandle(0L) else store.show(title, message, null, onDismiss)

    fun updateProgress(message: String, progress: Float?, handle: LoadingDialogHandle? = null): Boolean =
        !cleared && store.updateProgress(message, progress, handle)

    fun hide() {
        store.hide()
    }

    fun hide(handle: LoadingDialogHandle): Boolean = store.hide(handle)
    fun disableCancellation(handle: LoadingDialogHandle) {
        if (!cleared) store.disableCancellation(handle)
    }

    fun cancel(revision: Long): Boolean = !cleared && store.cancel(revision)
    fun suspendCurrent(): LoadingDialogSuspension? = if (cleared) null else store.suspendCurrent()
    fun resume(token: LoadingDialogSuspension): Boolean = !cleared && store.resume(token)

    /** Compatibility for synchronous legacy callers; async prompts should retain a suspension token. */
    fun temporarilyHide(): Boolean = isVisible && store.suspendCurrent() != null
    fun restoreFromTemporaryHide() {
        store.currentSuspension?.let(store::resume)
    }

    fun setComposeOwned(owned: Boolean) {
        if (cleared || composeOwned == owned) return
        composeOwned = owned
        notifyVisibility()
    }

    private fun syncPresentation() {
        publish(store.snapshot())
        notifyVisibility()
    }

    private fun notifyVisibility(notifyVisibility: Boolean = true) {
        if (notifyVisibility) onVisibilityChanged(isVisible && !composeOwned)
    }

    override fun dispose() {
        store.hide()
    }

    companion object {
        const val LOADING_DIALOG_SCENE_NAME: String = "loading-dialog"
    }
}
