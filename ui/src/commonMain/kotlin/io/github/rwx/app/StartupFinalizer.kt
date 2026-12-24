package io.github.rwx.app

import io.github.rwx.ui.viewmodel.*
import io.github.rwx.logger
import io.github.rwx.ui.AppScreen

internal class StartupFinalizer(
    private val currentScreen: () -> AppScreen,
    private val multiplayerViewModel: MultiplayerViewModel,
    private val resourceBrowserViewModel: ResourceBrowserViewModel,
) {
    fun finish() {
        logPreparedComponents()
        refreshInitialScreenData()
    }

    private fun logPreparedComponents() {
        logger.info { "Starting application" }
        logger.info { "Prepared game presenter and UI ViewModels" }
    }

    private fun refreshInitialScreenData() {
        when (currentScreen()) {
            AppScreen.Multiplayer -> multiplayerViewModel.requestRefresh()
            AppScreen.ResourceBrowser -> resourceBrowserViewModel.requestSearch(append = false)
            else -> Unit
        }
    }
}
