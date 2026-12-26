package io.github.rwx.net

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.network.GameModeType
import com.corrodinggames.rts.gameFramework.network.NetworkCallbacks
import com.corrodinggames.rts.gameFramework.network.NetworkConnection
import io.github.rwx.session.SessionEventQueue

open class SessionNetworkCallbacks : NetworkCallbacks() {
    override fun onStartGameEvent() {
        super.onStartGameEvent()
        if (!GameEngine.isNonAndroidVersion) return
        SessionEventQueue.requestBattleRoomGameStarted()
    }

    /** Chat / system message shown in the battle room (sender is null for system messages). */
    override fun a(color: Int, sender: String?, message: String?, connection: NetworkConnection?) {
        if (!GameEngine.isNonAndroidVersion) return // Android already routes through the bridge
        val networkEngine = GameEngine.getInstance()?.networkEngine ?: return
        if (networkEngine.gameHasBeenStarted) return // in-game chat goes to the message manager
        val text = message?.takeIf { it.isNotBlank() } ?: return
        SessionEventQueue.appendBattleRoomChatMessage(
            text = if (sender.isNullOrBlank()) text else "$sender: $text",
            // `color` is the author team id (-1 = system/no team), used directly as the tint index.
            teamColorIndex = color,
        )
    }

    /** Battle-room UI refresh (original desktop runs librocket `mp.refreshUI()` here). */
    override fun c() {
        val engine = GameEngine.getInstance()
        val networkEngine = engine?.networkEngine
        if (networkEngine?.gameHasBeenStarted == true) return
        if (networkEngine != null && !networkEngine.isServer && networkEngine.gameSetupReceived) {
            val mapPath = networkEngine.roomSettings.mapPath?.takeIf { it.isNotBlank() }?.let { mapName ->
                if (networkEngine.roomSettings.gameModeType == GameModeType.savedGame) mapName
                else networkEngine.networkMapPath
            }
            if (!mapPath.isNullOrBlank()) {
                networkEngine.selectedMapPath = mapPath
                engine.currentMapPath = mapPath
            }
        }
        SessionEventQueue.requestBattleRoomRefresh()
    }
}
