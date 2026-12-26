package io.github.rwx.session

import com.corrodinggames.rts.gameFramework.network.NetworkEngine

enum class NetworkAuthority { Local, Host, Proxy, Client }
internal enum class NetworkSessionPhase { Room, Game }
internal enum class ServerConnectionPhase { Absent, Waiting, Connected }

/** Network ownership and lifetime are classified once at the legacy engine boundary. */
sealed interface NetworkSessionState {
    val authority: NetworkAuthority?

    data object Detached : NetworkSessionState {
        override val authority: NetworkAuthority? = null
    }
    data class OpeningRoom(override val authority: NetworkAuthority) : NetworkSessionState
    data class Room(override val authority: NetworkAuthority) : NetworkSessionState
    data class Playing(override val authority: NetworkAuthority) : NetworkSessionState
    data class Disconnected(override val authority: NetworkAuthority) : NetworkSessionState

    val canManageRoom: Boolean
        get() = (this is OpeningRoom || this is Room || this is Playing) && authority != NetworkAuthority.Client
    val canAdministerServer: Boolean
        get() = canManageRoom && authority != NetworkAuthority.Proxy
    val isMultiplayer: Boolean
        get() = (this is Room || this is Playing) && authority != NetworkAuthority.Local
}

fun NetworkEngine.sessionState(): NetworkSessionState {
    val authority = when {
        singleplayerServer -> NetworkAuthority.Local
        isServer -> NetworkAuthority.Host
        isProxyController -> NetworkAuthority.Proxy
        else -> NetworkAuthority.Client
    }
    val phase = if (gameHasBeenStarted) NetworkSessionPhase.Game else NetworkSessionPhase.Room
    val active = networkGameActive
    val connected = when (authority) {
        NetworkAuthority.Local -> true
        NetworkAuthority.Host -> active
        NetworkAuthority.Proxy, NetworkAuthority.Client -> active && getActiveServerConnection()?.isConnected == true
    }
    val connection = when {
        connected -> ServerConnectionPhase.Connected
        active -> ServerConnectionPhase.Waiting
        else -> ServerConnectionPhase.Absent
    }
    return networkSessionState(authority, phase, connection)
}

internal fun networkSessionState(
    authority: NetworkAuthority,
    phase: NetworkSessionPhase,
    connection: ServerConnectionPhase,
): NetworkSessionState {
    return when {
        phase == NetworkSessionPhase.Game && connection == ServerConnectionPhase.Connected -> NetworkSessionState.Playing(authority)
        phase == NetworkSessionPhase.Game -> NetworkSessionState.Disconnected(authority)
        authority == NetworkAuthority.Local || connection == ServerConnectionPhase.Connected -> NetworkSessionState.Room(authority)
        authority != NetworkAuthority.Client || connection == ServerConnectionPhase.Waiting -> NetworkSessionState.OpeningRoom(authority)
        else -> NetworkSessionState.Detached
    }
}
