package io.github.rwx.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.rwx.app.AppSession
import io.github.rwx.ui.platform.PlatformComposeHost
import io.github.rwx.ui.viewmodel.LocalUiViewModelOwner
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.dropWhile


class AndroidComposeOverlay(
    initialState: AppUiState,
    hostFactory: (onDispose: () -> Unit) -> PlatformComposeHost,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) : PlatformComposeHost {
    private val mainHandler = Handler(Looper.getMainLooper())

    init {
        checkMain()
    }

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
            val snapshot by state.collectAsStateWithLifecycle()
            val parent = LocalLifecycleOwner.current
            val owner = session?.viewModelOwner
            DisposableEffect(parent, owner) {
                val observer = LifecycleEventObserver { _, _ -> owner?.updateLifecycle(parent.lifecycle.currentState) }
                parent.lifecycle.addObserver(observer)
                owner?.updateLifecycle(parent.lifecycle.currentState)
                onDispose { parent.lifecycle.removeObserver(observer) }
            }
            CompositionLocalProvider(LocalUiViewModelOwner provides owner, LocalLifecycleOwner provides (owner ?: parent)) {
                AppOverlayContent(
                    state = snapshot,
                    dispatch = { session?.dispatch(it) },
                    presentation = rememberAppOverlayPresentation(snapshot),
                    onModalVisibilityChanged = { visible ->
                        mainHandler.post {
                            if (!disposed && modalVisible != visible) {
                                modalVisible = visible
                                syncVisibility()
                            }
                        }
                    },
                    onScreenVisibilityChanged = { visible ->
                        mainHandler.post {
                            if (!disposed && screenVisible != visible) {
                                screenVisible = visible
                                syncVisibility()
                            }
                        }
                    },
                )
            }
        }
        scope.launch {
            state.collect {
                mainHandler.post { if (!disposed) syncVisibility() }
            }
        }
    }

    private fun syncVisibility() {
        val snapshot = state.value
        val visible = snapshot.showComposeOverlay ||
                ((modalVisible || screenVisible) && snapshot.composeEnabled && !snapshot.legacyOverlayVisible && snapshot.enableAnimations)
        if (lastVisible != visible) {
            lastVisible = visible
            host.setVisible(visible)
        }
    }

    fun attach(session: AppSession) {
        if (!isMain()) {
            mainHandler.post { attach(session) }
            return
        }
        if (disposed || this.session === session) return
        check(this.session == null) { "The overlay is already attached to a session" }
        this.session = session
        bindState(session.uiState, session::setComposeUiEnabled)
    }

    internal fun bindState(sessionState: StateFlow<AppUiState>, setEnabled: (Boolean) -> Unit) {
        checkMain()
        if (disposed) return
        check(disableSession == null) { "The overlay state is already bound" }
        disableSession = { setEnabled(false) }
        scope.launch {
            sessionState.dropWhile { !it.composeEnabled }.collect { state.value = it }
        }
        setEnabled(true)
    }

    override val isVisible: Boolean get() = host.isVisible

    override fun setContent(content: @Composable () -> Unit) {
        checkMain()
        if (!disposed) host.setContent(content)
    }

    override fun setVisible(visible: Boolean) {
        checkMain()
        if (!disposed) host.setVisible(visible)
    }

    override fun requestFocus() {
        checkMain()
        if (!disposed) host.requestFocus()
    }

    override fun dispose() {
        checkMain()
        if (disposed) return
        try {
            host.dispose()
        } finally {
            release()
        }
    }

    private fun release() {
        if (disposed) return
        disposed = true
        scope.cancel()
        val disable = disableSession
        disableSession = null
        session = null
        disable?.invoke()
    }

    private fun checkMain() {
        check(isMain()) { "Compose overlay lifecycle operations must run on the main thread" }
    }

    private fun isMain(): Boolean = Looper.getMainLooper().isCurrentThread
}
