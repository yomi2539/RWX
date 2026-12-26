package io.github.rwx.app

import io.github.rwx.ui.InGameOverlayState

internal enum class BackgroundBattleState { Inactive, Preparing, Active }
internal enum class GameSurface { Hidden, InGame, MenuBackground, PreparingMenuBackground, WorldSnapshot }
internal enum class UiOverlay { None, Surface, Hud, InGameOverlay, ModWindow }

/** Visibility and pause are projections of this presentation, never independently mutable flags. */
internal sealed interface ScreenPresentation {
    val gameSurface: GameSurface
    val uiOverlay: UiOverlay
    val menuBackgroundVisible: Boolean
        get() = gameSurface == GameSurface.MenuBackground || gameSurface == GameSurface.WorldSnapshot
    val pausedBackground: Boolean get() = this is ModWindow || (this is Game && overlay?.pausesGame == true)

    data object Hidden : ScreenPresentation {
        override val gameSurface = GameSurface.Hidden
        override val uiOverlay = UiOverlay.None
    }
    data class Game(val overlay: InGameOverlayState?, val hasHud: Boolean) : ScreenPresentation {
        override val gameSurface = GameSurface.InGame
        override val uiOverlay get() = when {
            overlay?.visible == true -> UiOverlay.InGameOverlay
            overlay == null && hasHud -> UiOverlay.Hud
            else -> UiOverlay.None
        }
    }
    data object ModWindow : ScreenPresentation {
        override val gameSurface = GameSurface.Hidden
        override val uiOverlay = UiOverlay.ModWindow
    }
    data object WorldSnapshot : ScreenPresentation {
        override val gameSurface = GameSurface.WorldSnapshot
        override val uiOverlay = UiOverlay.Surface
    }
    data class Background(val state: BackgroundBattleState) : ScreenPresentation {
        override val gameSurface get() = when (state) {
            BackgroundBattleState.Active -> GameSurface.MenuBackground
            BackgroundBattleState.Preparing -> GameSurface.PreparingMenuBackground
            BackgroundBattleState.Inactive -> GameSurface.Hidden
        }
        override val uiOverlay get() = if (gameSurface == GameSurface.Hidden) UiOverlay.None else UiOverlay.Surface
    }
}

