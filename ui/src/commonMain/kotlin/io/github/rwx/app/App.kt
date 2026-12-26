package io.github.rwx.app

import io.github.rwx.geometry.Viewport
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.viewmodel.UiViewModelOwner
import kotlinx.coroutines.flow.StateFlow

class AppSession internal constructor(
    private val appViewModel: AppViewModel,
    val viewModelOwner: UiViewModelOwner,
    private val lifetime: AppLifetime,
) : AutoCloseable {
    override fun close() = lifetime.close()

    fun dispatch(action: AppAction) = appViewModel.dispatch(action)
    val uiState: StateFlow<AppUiState> get() = appViewModel.state
    fun navigateBack() = appViewModel.navigateBack()
    fun setComposeUiEnabled(enabled: Boolean) = appViewModel.setComposeEnabled(enabled)

}
class AppHost(
    val viewport: () -> Viewport,
    val scheduler: FrameScheduler,
    val presenter: GameFramePresenter,
    val onQuit: () -> Unit = {},
)
fun installApp(host: AppHost, options: AppOptions = AppOptions()): AppSession {
    val lifetime = AppLifetime()
    return try {
        val owner = lifetime.own(UiViewModelOwner())
        AppRuntime(owner, host, options, lifetime).install()
    } catch (error: Throwable) {
        try {
            lifetime.close()
        } catch (closeError: Throwable) {
            if (closeError !== error) error.addSuppressed(closeError)
        }
        throw error
    }
}

