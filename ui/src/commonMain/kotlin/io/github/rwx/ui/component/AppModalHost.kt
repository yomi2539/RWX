package io.github.rwx.ui.component

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.model.DialogUiAction
import io.github.rwx.ui.model.DialogUiState
import io.github.rwx.ui.model.LoadingDialogUiState

internal data class ModalContent(val dialog: DialogUiState? = null, val loading: LoadingDialogUiState? = null) {
    val key: String get() = loading?.let { "loading:${it.revision}" } ?: "dialog:${requireNotNull(dialog).revision}"
}

internal class ModalPresentation(val content: ModalContent?, val visibility: MutableTransitionState<Boolean>) {
    val isPresent: Boolean get() = content != null
}

/** Keep the last snapshot and its modal input boundary until the exit transition has finished. */
@Composable
internal fun rememberModalPresentation(state: AppUiState): ModalPresentation {
    val allowed = state.composeEnabled && !state.legacyOverlayVisible
    val current = when {
        !allowed -> null
        state.loadingDialog != null -> ModalContent(loading = state.loadingDialog)
        state.dialog != null -> ModalContent(dialog = state.dialog)
        else -> null
    }
    var retained by remember { mutableStateOf<ModalContent?>(null) }
    if (current != null) retained = current
    else if (!allowed || !state.enableAnimations) retained = null
    val content = current ?: retained
    val visibility = remember(content?.key) { MutableTransitionState(false) }
    visibility.targetState = current != null
    LaunchedEffect(content?.key, visibility.isIdle, visibility.currentState, visibility.targetState) {
        if (visibility.isIdle && !visibility.currentState && !visibility.targetState) retained = null
    }
    return ModalPresentation(content, visibility)
}

@Composable
internal fun AppModalHost(
    presentation: ModalPresentation,
    enableAnimations: Boolean,
    onDialogAction: (Long, DialogUiAction) -> Unit,
    onLoadingCancel: (Long) -> Unit,
) {
    val stateHolder = rememberSaveableStateHolder()
    val content = presentation.content
    var previousKey by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(content?.key) {
        if (previousKey != content?.key) {
            previousKey?.let(stateHolder::removeState)
            previousKey = content?.key
        }
    }
    if (content != null) {
        stateHolder.SaveableStateProvider(content.key) {
            val loading = content.loading
            val dialog = content.dialog
            if (loading != null) {
                AppLoadingDialog(loading, enableAnimations, presentation.visibility) { onLoadingCancel(loading.revision) }
            } else if (dialog != null) {
                AppDialog(dialog, enableAnimations, presentation.visibility) { onDialogAction(dialog.revision, it) }
            }
        }
    }
}
