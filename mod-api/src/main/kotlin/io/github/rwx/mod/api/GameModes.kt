package io.github.rwx.mod.api

/** One mode instance belongs to one running map; the host owns its lifetime. */
interface GameMode {
    val active: Boolean
    fun update(deltaTicks: Float)

    /** Coordinates passed to [canvas] are screen pixels; use [GameModeRenderContext] to convert world positions. */
    fun renderWorld(context: GameModeRenderContext, canvas: RenderCanvas) {}

    /** Mod-owned save payload, limited to 8 MiB by the host. */
    fun snapshot(): ByteArray

    /** Return empty objects with removed properties to persist deletion of the last editor object. */
    fun editorData(): GameModeMapData? = null
    fun dispose() {}
}

fun interface GameModeFactory {
    /** [state] is the mod's own snapshot, or null for a new map/editor session. */
    fun create(context: GameModeContext, state: ByteArray?): GameMode
}

data class GameModeContext(
    val api: Api,
    val mapProperties: kotlin.collections.Map<String, String>,
    val objects: List<MapObjectData>,
    val editor: Boolean = false,
)

data class GameModeRenderContext(
    val viewX: Float,
    val viewY: Float,
    val zoom: Float,
    val viewportWidth: Float,
    val viewportHeight: Float,
    val uiScale: Float,
) {
    fun screenX(worldX: Float): Float = (worldX - viewX) * zoom
    fun screenY(worldY: Float): Float = (worldY - viewY) * zoom
}

/** A plain snapshot of an object on the map's triggers layer, in world coordinates. */
data class MapObjectData(
    val id: String,
    val type: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val properties: kotlin.collections.Map<String, String> = emptyMap(),
) {
    init {
        require(id.isNotBlank()) { "Map object id must not be blank" }
        require(listOf(x, y, width, height).all(Float::isFinite)) { "Map object bounds must be finite" }
        require(width >= 0f && height >= 0f) { "Map object dimensions must not be negative" }
    }
}

/** Replaces the mode's declared object types and updates only its declared property keys. */
data class GameModeMapData(
    val objects: List<MapObjectData>,
    val properties: kotlin.collections.Map<String, String?>,
)

enum class EditorSelectionKind { POINT, RECTANGLE, CIRCLE }

data class EditorSelection(
    val x: Float,
    val y: Float,
    val width: Float = 0f,
    val height: Float = 0f,
)

data class EditorActionContext(val api: Api, val selection: EditorSelection)

fun interface EditorActionHandler {
    fun execute(context: EditorActionContext)
}

/**
 * Drag-selection preview for area editor actions. [selection] uses the same
 * coordinates the action handler receives on release (center x/y plus size).
 * [render] converts world positions to screen pixels for [canvas] drawing.
 */
data class EditorPreviewContext(
    val api: Api,
    val selection: EditorSelection,
    val render: GameModeRenderContext,
)

fun interface EditorPreviewHandler {
    fun draw(context: EditorPreviewContext, canvas: RenderCanvas)
}

data class EditorActionDefinition(
    val id: String,
    val modeId: String,
    val displayName: LocalizedText,
    val description: LocalizedText,
    val selection: EditorSelectionKind = EditorSelectionKind.POINT,
    val preview: EditorPreviewHandler? = null,
    val handler: EditorActionHandler,
)

data class FormField(
    val id: String,
    val label: LocalizedText,
    val value: String = "",
    val hint: String = "",
)

data class FormDefinition(
    val title: LocalizedText,
    val message: LocalizedText,
    val fields: List<FormField>,
    val confirmText: LocalizedText = LocalizedText.literal("Save"),
    val cancelText: LocalizedText = LocalizedText.literal("Cancel"),
)
