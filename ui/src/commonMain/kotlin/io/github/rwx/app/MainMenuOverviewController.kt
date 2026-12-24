package io.github.rwx.app

import io.github.rwx.session.RunningGameSnapshot
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.model.*

/** File scans and native pixel reads happen on menu entry, outside the composition. */
internal class MainMenuOverviewController(
    private val gameSnapshot: () -> RunningGameSnapshot?,
    private val loadReplays: () -> List<ReplayEntry>,
) {
    private var active = false
    private var nextGameReadMillis = 0L
    private var overview = MainMenuOverview()

    fun refresh(screen: AppScreen, canResume: Boolean, nowMillis: Long): MainMenuOverview? {
        if (screen != AppScreen.MainMenu) {
            active = false
            return null
        }
        if (!active) {
            active = true
            overview = MainMenuOverview(
                revision = overview.revision + 1,
                game = if (canResume) gameSnapshot() else null,
                recentReplays = runCatching(loadReplays).getOrDefault(emptyList()).take(3),
            )
            nextGameReadMillis = nowMillis + 1000
        } else if (!canResume && overview.game != null) {
            overview = overview.copy(game = null)
        } else if (canResume && overview.game == null && nowMillis >= nextGameReadMillis) {
            overview = overview.copy(game = gameSnapshot())
            nextGameReadMillis = nowMillis + 1000
        }
        return overview
    }

    fun resolveReplay(revision: Long, replayName: String): ReplayEntry? =
        if (!active || overview.revision != revision) null else
            overview.recentReplays.singleOrNull { it.replayName == replayName && replayName.isNotBlank() }
}
