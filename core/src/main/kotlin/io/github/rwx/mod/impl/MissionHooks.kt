package io.github.rwx.mod.impl

import com.corrodinggames.rts.game.map.MapLoadException
import com.corrodinggames.rts.game.map.MapObject
import com.corrodinggames.rts.gameFramework.mission.MissionEngine
import com.corrodinggames.rts.gameFramework.network.GameInputStream
import com.corrodinggames.rts.gameFramework.network.GameOutputStream
import io.github.rwx.mod.registry.GameModeRegistry
import java.io.DataInputStream
import java.io.IOException

/** Native entrypoints forward here; public mod callbacks receive only mod-api types. */
object MissionHooks {
    @JvmStatic
    fun hasMode(mission: MissionEngine) = GameModeRegistry.active(mission)
    @JvmStatic
    fun reset(mission: MissionEngine) = GameModeRegistry.resetAll()
    @JvmStatic
    fun ownsObject(objectData: MapObject) = GameModeRegistry.ownsObject(objectData.type)
    @JvmStatic
    fun validateMap(info: MapObject?): Boolean {
        val id = GameModeRegistry.readMode(info) ?: return false
        if (!GameModeRegistry.supports(id)) throw MapLoadException("Game mode mod is not enabled: $id")
        val engine = com.corrodinggames.rts.gameFramework.GameEngine.getInstance()
        if (engine?.isNetworkGameActive() == true && engine.networkEngine?.p2pSession != true) {
            throw MapLoadException("JVM game modes require single-player or P2P multiplayer")
        }
        return true
    }

    @JvmStatic
    fun start(mission: MissionEngine, info: MapObject) {
        GameModeRegistry.start(mission, checkNotNull(GameModeRegistry.readMode(info)))
    }

    @JvmStatic
    fun update(mission: MissionEngine, delta: Float) = GameModeRegistry.update(mission, delta)
    @JvmStatic
    fun draw(mission: MissionEngine) = GameModeRegistry.render(mission)
    @JvmStatic
    fun hasEditorChanges(mission: MissionEngine) = GameModeRegistry.editorData(mission) != null
    @JvmStatic
    fun exportEditorMap(mission: MissionEngine, path: String) = GameModeRegistry.export(mission, path)

    @JvmStatic
    fun writeState(mission: MissionEngine, stream: GameOutputStream) {
        val snapshot = GameModeRegistry.snapshot(mission)
        stream.writeBoolean(snapshot != null)
        snapshot?.let { (id, bytes) -> stream.writeStringUTF(id); stream.writeBytesWithLength(bytes) }
    }

    @JvmStatic
    fun readState(mission: MissionEngine, stream: GameInputStream) {
        if (!stream.readBoolean()) {
            reset(mission); return
        }
        val id = stream.readUTF()
        val length = stream.readInt()
        if (length < 0 || length > 8 * 1024 * 1024) throw IOException("Invalid game mode state length")
        val bytes = ByteArray(length)
        DataInputStream(stream.activeInputStream).readFully(bytes)
        try {
            GameModeRegistry.start(mission, id, bytes)
        } catch (error: Exception) {
            throw IOException("Failed to restore game mode $id", error)
        }
    }
}
