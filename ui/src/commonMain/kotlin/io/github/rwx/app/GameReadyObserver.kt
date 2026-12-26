package io.github.rwx.app

import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.PageRoute

internal class GameReadyObserver(
    private val gameLauncher: GameLauncher,
    private val exitRwGameToMainMenu: () -> Unit,
    autoReturnMainMenuAfterGameReady: Boolean,
    autoStartSecondBattleRoom: Boolean,
    private val onFirstGameFrameReady: () -> Unit = {},
) {
    private var gameFrameReadyMarkerPrinted = false
    private var renderedGameFrameCount = 0
    private var pendingAutoReturnMainMenuAfterGameReady = autoReturnMainMenuAfterGameReady
    private var pendingAutoStartSecondBattleRoom = autoStartSecondBattleRoom

    fun drive(
        isRenderLoopFrame: Boolean,
        currentState: AppFlowState,
        isVisibleRwGameReady: Boolean,
    ) {
        if (isRenderLoopFrame && isVisibleRwGameReady) {
            renderedGameFrameCount += 1
            if (!gameFrameReadyMarkerPrinted && renderedGameFrameCount >= 2) {
                gameFrameReadyMarkerPrinted = true
                onFirstGameFrameReady()
                System.out.flush()
                if (pendingAutoReturnMainMenuAfterGameReady) {
                    pendingAutoReturnMainMenuAfterGameReady = false
                    exitRwGameToMainMenu()
                } else if (pendingAutoStartSecondBattleRoom) {
                    pendingAutoStartSecondBattleRoom = false
                    gameFrameReadyMarkerPrinted = false
                    renderedGameFrameCount = 0
                    gameLauncher.enterRwGame(startNew = true)
                }
            }
        } else if (currentState !is AppFlowState.Playing) {
            renderedGameFrameCount = 0
        }
    }
}
