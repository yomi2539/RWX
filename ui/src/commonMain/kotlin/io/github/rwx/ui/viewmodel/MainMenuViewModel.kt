package io.github.rwx.ui.viewmodel

import io.github.rwx.session.GameSession
import io.github.rwx.session.RunningGameSnapshot
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.model.*

class MainMenuViewModel(
    private val onAction: (MainMenuAction) -> Unit = {},
) : StateViewModel<MainMenuUiState>(MainMenuUiState()) {
    private var gameSnapshot: () -> RunningGameSnapshot? = { null }
    private var loadReplays: () -> List<ReplayEntry> = { emptyList() }
    private var requestReplays: () -> Unit = {}
    private var active = false
    private var nextGameReadMillis = 0L
    private var overview = MainMenuOverview()

    fun configure(gameSession: GameSession, loadReplays: () -> List<ReplayEntry>, requestReplays: () -> Unit) {
        gameSnapshot = gameSession::currentGameSnapshot
        this.loadReplays = loadReplays
        this.requestReplays = requestReplays
    }

    fun updateItems(canResume: Boolean = false) {
        publish(state.value.copy(items = MainMenuItems.items(canResume)))
    }

    fun refresh(screen: PageRoute?, canResume: Boolean, nowMillis: Long) {
        publish(MainMenuUiState(MainMenuItems.items(canResume), refreshOverview(screen, canResume, nowMillis)))
    }

    fun resolveReplay(revision: Long, replayName: String): ReplayEntry? =
        if (!cleared && active && overview.revision == revision) overview.recentReplays.singleOrNull { it.replayName == replayName && replayName.isNotBlank() } else null

    fun dispatch(action: MainMenuAction) {
        if (!cleared && state.value.items.any { it.action == action }) onAction(action)
    }

    private fun refreshOverview(screen: PageRoute?, canResume: Boolean, nowMillis: Long): MainMenuOverview? {
        if (screen != PageRoute.MainMenu) {
            active = false; return null
        }
        if (!active) {
            active = true
            requestReplays()
            overview =
                MainMenuOverview(overview.revision + 1, if (canResume) gameSnapshot() else null, loadReplays().take(3))
            nextGameReadMillis = nowMillis + 1000
        } else {
            val replays = loadReplays().take(3)
            if (replays != overview.recentReplays) overview =
                overview.copy(revision = overview.revision + 1, recentReplays = replays)
            if (!canResume && overview.game != null) overview = overview.copy(game = null)
            else if (canResume && overview.game == null && nowMillis >= nextGameReadMillis) {
                overview = overview.copy(game = gameSnapshot())
                nextGameReadMillis = nowMillis + 1000
            }
        }
        return overview
    }

}
