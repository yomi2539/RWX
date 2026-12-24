package io.github.rwx.ui.model

import io.github.rwx.ui.AppScreen

data class ReplayEntry(
    val id: Int,
    val fileName: String,
    val displayName: String,
    val replayName: String,
    val modifiedAt: String,
    val sizeLabel: String,
)

object ReplayBrowser {
    fun visibleReplays(replays: List<ReplayEntry>, query: String): List<ReplayEntry> {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isBlank()) return replays
        return replays.filter {
            it.displayName.contains(trimmedQuery, ignoreCase = true) ||
                    it.fileName.contains(trimmedQuery, ignoreCase = true)
        }
    }
}





fun interface ReplaySelectActionHandler {
    fun onAction(action: ReplaySelectAction)
}

sealed interface ReplaySelectAction {
    data class SelectReplay(val replay: ReplayEntry) : ReplaySelectAction
    data object Back : ReplaySelectAction
}

sealed interface ReplaySelectOutcome {
    data class Navigate(val screen: AppScreen) : ReplaySelectOutcome
    data class WatchReplay(val replay: ReplayEntry) : ReplaySelectOutcome
}

object ReplaySelectNavigation {
    fun outcomeFor(action: ReplaySelectAction): ReplaySelectOutcome = when (action) {
        is ReplaySelectAction.SelectReplay -> ReplaySelectOutcome.WatchReplay(action.replay)
        ReplaySelectAction.Back -> ReplaySelectOutcome.Navigate(AppScreen.MainMenu)
    }
}
