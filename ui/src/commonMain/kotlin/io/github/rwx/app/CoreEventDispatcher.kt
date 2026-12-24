package io.github.rwx.app

import io.github.rwx.ui.viewmodel.*
import io.github.rwx.ui.AppScreen
import io.github.rwx.session.SessionEvent
import io.github.rwx.session.SessionEventQueue

internal class CoreEventDispatcher(
    private val currentScreen: () -> AppScreen,
    private val multiplayerViewModel: MultiplayerViewModel,
    private val battleRoomViewModel: BattleRoomViewModel,
    private val battleRoomLaunchCommands: BattleRoomLaunchCommands,
    private val resourceBrowserViewModel: ResourceBrowserViewModel,
    private val gameDialogCommands: GameDialogCommands,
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
                SessionEvent.OriginalRoomListRefresh -> multiplayerViewModel.handleOriginalRoomListRefresh()
                SessionEvent.P2PRoomListRefresh -> multiplayerViewModel.handleP2PRoomListRefresh()
                SessionEvent.BattleRoomRefresh -> battleRoomViewModel.updateFromNetwork()
                SessionEvent.BattleRoomGameStarted -> battleRoomLaunchCommands.handleBattleRoomGameStarted()
                SessionEvent.ResourceBrowserSearchCompleted -> resourceBrowserViewModel.handleSearchCompleted()
                SessionEvent.ResourceBrowserDownloadProgress -> resourceBrowserViewModel.handleDownloadProgress()
                SessionEvent.ResourceBrowserDownloadCompleted -> resourceBrowserViewModel.handleDownloadCompleted()
                SessionEvent.MenuBackgroundReady -> {
                    if (supportsBackgroundBattle(currentScreen())) refreshMenuBackground()
                }
                SessionEvent.InGameSaveRequested -> gameDialogCommands.showSaveGameDialog()
                SessionEvent.InGameExportMapRequested -> gameDialogCommands.showExportMapDialog()
                SessionEvent.InGameSettingsRequested -> openInGameSettings()
                SessionEvent.InGameSurrenderRequested -> requestInGameSurrender()
                SessionEvent.InGameExitRequested ->
                    gameDialogCommands.showExitGameDialog(exitRwGameToMainMenu)

                SessionEvent.InGameReturnToBattleRoomRequested -> {
                    returnRwGameToBattleRoom()
                    battleRoomViewModel.returnToRoom()
                }

                is SessionEvent.InGameChatRequested -> gameDialogCommands.showInGameChatDialog(event.teamOnly)
                SessionEvent.InGamePlayerListRequested -> gameDialogCommands.showInGamePlayerListDialog()
                SessionEvent.InGameModWindowRequested -> openInGameModWindow()
                SessionEvent.InGameModWindowBackRequested -> closeInGameModWindow()
                is SessionEvent.MessageDialogRequested -> gameDialogCommands.showLegacyMessageDialog(event)
                is SessionEvent.PasswordDialogRequested -> gameDialogCommands.showLegacyPasswordDialog(event)
                is SessionEvent.FormDialogRequested -> gameDialogCommands.showLegacyFormDialog(event)
                is SessionEvent.BattleRoomChatMessage ->
                    battleRoomViewModel.appendChat(event.text, event.teamColorIndex)

                is SessionEvent.BattleRoomClosed -> onBattleRoomClosed(event.reason, event.message)
            }
        }
    }
}
