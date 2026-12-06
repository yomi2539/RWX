package io.github.mods.areacontrol

import io.github.rwx.mod.api.*
import kotlin.math.min

internal object AreaControlEditor {
    fun register(api: Api) {
        fun action(
            id: String, name: String, description: String, selection: EditorSelectionKind,
            preview: EditorPreviewHandler? = null, handler: (EditorSelection) -> Unit
        ) {
            api.rules.registerEditorAction(
                EditorActionDefinition(
                    "areaControl.$id", MODE_ID, LocalizedText.literal(name),
                    LocalizedText.literal(description), selection, preview = preview
                ) { context ->
                    runCatching { handler(context.selection) }.onFailure {
                        api.ui.showMessage(
                            LocalizedText.literal(
                                it.message ?: "Zone edit failed"
                            )
                        )
                    }
                })
        }
        action(
            "addCircleZone", "Add Circle Zone", "Drag to add a circular control zone", EditorSelectionKind.CIRCLE,
            zonePreview(circle = true)
        ) { add(api, it, true) }
        action(
            "addRectZone", "Add Rect Zone", "Drag to add a rectangular control zone", EditorSelectionKind.RECTANGLE,
            zonePreview(circle = false)
        ) { add(api, it, false) }
        action("editZone", "Edit Zone", "Edit the control zone at this point", EditorSelectionKind.POINT) {
            edit(
                api,
                it
            )
        }
        action("deleteZone", "Delete Zone", "Delete the control zone at this point", EditorSelectionKind.POINT) {
            val mode = mode(api);
            val index = mode.zoneAt(it.x, it.y)
            if (index >= 0) mode.removeZone(index) else api.ui.showMessage(LocalizedText.literal("No control zone at this point"))
        }
    }

    private fun zonePreview(circle: Boolean) = EditorPreviewHandler { context, canvas ->
        val selection = context.selection
        val render = context.render
        var width = selection.width.takeIf { it > 0f } ?: if (circle) 320f else 420f
        var height = selection.height.takeIf { it > 0f } ?: if (circle) 320f else 260f
        if (circle) {
            val diameter = min(width, height)
            width = diameter
            height = diameter
        }
        val centerX = render.screenX(selection.x)
        val centerY = render.screenY(selection.y)
        val drawWidth = width * render.zoom
        val drawHeight = height * render.zoom
        val stroke = 2f * render.uiScale
        val fill = RgbaColor(120, 90, 200, 60)
        val border = RgbaColor(200, 160, 255, 220)
        if (circle) {
            val radius = min(drawWidth, drawHeight) * 0.5f
            if (radius > 0f) {
                canvas.drawCircle(centerX, centerY, radius, fill, style = RenderShapeStyle.FILL)
                canvas.drawCircle(
                    centerX,
                    centerY,
                    radius,
                    border,
                    style = RenderShapeStyle.STROKE,
                    strokeWidth = stroke
                )
            }
        } else if (drawWidth > 0f && drawHeight > 0f) {
            canvas.drawRect(centerX, centerY, drawWidth, drawHeight, fill, style = RenderShapeStyle.FILL)
            canvas.drawRect(
                centerX,
                centerY,
                drawWidth,
                drawHeight,
                border,
                style = RenderShapeStyle.STROKE,
                strokeWidth = stroke
            )
        }
    }

    private fun mode(api: Api) = api.rules.ensureEditorGameMode(MODE_ID) as AreaControlMode
    private fun add(api: Api, selection: EditorSelection, circle: Boolean) {
        val mode = mode(api)
        val width = selection.width.takeIf { it > 0f } ?: if (circle) 320f else 420f
        val height = selection.height.takeIf { it > 0f } ?: if (circle) 320f else 260f
        val finalWidth = if (circle) min(width, height) else width
        val finalHeight = if (circle) finalWidth else height
        var index = 0
        fun id(index: Int) = if (index < 26) ('A' + index).toString() else "Z${index + 1}"
        while (mode.zones.any { it.rules.id == id(index) }) index++
        mode.addZone(
            MapObjectData(
                id(index), ZONE_TYPE, selection.x - finalWidth * 0.5f, selection.y - finalHeight * 0.5f,
                finalWidth, finalHeight, mapOf(
                    "shape" to if (circle) "circle" else "rect", "capture_time" to "8",
                    "neutralize_time" to "4", "score_rate" to "1", "score_interval" to "3", "ground_only" to "true"
                )
            )
        )
        api.ui.showGameMessage(LocalizedText.literal("Added control zone ${id(index)}"), true)
    }

