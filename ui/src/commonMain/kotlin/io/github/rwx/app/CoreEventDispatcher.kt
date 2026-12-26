package io.github.rwx.app

import io.github.rwx.session.SessionEvent
import io.github.rwx.session.SessionEventQueue
import io.github.rwx.ui.AppNavigator

internal class CoreEventDispatcher(
    private val models: AppModels,
    private val navigator: AppNavigator,
    private val game: AppGame,
    private val multiplayer: AppMultiplayer,
) {
    fun drain() {
        SessionEventQueue.drain { event ->
            when (event) {
                is SessionEvent.SteamLobbyJoinRequested -> multiplayer.connection.joinSteamLobby(event.lobbyId)
                is SessionEvent.SteamLobbyInvite -> multiplayer.connection.showSteamInvite(
                    event.lobbyId,
                    event.friendName
                )

                SessionEvent.OriginalRoomListRefresh -> models.multiplayer.handleOriginalRoomListRefresh()
                SessionEvent.P2PRoomListRefresh -> models.multiplayer.handleP2PRoomListRefresh()
                SessionEvent.BattleRoomRefresh -> models.battleRoom.updateFromNetwork()
                SessionEvent.BattleRoomGameStarted -> multiplayer.launcher.handleBattleRoomGameStarted()
                SessionEvent.ResourceBrowserSearchCompleted -> models.resourceBrowser.handleSearchCompleted()
                SessionEvent.ResourceBrowserDownloadProgress -> models.resourceBrowser.handleDownloadProgress()
                SessionEvent.ResourceBrowserDownloadCompleted -> models.resourceBrowser.handleDownloadCompleted()
                SessionEvent.MenuBackgroundReady -> {
                    if (navigator.snapshot.supportsBackgroundBattle) game.surface.apply(navigator.snapshot)
                }

                SessionEvent.InGameSaveRequested -> game.dialogs.showSaveGameDialog()
                SessionEvent.InGameExportMapRequested -> game.dialogs.showExportMapDialog()
                SessionEvent.InGameSettingsRequested -> game.session.openInGameSettings()
                SessionEvent.InGameSurrenderRequested -> game.session.requestInGameSurrender()
                SessionEvent.InGameExitRequested ->
                    game.dialogs.showExitGameDialog(game.session::exitRwGameToMainMenu)

                SessionEvent.InGameReturnToBattleRoomRequested -> {
                    game.session.returnRwGameToBattleRoom()
                    models.battleRoom.returnToRoom()
                }

                is SessionEvent.InGameChatRequested -> game.dialogs.showInGameChatDialog(event.teamOnly)
                SessionEvent.InGamePlayerListRequested -> game.dialogs.showInGamePlayerListDialog()
                SessionEvent.InGameModWindowRequested -> game.session.openInGameModWindow()
                SessionEvent.InGameModWindowBackRequested -> game.session.closeInGameModWindow()
                is SessionEvent.MessageDialogRequested -> game.dialogs.showLegacyMessageDialog(event)
                is SessionEvent.PasswordDialogRequested -> game.dialogs.showLegacyPasswordDialog(event)
                is SessionEvent.FormDialogRequested -> game.dialogs.showLegacyFormDialog(event)
                is SessionEvent.BattleRoomChatMessage ->
                    models.battleRoom.appendChat(event.text, event.teamColorIndex)

                is SessionEvent.BattleRoomClosed -> multiplayer.onRoomClosed(event.reason, event.message)
            }
        }
    }
}
