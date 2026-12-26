package io.github.rwx.ui.data

import com.corrodinggames.rts.gameFramework.network.ServerInfo
import io.github.rwx.i18n.I18n
import io.github.rwx.map.MapMetadata
import io.github.rwx.p2p.P2PRoomAdvertisement
import io.github.rwx.ui.model.ModeLabel
import io.github.rwx.ui.model.MultiplayerRoomItem

internal fun p2pRoomToMultiplayerItem(room: P2PRoomAdvertisement): MultiplayerRoomItem =
    MultiplayerRoomItem(
        roomId = room.roomId.orEmpty(),
        hostName = room.createdBy ?: I18n.multiplayer.unknown(),
        mapName = room.getMapDisplayName().withModeSuffix(room.requiredFeatures),
        playersLabel = "${room.currentPlayers.coerceAtLeast(0)}/${room.maxPlayers.coerceAtLeast(0)}",
        versionLabel = room.gameVersionString?.let { "v$it" } ?: I18n.multiplayer.unknown(),
        requiresPassword = room.requiresPassword,
        hasMods = room.hasMods,
        transportLabel = when {
            room.isLanRoom -> "LAN"
            !room.webrtcSignaling.isNullOrBlank() -> "WebRTC"
            else -> "P2P"
        },
        stateLabel = room.gameState ?: "Unknown",
        infoText = room.getInfoText(),
    )

private fun String.withModeSuffix(requiredFeatures: List<String>): String =
    requiredFeatures.ModeLabel()?.let { "$this - $it" } ?: this

internal fun serverInfoToMultiplayerItem(server: ServerInfo): MultiplayerRoomItem =
    MultiplayerRoomItem(
        roomId = server.getConnectDescriptor(),
        hostName = server.createdBy ?: server.publicHost ?: server.lanHost ?: I18n.multiplayer.unknown(),
        mapName = server.mapPath?.let(MapMetadata::getMapName) ?: server.serverMessage ?: "<No Map>",
        playersLabel = "${server.currentPlayers.coerceAtLeast(0)}/${server.maxPlayers.coerceAtLeast(0)}",
        versionLabel = server.gameVersionString?.let { if (it == "ANY") it else "v$it" } ?: I18n.multiplayer.unknown(),
        requiresPassword = server.requiresPassword,
        hasMods = server.hasMods,
        transportLabel = when {
            server.isLanServer -> "LAN"
            server.isDedicatedServer -> "Dedicated"
            server.isPortOpen -> "Internet"
            else -> "Unknown"
        },
        stateLabel = server.gameState ?: "Unknown",
        joinAddress = server.getConnectDescriptor(),
        originalServerId = server.serverId?.takeIf { it.isNotBlank() },
        infoText = runCatching { server.getInfoText() }.getOrDefault(""),
    )
