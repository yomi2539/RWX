package io.github.rwx.app

import io.github.rwx.ui.viewmodel.*
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.session.GameSession
import io.github.rwx.ui.settings.GameSettingsRepository
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.viewmodel.SettingsViewModel
import io.github.rwx.ui.model.SettingsModel
import io.github.rwx.ui.model.SettingsPage

internal class SessionCommands(
    private val gameSession: GameSession,
    private val enginePreparation: EnginePreparation,
    private val gameStartMonitor: GameStartMonitor,
    private val settingsViewModel: SettingsViewModel,
    private val settingsRepository: GameSettingsRepository,
    private val settingsModel: SettingsModel,
    private val modsViewModel: ModsViewModel,
    private val navigator: () -> AppNavigator,
    private val refreshMainMenu: () -> Unit,
    private val onQuit: () -> Unit,
) {
    fun exitRwGameToMainMenu() {
        enginePreparation.clear()
        gameStartMonitor.clear()
        navigator().resetTo(AppScreen.MainMenu)
        refreshMainMenu()
    }

    fun returnRwGameToBattleRoom() {
        enginePreparation.clear()
        gameStartMonitor.clear()
        if (!navigator().popTo(AppScreen.BattleRoom)) navigator().resetTo(AppScreen.BattleRoom)
    }

    fun openInGameSettings() {
        settingsViewModel.showPage(SettingsPage.Display)
        navigator().push(AppScreen.Settings)
    }

    fun requestInGameSurrender() {
        gameSession.requestSurrender()
        if (!navigator().popTo(AppScreen.InGame)) navigator().resetTo(AppScreen.InGame)
    }

    fun openInGameModWindow() = navigator().push(AppScreen.ModWindow)

    fun closeInGameModWindow() {
        UiRegistry.deactivateWindow()
        if (!navigator().popTo(AppScreen.InGame)) navigator().resetTo(AppScreen.InGame)
    }

    fun discardRunningGame() {
        enginePreparation.clear()
        gameStartMonitor.clear()
        gameSession.discardRunningGame()
        refreshMainMenu()
    }

    fun quitApp() {
        enginePreparation.clear()
        gameStartMonitor.clear()
        gameSession.discardRunningGame()
        onQuit()
    }

    fun saveCurrentScreenStateBeforeMainMenu() {
        when (navigator().current) {
            AppScreen.Settings -> settingsRepository.saveFrom(settingsModel)
            AppScreen.Mods -> modsViewModel.applyChangesAndRefresh()
            else -> Unit
        }
    }
}
