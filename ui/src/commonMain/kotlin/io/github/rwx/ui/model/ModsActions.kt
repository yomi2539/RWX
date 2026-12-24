package io.github.rwx.ui.model

import io.github.rwx.ui.AppScreen


sealed interface ModsAction {
    /** Discard navigation and return to the main menu. */
    data object Back : ModsAction

    /** Re-scan the mod source from disk. */
    data object Reload : ModsAction

    /** Open a file chooser to import a mod archive. */
    data object ImportFile : ModsAction

    /** Disable every mod. */
    data object DisableAll : ModsAction

    /** Persist enable/disable changes and leave the screen. */
    data object Apply : ModsAction

    /** Flip the enabled state of one mod. */
    data class ToggleEnable(val modId: String) : ModsAction

    /** Remove one mod from disk. */
    data class Delete(val modId: String) : ModsAction

    data class ShowDescription(val modId: String) : ModsAction
    data class ShowError(val modId: String) : ModsAction
    data class OpenSettings(val modId: String) : ModsAction

    data class ConsumeNotice(val noticeRevision: Long) : ModsAction
}

sealed interface ModsOutcome {
    data class Navigate(val screen: AppScreen) : ModsOutcome
    data object ReloadRequested : ModsOutcome
    data object ImportRequested : ModsOutcome
    data object DisableAllRequested : ModsOutcome
    data object ApplyRequested : ModsOutcome
    data class ToggleEnable(val modId: String) : ModsOutcome
    data class Delete(val modId: String) : ModsOutcome
    data class ShowDescription(val modId: String) : ModsOutcome
    data class ShowError(val modId: String) : ModsOutcome
    data class OpenSettings(val modId: String) : ModsOutcome
    data class ConsumeNotice(val noticeRevision: Long) : ModsOutcome
}


object ModsNavigation {
    fun outcomeFor(action: ModsAction): ModsOutcome = when (action) {
        ModsAction.Back -> ModsOutcome.Navigate(AppScreen.MainMenu)
        ModsAction.Reload -> ModsOutcome.ReloadRequested
        ModsAction.ImportFile -> ModsOutcome.ImportRequested
        ModsAction.DisableAll -> ModsOutcome.DisableAllRequested
        ModsAction.Apply -> ModsOutcome.ApplyRequested
        is ModsAction.ToggleEnable -> ModsOutcome.ToggleEnable(action.modId)
        is ModsAction.Delete -> ModsOutcome.Delete(action.modId)
        is ModsAction.ShowDescription -> ModsOutcome.ShowDescription(action.modId)
        is ModsAction.ShowError -> ModsOutcome.ShowError(action.modId)
        is ModsAction.OpenSettings -> ModsOutcome.OpenSettings(action.modId)
        is ModsAction.ConsumeNotice -> ModsOutcome.ConsumeNotice(action.noticeRevision)
    }
}
