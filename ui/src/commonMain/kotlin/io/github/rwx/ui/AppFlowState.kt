package io.github.rwx.ui

sealed interface LaunchTarget {
    data class Page(val route: PageRoute) : LaunchTarget {
        init { require(route != PageRoute.Loading) }
    }
    data object Game : LaunchTarget
}

enum class StartupPhase {
    EngineDeferred, EngineRequested, EngineAwaiting,
    BackgroundDeferred, BackgroundRequested, BackgroundAwaiting, BackgroundReadyFrame,
}

sealed interface GamePhase {
    data object Awaiting : GamePhase
    data class Starting(val mapPath: String, val failureReturn: PageRoute) : GamePhase
    data object Running : GamePhase
}

/** The state owns the page stack, game lifetime and return path from game-owned UI. */
sealed interface AppFlowState {
    val navigation: NavigationSnapshot

    data class Loading(
        override val navigation: NavigationSnapshot,
        val target: LaunchTarget,
        val phase: StartupPhase,
    ) : AppFlowState {
        init { require(navigation.entries.size == 1 && navigation.current.screen == PageRoute.Loading) }
    }

    data class Pages(
        override val navigation: NavigationSnapshot,
        val returnToGame: Playing? = null,
    ) : AppFlowState {
        init { require(navigation.entries.none { it.screen == PageRoute.Loading }) }
    }

    data class Playing(
        override val navigation: NavigationSnapshot,
        val phase: GamePhase = GamePhase.Awaiting,
    ) : AppFlowState {
        init { require(navigation.entries.none { it.screen == PageRoute.Loading }) }
    }

    data class ModWindow(val playing: Playing) : AppFlowState {
        override val navigation: NavigationSnapshot get() = playing.navigation
    }

    val page: PageRoute?
        get() = when (this) {
            is Loading, is Pages -> navigation.current.screen
            is Playing, is ModWindow -> null
        }

    val game: Playing?
        get() = when (this) {
            is Playing -> this
            is ModWindow -> playing
            is Pages -> returnToGame
            is Loading -> null
        }

    val supportsBackgroundBattle: Boolean
        get() = this is Pages && returnToGame == null && page != PageRoute.BattleRoom
}
