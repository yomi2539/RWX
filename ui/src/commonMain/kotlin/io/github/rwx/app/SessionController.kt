package io.github.rwx.app

import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.SettingsPage
import io.github.rwx.ui.settings.GameSettingsRepository
import io.github.rwx.ui.viewmodel.ModsViewModel
import io.github.rwx.ui.viewmodel.SettingsViewModel

internal class SessionController(
    private val gameSession: GameSession,
    private val gameStartMonitor: GameStartMonitor,
    private val settingsViewModel: SettingsViewModel,
    private val settingsRepository: GameSettingsRepository,
    private val modsViewModel: ModsViewModel,
    private val navigator: AppNavigator,
    private val refreshMainMenu: () -> Unit,
    private val onQuit: () -> Unit,
) {
    fun exitRwGameToMainMenu() {
        gameStartMonitor.clear()
        navigator.resetTo(PageRoute.MainMenu)
        refreshMainMenu()
    }

    fun returnRwGameToBattleRoom() {
        gameStartMonitor.clear()
        if (!navigator.popTo(PageRoute.BattleRoom)) navigator.resetTo(PageRoute.BattleRoom)
    }

    fun openInGameSettings() {
        settingsViewModel.showPage(SettingsPage.Display)
        navigator.push(PageRoute.Settings)
    }

    fun requestInGameSurrender() {
        gameSession.requestSurrender()
        navigator.enterGame()
    }

    fun openInGameModWindow() = navigator.openModWindow()

    fun closeInGameModWindow() {
        UiRegistry.deactivateWindow()
        navigator.closeModWindow()
    }

    fun discardRunningGame() {
        gameStartMonitor.clear()
        gameSession.discardRunningGame()
        refreshMainMenu()
    }

    fun quitApp() {
        gameStartMonitor.clear()
        gameSession.discardRunningGame()
        onQuit()
    }

    fun saveCurrentScreenStateBeforeMainMenu() {
        when (navigator.current) {
            PageRoute.Settings -> settingsRepository.saveFrom()
            PageRoute.Mods -> modsViewModel.applyChangesAndRefresh()
            else -> Unit
        }
    }
}
