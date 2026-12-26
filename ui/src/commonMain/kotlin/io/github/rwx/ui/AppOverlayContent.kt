package io.github.rwx.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.rwx.app.AppAction
import io.github.rwx.ui.component.*
import io.github.rwx.ui.model.ModsAction
import io.github.rwx.ui.screen.ModHudOverlay
import io.github.rwx.ui.screen.ModWindowScreen
import io.github.rwx.ui.style.StyleScreen
import io.github.rwx.ui.style.StyleTheme

internal class AppOverlayPresentation(val modal: ModalPresentation, val pages: AppNavigationPresentation)

@Composable
internal fun rememberAppOverlayPresentation(state: AppUiState): AppOverlayPresentation =
    AppOverlayPresentation(rememberModalPresentation(state), rememberAppNavigationPresentation(state))


@Composable
internal fun AppOverlayContent(
    state: AppUiState,
    dispatch: (AppAction) -> Unit,
    presentation: AppOverlayPresentation,
    modifier: Modifier = Modifier,
    onModalVisibilityChanged: (Boolean) -> Unit = {},
    onScreenVisibilityChanged: (Boolean) -> Unit = {},
) {
    val modal = presentation.modal
    val pages = presentation.pages
    val canInteract = state.canInteractWithScreen && !modal.isPresent && !pages.isTransitioning
    SideEffect {
        onModalVisibilityChanged(modal.isPresent)
        onScreenVisibilityChanged(pages.isPresent)
    }
    StyleTheme(state) {
        Box(modifier.fillMaxSize()) {
            val snackbarHostState = remember { SnackbarHostState() }
            LaunchedEffect(state.mods?.noticeRevision) {
                val mods = state.mods
                val text = mods?.noticeText.orEmpty()
                val revision = mods?.noticeRevision ?: 0L
                if (mods != null && revision > 0 && text.isNotBlank()) {
                    dispatch(AppAction.Mods(mods.revision, ModsAction.ConsumeNotice(revision)))
                    snackbarHostState.showSnackbar(message = text)
                }
            }
            Box(Modifier.fillMaxSize().blockInputWhile(pages.isTransitioning)) {
                if (state.showComposeOverlay) state.modHud?.let { ModHudOverlay(it) }
                AppNavHost(pages) { action ->
                    if (canInteract) dispatch(action)
                }
                if (state.showComposeOverlay && state.flow is AppFlowState.ModWindow) {
                    StyleScreen(state, { if (canInteract) dispatch(it) }) {
                        state.modWindow?.let { page ->
                            ModWindowScreen(page) {
                                if (canInteract) dispatch(AppAction.ModWindow(page.revision))
                            }
                        }
                    }
                }
                if (state.showComposeOverlay && !modal.isPresent && !pages.isTransitioning) {
                    SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).padding(Spacing.lg))
                }
            }
            AppModalHost(modal, state.enableAnimations,
                { revision, action -> dispatch(AppAction.Dialog(revision, action)) },
                { dispatch(AppAction.LoadingCancel(it)) })
        }
    }
}
