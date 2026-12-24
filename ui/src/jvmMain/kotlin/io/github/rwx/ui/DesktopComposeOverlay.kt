package io.github.rwx.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.rwx.app.AppSession
import io.github.rwx.ui.platform.PlatformComposeHost
import io.github.rwx.ui.viewmodel.LocalUiViewModelOwner
import io.github.rwx.ui.viewmodel.UiViewModelOwner
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.dropWhile
import javax.swing.SwingUtilities

/** Owns in-frame Compose content from bootstrap through the application session. */
class DesktopComposeOverlay constructor(
    initialState: AppUiState,
    hostFactory: (onDispose: () -> Unit) -> PlatformComposeHost,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val onStateChanged: (AppUiState) -> Unit = {},
) : PlatformComposeHost {
    init {
        checkEdt()
    }

    private val bootstrapOwner = UiViewModelOwner()
    private val state = MutableStateFlow(initialState)
    private var session by mutableStateOf<AppSession?>(null)
    private var disableSession: (() -> Unit)? = null
    private var disposed = false
    private var modalVisible = false
    private var screenVisible = false
    private var lastVisible: Boolean? = null
    private val host = hostFactory(::release)

    init {
        host.setContent {
            val owner = session?.viewModelOwner ?: bootstrapOwner
            val focused = LocalWindowInfo.current.isWindowFocused
            SideEffect { owner.updateLifecycle(if (focused) Lifecycle.State.RESUMED else Lifecycle.State.STARTED) }
            val snapshot by state.collectAsStateWithLifecycle(lifecycle = owner.lifecycle)
            CompositionLocalProvider(LocalUiViewModelOwner provides owner, LocalLifecycleOwner provides owner) {
                ComposeOverlayContent(
                    state = snapshot,
                    dispatch = { session?.dispatch(it) },
                    onModalVisibilityChanged = { visible ->
                        SwingUtilities.invokeLater {
                            if (!disposed && modalVisible != visible) {
                                modalVisible = visible
                                onStateChanged(state.value)
                                syncVisibility()
                            }
                        }
                    },
                    onScreenVisibilityChanged = { visible ->
                        SwingUtilities.invokeLater {
                            if (!disposed && screenVisible != visible) {
                                screenVisible = visible
                                onStateChanged(state.value)
                                syncVisibility()
                            }
                        }
                    },
                )
            }
        }
        // Hidden ComposePanels have no composition yet. Drive visibility independently, and
        // avoid scheduling a native window operation for every loading-progress update.
        scope.launch {
            state.collect { snapshot ->
                SwingUtilities.invokeLater {
                    if (!disposed) {
                        onStateChanged(snapshot)
                        syncVisibility()
                    }
                }
            }
        }
    }

    private fun syncVisibility() {
        val snapshot = state.value
        val visible = snapshot.showComposeOverlay || hasRetainedOverlay
        if (lastVisible != visible) {
            lastVisible = visible
            host.setVisible(visible)
        }
    }

    val hasVisibleModal: Boolean
        get() = modalVisible && state.value.composeEnabled && !state.value.legacyOverlayVisible

    val hasRetainedOverlay: Boolean
        get() = state.value.composeEnabled && !state.value.legacyOverlayVisible &&
                (modalVisible || (screenVisible && state.value.enableAnimations))

    fun attach(session: AppSession) {
        checkEdt()
        if (disposed || this.session === session) return
        check(this.session == null) { "The overlay is already attached to a session" }
        this.session = session
        bindState(session.uiState, session::setComposeUiEnabled)
    }

    internal fun bindState(sessionState: StateFlow<AppUiState>, setEnabled: (Boolean) -> Unit) {
        checkEdt()
        if (disposed) return
        check(disableSession == null) { "The overlay state is already bound" }
        disableSession = { setEnabled(false) }
        scope.launch {
            // Enabling is queued on the app dispatcher. Keep the bootstrap screen until its first
            // acknowledgement rather than hiding the window for the session's initial false.
            sessionState.dropWhile { !it.composeEnabled }.collect { state.value = it }
        }
        setEnabled(true)
    }

    override val isVisible: Boolean get() = host.isVisible
    override fun setContent(content: @Composable () -> Unit) {
        checkEdt()
        if (!disposed) host.setContent(content)
    }

    override fun setVisible(visible: Boolean) {
        checkEdt()
        if (!disposed) host.setVisible(visible)
    }

    override fun requestFocus() {
        checkEdt()
        if (!disposed) host.requestFocus()
    }

    override fun dispose() {
        checkEdt()
        if (disposed) return
        try {
            host.dispose()
        } finally {
            release()
        }
    }

    private fun release() {
        checkEdt()
        if (disposed) return
        disposed = true
        scope.cancel()
        bootstrapOwner.close()
        val disable = disableSession
        disableSession = null
        session = null
        disable?.invoke()
    }

    private fun checkEdt() {
        check(SwingUtilities.isEventDispatchThread()) { "Compose overlay lifecycle operations must run on the EDT" }
    }
}
