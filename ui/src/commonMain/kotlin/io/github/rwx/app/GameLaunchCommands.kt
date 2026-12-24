package io.github.rwx.app

import io.github.rwx.ui.viewmodel.*
import io.github.rwx.geometry.Viewport
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.session.BattleRoomLaunchConfig
import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.viewmodel.DialogViewModel
import io.github.rwx.ui.model.Dialog
import io.github.rwx.ui.model.DialogButton
import io.github.rwx.ui.model.ReplayEntry

internal class GameLaunchCommands(
    private val gameSession: GameSession,
    private val battleRoomViewModel: BattleRoomViewModel,
    private val enginePreparation: EnginePreparation,
    private val gameStartMonitor: GameStartMonitor,
    private val dialogViewModel: DialogViewModel,
    private val viewport: () -> Viewport,
    private val currentScreen: () -> AppScreen,
    private val navigator: () -> AppNavigator,
) {
    fun enterRwGame(startNew: Boolean = false, launchConfig: BattleRoomLaunchConfig? = null) {
        val mapPath = launchConfig?.room?.mapPath ?: battleRoomViewModel.selectedOrDefaultMap()?.mapAssetPath
        enginePreparation.clear()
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
            gameStartMonitor.set(mapPath, mapStartFailureReturnScreen(currentScreen()))
            if (launchConfig != null) {
                check(gameSession.prepareLocalBattleRoom(launchConfig)) {
                    "Game session rejected local battle room launch"
                }
            } else {
                gameSession.requestMap(mapPath)
            }
            logger.info { "Queued game launch: $mapPath (startNew=$startNew)" }
        }
        navigator().push(AppScreen.InGame)
    }

    fun resumeRwGame() {
        enginePreparation.clear()
        gameStartMonitor.clear()
        if (gameSession.canResume()) {
            navigator().push(AppScreen.InGame)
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
        enginePreparation.clear()
        if (!startNew && gameSession.canResume()) {
            showStartNewGameDialog {
                enterReplay(replay, startNew = true)
            }
            return
        }
        gameSession.discardRunningGame()
        gameStartMonitor.set(replay.replayName, mapStartFailureReturnScreen(currentScreen()))
        gameSession.prepareReplayAsync(replay.replayName, viewport())
        logger.info { "Entering replay while it prepares: ${replay.replayName}" }
        navigator().push(AppScreen.InGame)
    }

    fun enterSavedGame(saveName: String, startNew: Boolean = false) {
        val requestedSaveName = saveName.takeIf { it.isNotBlank() } ?: return
        enginePreparation.clear()
        if (!startNew && gameSession.canResume()) {
            showStartNewGameDialog {
                enterSavedGame(requestedSaveName, startNew = true)
            }
            return
        }
        gameSession.discardRunningGame()
        gameStartMonitor.set(requestedSaveName, mapStartFailureReturnScreen(currentScreen()))
        gameSession.prepareSavedGameAsync(requestedSaveName, viewport())
        logger.info { "Entering saved game while it prepares: $requestedSaveName" }
        navigator().push(AppScreen.InGame)
    }

}
