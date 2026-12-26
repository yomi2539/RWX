package io.github.rwx.ui

import io.github.rwx.ui.model.LevelSelectMode
import io.github.rwx.ui.model.MainMenuAction


sealed interface MainMenuOutcome {
    /** Switch to [screen]. */
    data class Navigate(val screen: PageRoute) : MainMenuOutcome

    /** Open the shared map browser; [mode] is null when the host should keep its current mode. */
    data class NavigateToLevelSelect(val mode: LevelSelectMode? = null) : MainMenuOutcome

    data object ResumeGame : MainMenuOutcome

    /** Quit the application. */
    data object QuitApp : MainMenuOutcome

    /** Show the application information dialog. */
    data object ShowAboutDialog : MainMenuOutcome

}

object MainMenuNavigation {
    fun outcomeFor(action: MainMenuAction): MainMenuOutcome = when (action) {
        MainMenuAction.Continue -> MainMenuOutcome.ResumeGame
        MainMenuAction.SinglePlayer -> MainMenuOutcome.NavigateToLevelSelect()
        MainMenuAction.WatchReplay -> MainMenuOutcome.Navigate(PageRoute.ReplaySelect)
        MainMenuAction.Sandbox -> MainMenuOutcome.Navigate(PageRoute.BattleRoom)
        MainMenuAction.Multiplayer,
        MainMenuAction.P2PMultiplayer -> MainMenuOutcome.Navigate(PageRoute.Multiplayer)

        MainMenuAction.Settings -> MainMenuOutcome.Navigate(PageRoute.Settings)
        MainMenuAction.Mods -> MainMenuOutcome.Navigate(PageRoute.Mods)
        MainMenuAction.ResourceBrowser -> MainMenuOutcome.Navigate(PageRoute.ResourceBrowser)
        MainMenuAction.About -> MainMenuOutcome.ShowAboutDialog
        MainMenuAction.Exit -> MainMenuOutcome.QuitApp
    }
}