    private fun edit(api: Api, selection: EditorSelection) {
        val mode = mode(api);
        val index = mode.zoneAt(selection.x, selection.y)
        if (index < 0) {
            api.ui.showMessage(LocalizedText.literal("No control zone at this point")); return
        }
        val zone = mode.zones[index].rules
        val data = zone.toObject()
        fun field(id: String, label: String, value: String, hint: String = "") =
            FormField(id, LocalizedText.literal(label), value, hint)

        val form = FormDefinition(
            LocalizedText.literal("Edit Zone"), LocalizedText.literal("Edit control zone properties."), listOf(
                field("id", "Name", data.id), field("victoryScore", "Victory score", mode.scoreLimit.toString(), "500"),
                field("shape", "Shape", if (zone.circle) "circle" else "rect", "circle/rect"),
                field("x", "X", data.x.toString()), field("y", "Y", data.y.toString()),
                field("width", "Width", data.width.toString()), field("height", "Height", data.height.toString()),
                field("capture_time", "Capture time", data.properties.getValue("capture_time")),
                field("neutralize_time", "Neutralize time", data.properties.getValue("neutralize_time")),
                field("score_rate", "Score rate", zone.scoreRate.toString()),
                field("score_interval", "Score interval", data.properties.getValue("score_interval")),
                field("max_capture_weight", "Max capture weight", zone.maxWeight.toString()),
                field("ground_only", "Ground only", zone.groundOnly.toString(), "true/false"),
                field(
                    "starting_owner",
                    "Starting alliance",
                    if (zone.startingOwner < 0) "neutral" else zone.startingOwner.toString(),
                    "neutral or alliance id"
                ),
            )
        )
        api.ui.showForm(form) { values ->
            runCatching {
                val current = mode(api)
                val currentIndex = current.zones.indexOfFirst { it.rules.id == data.id }
                require(currentIndex >= 0) { "This zone no longer exists" }
                fun number(key: String): Float =
                    checkNotNull(values[key]?.trim()?.toFloatOrNull()) { "$key must be a number" }
                        .also { require(it.isFinite()) { "$key must be finite" } }

                val name = values["id"]?.trim().orEmpty(); require(name.isNotBlank()) { "Name must not be empty" }
                val shape = values["shape"]?.trim()
                    ?.lowercase(); require(shape == "circle" || shape == "rect") { "Shape must be circle or rect" }
                val rawWidth = number("width");
                val rawHeight = number("height")
                val width = if (shape == "circle") min(rawWidth, rawHeight) else rawWidth
                val height = if (shape == "circle") width else rawHeight
                val ground = values["ground_only"]?.trim()
                    ?.lowercase(); require(ground == "true" || ground == "false") { "Ground only must be true or false" }
                val properties = data.properties + values.filterKeys {
                    it in setOf(
                        "capture_time",
                        "neutralize_time",
                        "score_rate",
                        "score_interval",
                        "max_capture_weight",
                        "starting_owner"
                    )
                } +
                        mapOf("id" to name, "shape" to shape, "ground_only" to ground)
                val scoreLimit =
                    values["victoryScore"]?.trim()?.toIntOrNull() ?: error("Victory score must be an integer")
                current.replaceZone(
                    currentIndex,
                    MapObjectData(name, ZONE_TYPE, number("x"), number("y"), width, height, properties),
                    scoreLimit
                )
                api.ui.showGameMessage(LocalizedText.literal("Updated control zone $name"), true)
            }.onFailure { api.ui.showMessage(LocalizedText.literal(it.message ?: "Zone edit failed")) }
        }
    }
}
