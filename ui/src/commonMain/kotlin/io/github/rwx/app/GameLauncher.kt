package io.github.rwx.app

import io.github.rwx.geometry.Viewport
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.session.BattleRoomLaunchConfig
import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.model.Dialog
import io.github.rwx.ui.model.DialogButton
import io.github.rwx.ui.model.ReplayEntry
import io.github.rwx.ui.viewmodel.BattleRoomViewModel
import io.github.rwx.ui.viewmodel.DialogViewModel

internal class GameLauncher(
    private val gameSession: GameSession,
    private val battleRoomViewModel: BattleRoomViewModel,
    private val gameStartMonitor: GameStartMonitor,
    private val dialogViewModel: DialogViewModel,
    private val viewport: () -> Viewport,
    private val navigator: AppNavigator,
) {
    fun enterRwGame(startNew: Boolean = false, launchConfig: BattleRoomLaunchConfig? = null) {
        val mapPath = launchConfig?.room?.mapPath ?: battleRoomViewModel.selectedOrDefaultMap()?.mapAssetPath
        if (mapPath == null) {
            gameStartMonitor.clear()
            return
        }
        if (startNew && (launchConfig == null || gameSession.canResume())) {
            gameSession.discardRunningGame()
        }
        if (!startNew && gameSession.isMapLoaded(mapPath)) {
            gameStartMonitor.clear()
        } else {
            val returnPage = navigator.current ?: PageRoute.MainMenu
            if (launchConfig != null) {
                check(gameSession.prepareLocalBattleRoom(launchConfig)) {
                    "Game session rejected local battle room launch"
                }
            } else {
                gameSession.requestMap(mapPath)
            }
            gameStartMonitor.set(mapPath, returnPage)
            logger.info { "Queued game launch: $mapPath (startNew=$startNew)" }
        }
        navigator.enterGame()
    }

    fun resumeRwGame() {
        gameStartMonitor.clear()
        if (gameSession.canResume()) {
            navigator.enterGame()
        } else {
            enterRwGame(startNew = true)
        }
    }

    fun showStartNewGameDialog(startNewAction: () -> Unit = { enterRwGame(startNew = true) }) {
        dialogViewModel.show(
            Dialog(
                title = I18n.gamestart.title(),
                message = I18n.gamestart.message(),
                buttons = listOf(
                    DialogButton(I18n.gamestart.startNew()) { startNewAction() },
                    DialogButton(I18n.mainmenu.`continue`()) { resumeRwGame() },
                    DialogButton(I18n.common.cancel()),
                ),
            ),
        )
    }

    fun showDiscardGameDialog(discardAction: () -> Unit) {
        dialogViewModel.show(
            Dialog(
                title = I18n.mainmenu.overview.discardGame(),
                message = I18n.mainmenu.overview.discardGameConfirm(),
                buttons = listOf(
                    DialogButton(I18n.mainmenu.overview.discardGame()) { discardAction() },
                    DialogButton(I18n.common.cancel()),
                ),
            ),
        )
    }

    fun enterReplay(replay: ReplayEntry, startNew: Boolean = false) {
        enterPreparedGame(replay.replayName, startNew, gameSession::prepareReplayAsync)
    }

    fun enterSavedGame(saveName: String, startNew: Boolean = false) {
        val requestedSaveName = saveName.takeIf { it.isNotBlank() } ?: return
        enterPreparedGame(requestedSaveName, startNew, gameSession::prepareSavedGameAsync)
    }

    private fun enterPreparedGame(
        resourceName: String,
        startNew: Boolean,
        prepare: (String, Viewport) -> Unit,
    ) {
        if (!startNew && gameSession.canResume()) {
            showStartNewGameDialog { enterPreparedGame(resourceName, startNew = true, prepare = prepare) }
            return
        }
        gameSession.discardRunningGame()
        val returnPage = navigator.current ?: PageRoute.MainMenu
        prepare(resourceName, viewport())
        gameStartMonitor.set(resourceName, returnPage)
        logger.info { "Queued game load: $resourceName" }
        navigator.enterGame()
    }
}
