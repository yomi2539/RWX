package io.github.rwx.mod.api

import kotlin.collections.Map

interface Map {
    fun info(): MapInfo?
    fun objects(): List<MapObjectData> = emptyList()
    fun properties(): kotlin.collections.Map<String, String> = emptyMap()
    fun updateGameModeMap(data: GameModeMapData) {
        error("Map editing is not available")
    }
    fun tileAt(x: Int, y: Int): TerrainTile?
    fun addOverlay(x: Int, y: Int, binding: TerrainOverlayBinding)
    fun removeOverlay(x: Int, y: Int, rendererId: String)
    fun overlayAt(x: Int, y: Int, rendererId: String): TerrainOverlayBinding?
    fun overlaysAt(x: Int, y: Int): List<TerrainOverlayBinding>
    fun registerMap(definition: MapDefinition)
    fun registerTileset(definition: TilesetDefinition)
}

data class MapDefinition(
    val id: String,
    val name: LocalizedText,
    val file: String,
    val preview: String? = null,
    val tags: Set<String> = emptySet()
)

data class TilesetDefinition(
    val id: String,
    val image: String,
    val properties: MutableMap<String, Any?> = mutableMapOf()
)

interface Rule {
    fun registerGameMode(definition: GameModeDefinition)
    fun registerEditorAction(definition: EditorActionDefinition) {
        error("Editor actions are not available")
    }

    fun activeGameMode(): GameMode? = null
    fun ensureEditorGameMode(id: String): GameMode = error("Game mode editing is not available")
}

data class GameModeDefinition(
    val id: String,
    val displayName: LocalizedText,
    val properties: MutableMap<String, Any?> = mutableMapOf(),
    val objectTypes: Set<String> = emptySet(),
    val mapPropertyKeys: Set<String> = emptySet(),
    val features: Set<String> = emptySet(),
    val factory: GameModeFactory,
)

interface Localization {
    fun register(locale: String, entries: kotlin.collections.Map<String, String>)
    fun translate(key: String, locale: String? = null, args: kotlin.collections.Map<String, Any?> = emptyMap()): String
}

interface Audio {
    fun registerSound(id: String, file: String, properties: kotlin.collections.Map<String, Any?> = emptyMap())
    fun registerMusic(id: String, file: String, properties: Map<String, Any?> = emptyMap())
    fun playSound(id: String, x: Float? = null, y: Float? = null, volume: Float = 1f)
}
