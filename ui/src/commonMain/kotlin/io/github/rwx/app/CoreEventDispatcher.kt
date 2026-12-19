package io.github.rwx.app

import io.github.rwx.ui.AppScreen
import io.github.rwx.session.SessionEvent
import io.github.rwx.session.SessionEventQueue

internal class CoreEventDispatcher(
    private val currentScreen: () -> AppScreen,
    private val multiplayerLobbyController: MultiplayerLobbyController,
    private val battleRoomController: BattleRoomController,
    private val battleRoomLaunchController: BattleRoomLaunchController,
    private val resourceBrowserController: ResourceBrowserController,
    private val inGameDialogController: InGameDialogController,
    private val openInGameSettings: () -> Unit,
    private val requestInGameSurrender: () -> Unit,
    private val exitRwGameToMainMenu: () -> Unit,
    private val returnRwGameToBattleRoom: () -> Unit,
    private val openInGameModWindow: () -> Unit,
    private val closeInGameModWindow: () -> Unit,
    private val refreshMenuBackground: () -> Unit,
    private val onBattleRoomClosed: (reason: String?, message: String?) -> Unit,
) {
    fun drain() {
        SessionEventQueue.drain { event ->
            when (event) {
                SessionEvent.OriginalRoomListRefresh -> multiplayerLobbyController.handleOriginalRoomListRefresh()
                SessionEvent.P2PRoomListRefresh -> multiplayerLobbyController.handleP2PRoomListRefresh()
                SessionEvent.BattleRoomRefresh -> battleRoomController.updateFromNetwork()
                SessionEvent.BattleRoomGameStarted -> battleRoomLaunchController.handleBattleRoomGameStarted()
                SessionEvent.ResourceBrowserSearchCompleted -> resourceBrowserController.handleSearchCompleted()
                SessionEvent.ResourceBrowserDownloadProgress -> resourceBrowserController.handleDownloadProgress()
                SessionEvent.ResourceBrowserDownloadCompleted -> resourceBrowserController.handleDownloadCompleted()
                SessionEvent.MenuBackgroundReady -> {
                    if (supportsBackgroundBattle(currentScreen())) refreshMenuBackground()
                }
                SessionEvent.InGameSaveRequested -> inGameDialogController.showSaveGameDialog()
                SessionEvent.InGameExportMapRequested -> inGameDialogController.showExportMapDialog()
                SessionEvent.InGameSettingsRequested -> openInGameSettings()
                SessionEvent.InGameSurrenderRequested -> requestInGameSurrender()
                SessionEvent.InGameExitRequested ->
                    inGameDialogController.showExitGameDialog(exitRwGameToMainMenu)

                SessionEvent.InGameReturnToBattleRoomRequested -> {
                    returnRwGameToBattleRoom()
                    battleRoomController.returnToRoom()
                }

                is SessionEvent.InGameChatRequested -> inGameDialogController.showInGameChatDialog(event.teamOnly)
                SessionEvent.InGamePlayerListRequested -> inGameDialogController.showInGamePlayerListDialog()
                SessionEvent.InGameModWindowRequested -> openInGameModWindow()
                SessionEvent.InGameModWindowBackRequested -> closeInGameModWindow()
                is SessionEvent.MessageDialogRequested -> inGameDialogController.showLegacyMessageDialog(event)
                is SessionEvent.PasswordDialogRequested -> inGameDialogController.showLegacyPasswordDialog(event)
                is SessionEvent.FormDialogRequested -> inGameDialogController.showLegacyFormDialog(event)
                is SessionEvent.BattleRoomChatMessage ->
                    battleRoomController.appendChat(event.text, event.teamColorIndex)

                is SessionEvent.BattleRoomClosed -> onBattleRoomClosed(event.reason, event.message)
            }
        }
    }
}
