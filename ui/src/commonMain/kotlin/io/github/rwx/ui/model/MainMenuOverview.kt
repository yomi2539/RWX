package io.github.rwx.ui.model

import io.github.rwx.session.RunningGameSnapshot

data class MainMenuOverview(
    val revision: Long = 0,
    val game: RunningGameSnapshot? = null,
    val recentReplays: List<ReplayEntry> = emptyList(),
)
