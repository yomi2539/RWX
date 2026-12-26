package io.github.rwx.steam

import java.net.Socket

interface SteamLobbyConnection {
    val canInviteFriends: Boolean
    fun requestLobbyConnection(lobbyId: Long, onConnected: (Result<Socket>) -> Unit)
    fun cancelLobbyConnection()
}
