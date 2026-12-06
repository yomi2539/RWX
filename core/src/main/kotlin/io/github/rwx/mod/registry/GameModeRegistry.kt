package io.github.rwx.mod.registry

import com.corrodinggames.rts.game.map.MapLoadException
import com.corrodinggames.rts.game.map.MapObject
import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.mission.MissionEngine
import io.github.rwx.mod.api.*
import io.github.rwx.mod.impl.ApiImpl
import io.github.rwx.mod.impl.MapObjectBridge
import java.util.IdentityHashMap
import java.util.Locale

object GameModeRegistry : OwnedRegistry {
    const val MAP_PROPERTY = "game_mode"

    private data class Registration(val owner: ApiImpl?, val definition: GameModeDefinition)
    private data class Session(val registration: Registration, val mode: GameMode)

    private val modes = linkedMapOf<String, Registration>()
    private val sessions = IdentityHashMap<MissionEngine, Session>()
    private val failures = ModFailureLog("Game mode")

    @Synchronized
    fun register(owner: ApiImpl, definition: GameModeDefinition) = registerOwned(owner, definition)


    private fun registerOwned(owner: ApiImpl?, definition: GameModeDefinition) {
        require(definition.id.isNotBlank()) { "Game mode id must not be blank" }
        val key = key(definition.id)
        require(key !in modes) { "Game mode already registered: ${definition.id}" }
        FeatureRegistry.declare(owner, "mode:$key")
        definition.features.forEach { FeatureRegistry.declare(owner, it) }
        modes[key] = Registration(owner, definition)
    }

    @Synchronized
    override fun unregister(owner: ApiImpl) {
        val retired = sessions.entries.filter { it.value.registration.owner === owner }.map { it.key }
        retired.forEach(::reset)
        modes.values.removeIf { it.owner === owner }
    }

    @Synchronized
    fun supports(id: String): Boolean = key(id) in modes

    @Synchronized
    fun displayName(id: String): LocalizedText? = modes[key(id)]?.definition?.displayName

    @Synchronized
    fun ownsObject(objectType: String?): Boolean = modes.values.any {
        it.definition.objectTypes.any { type -> type.equals(objectType, ignoreCase = true) }
    }

    fun readMode(info: MapObject?): String? =
        info?.getDescriptionIgnoreCase(MAP_PROPERTY)?.trim()?.takeIf(String::isNotEmpty)

    @Synchronized
    fun active(mission: MissionEngine): Boolean = sessions[mission]?.mode?.active == true

    @Synchronized
    fun active(owner: ApiImpl): GameMode? = GameEngine.getInstance()?.missionEngine?.let { sessions[it] }
        ?.takeIf { it.registration.owner === owner }?.mode

    @Synchronized
    fun ensureEditorMode(owner: ApiImpl, id: String): GameMode {
        check(com.corrodinggames.rts.game.units.EditorOrBuilder.isEditorAvailable()) { "Sandbox editor is not active" }
        val mission = checkNotNull(GameEngine.getInstance()?.missionEngine) { "No mission loaded" }
        val existing = sessions[mission]
        if (existing != null) {
            check(existing.registration.owner === owner && key(existing.registration.definition.id) == key(id)) {
                "Another game mode is active"
            }
            return existing.mode
        }
        return start(mission, id, editor = true, expectedOwner = owner)
    }

    @Synchronized
    fun start(
        mission: MissionEngine, id: String, state: ByteArray? = null, editor: Boolean = false,
        expectedOwner: ApiImpl? = null
    ): GameMode {
        val registration = modes[key(id)] ?: throw MapLoadException("Game mode mod is not enabled: $id")
        check(expectedOwner == null || expectedOwner === registration.owner) { "Game mode belongs to another mod" }
        val owner = registration.owner ?: throw MapLoadException("Game mode is host-managed and cannot be started: $id")
        resetAll()
        val context = GameModeContext(owner, MapObjectBridge.properties(), MapObjectBridge.objects(), editor)
        val mode = checkNotNull(registration.definition.factory).create(context, state)
        sessions[mission] = Session(registration, mode)
        if (state != null) mode.editorData()?.let { data ->
            validateMapData(registration.definition, data)
            MapObjectBridge.update(registration.definition.objectTypes, data)
        }
        return mode
    }

    @Synchronized
    fun reset(mission: MissionEngine) {
        val session = sessions.remove(mission) ?: return
        failures.runSafely("dispose:${session.registration.definition.id}") { session.mode.dispose() }
    }

    @Synchronized
    fun resetAll() {
        sessions.keys.toList().forEach(::reset)
    }

    @Synchronized
    fun update(mission: MissionEngine, delta: Float) {
        val session = sessions[mission]?.takeIf { it.mode.active } ?: return
        failures.runSafelyOncePerId("update:${session.registration.definition.id}") { session.mode.update(delta) }
    }

    @Synchronized
    fun render(mission: MissionEngine) {
        val session = sessions[mission]?.takeIf { it.mode.active } ?: return
        val engine = GameEngine.getInstance() ?: return
        val graphics = engine.renderGraphicsEngine ?: return
        val canvas = RenderRegistry.EngineRenderCanvas(graphics)
        canvas.save()
        try {
            failures.runSafelyOncePerId("render:${session.registration.definition.id}") {
                session.mode.renderWorld(RenderRegistry.gameModeRenderContext(engine), canvas)
            }
        } finally {
            canvas.finish()
        }
    }

    @Synchronized
    fun snapshot(mission: MissionEngine): Pair<String, ByteArray>? = sessions[mission]
        ?.takeIf { it.mode.active || it.mode.editorData() != null }?.let {
            val bytes = it.mode.snapshot()
            require(bytes.size <= 8 * 1024 * 1024) { "Game mode snapshot exceeds 8 MiB" }
            it.registration.definition.id to bytes
        }

    @Synchronized
    fun editorData(mission: MissionEngine): GameModeMapData? = sessions[mission]?.mode?.editorData()

    @Synchronized
    fun updateMap(owner: ApiImpl, data: GameModeMapData) {
        val mission = checkNotNull(GameEngine.getInstance()?.missionEngine) { "No mission loaded" }
        val registration = checkNotNull(sessions[mission]) { "No game mode is active" }.registration
        check(registration.owner === owner) { "Game mode belongs to another mod" }
        validateMapData(registration.definition, data)
        MapObjectBridge.update(registration.definition.objectTypes, data)
    }

    @Synchronized
    fun export(mission: MissionEngine, path: String) {
        val session = sessions[mission] ?: return
        val data = session.mode.editorData() ?: return
        validateMapData(session.registration.definition, data)
        MapObjectBridge.export(path, session.registration.definition.objectTypes, data)
    }

    @Synchronized
    fun requireOwnedMode(owner: ApiImpl, id: String) {
        val registration = modes[key(id)]
        check(registration != null && (registration.owner === owner || registration.owner == null)) {
            "Game mode is not registered by this mod: $id"
        }
    }

    private fun validateMapData(definition: GameModeDefinition, data: GameModeMapData) {
        require(data.objects.all { objectData -> definition.objectTypes.any { it.equals(objectData.type, true) } }) {
            "Map update contains an undeclared object type"
        }
        require(data.properties.keys.all {
            it.equals(MAP_PROPERTY, true) || definition.mapPropertyKeys.any { key -> key.equals(it, true) }
        }) {
            "Map update contains an undeclared property"
        }
        require(data.objects.map { it.id }.distinct().size == data.objects.size) { "Map object ids must be unique" }
    }

    private fun key(id: String) = id.trim().lowercase(Locale.ROOT)
}
