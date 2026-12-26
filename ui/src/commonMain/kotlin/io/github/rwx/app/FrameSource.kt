package io.github.rwx.app

import io.github.rwx.ui.AppFlowState

internal enum class FrameSource {
    Game, BackgroundBattle, WorldSnapshot, Loading, Empty;

    companion object {
        fun from(state: AppFlowState, presentation: ScreenPresentation, isJoinPending: Boolean): FrameSource = when {
            isJoinPending -> Empty
            state is AppFlowState.Loading -> Loading
            else -> when (presentation.gameSurface) {
                GameSurface.InGame -> Game
                GameSurface.MenuBackground, GameSurface.PreparingMenuBackground -> BackgroundBattle
                GameSurface.WorldSnapshot -> WorldSnapshot
                GameSurface.Hidden -> Empty
            }
        }
    }
}
