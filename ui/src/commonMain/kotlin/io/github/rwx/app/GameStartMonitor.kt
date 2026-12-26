package io.github.rwx.app

import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.GamePhase
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.model.Dialog
import io.github.rwx.ui.model.DialogButton
import io.github.rwx.ui.viewmodel.DialogViewModel

internal class GameStartMonitor(
    private val gameSession: GameSession,
    private val dialogViewModel: DialogViewModel,
    private val refreshMainMenu: () -> Unit,
    private val navigator: AppNavigator,
) {
    private val pending: GamePhase.Starting? get() = navigator.snapshot.game?.phase as? GamePhase.Starting
    val isPending: Boolean get() = pending != null
    fun currentMapPath(): String? = pending?.mapPath

    fun set(mapPath: String, failureReturnScreen: PageRoute) = navigator.startGame(mapPath, failureReturnScreen)
    fun clear() = navigator.clearGameStart()

    fun drive() {
        val start = pending ?: return
        val error = gameSession.mapLoadError(start.mapPath)
        if (error != null) {
            logger.error(error) { "Unable to enter game for map: ${start.mapPath}" }
            if (start.failureReturn == PageRoute.MainMenu) refreshMainMenu()
            // Restore ownership before opening the failure dialog.
            navigator.failGameStart()
            dialogViewModel.show(
                Dialog(
                    title = I18n.mapload.title(),
                    message = I18n.mapload.message(),
                    buttons = listOf(DialogButton(I18n.common.ok())),
                )
            )
        } else if (gameSession.isMapLoaded(start.mapPath)) navigator.markGameReady()
    }
}
