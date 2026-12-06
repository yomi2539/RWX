package io.github.mods.areacontrol

import io.github.rwx.mod.api.LocalizedText
import io.github.rwx.mod.api.MapObjectData
import io.github.rwx.mod.api.RgbaColor
import java.io.DataInputStream
import java.io.DataOutputStream
import kotlin.math.min

internal const val MODE_ID = "areaControl"
internal const val ZONE_TYPE = "control_zone"
internal const val PREF_PROGRESS_DISPLAY = "progress_display"
internal const val DISPLAY_HUD = "hud"
internal const val DISPLAY_WINDOW = "window"

internal fun areaText(en: String, zh: String, ru: String = en): LocalizedText =
    LocalizedText(literal = en, translations = mapOf("en" to en, "zh-CN" to zh, "ru" to ru))

internal data class ZoneRules(
    val objectData: MapObjectData,
    val circle: Boolean,
    val captureTicks: Float,
    val neutralizeTicks: Float,
    val scoreRate: Int,
    val scoreInterval: Float,
    val maxWeight: Float,
    val groundOnly: Boolean,
    val startingOwner: Int,
) {
    val id get() = objectData.id
    fun contains(x: Float, y: Float): Boolean {
        val bounds = objectData
        if (!circle) return x >= bounds.x && x < bounds.x + bounds.width && y >= bounds.y && y < bounds.y + bounds.height
        val dx = x - bounds.x - bounds.width * 0.5f
        val dy = y - bounds.y - bounds.height * 0.5f
        val radius = min(bounds.width, bounds.height) * 0.5f
        return dx * dx + dy * dy <= radius * radius
    }

    fun toObject(): MapObjectData = objectData.copy(
        properties = objectData.properties + mapOf(
            "id" to id, "shape" to if (circle) "circle" else "rect",
            "capture_time" to (captureTicks / 60f).toString(), "neutralize_time" to (neutralizeTicks / 60f).toString(),
            "score_rate" to scoreRate.toString(), "score_interval" to (scoreInterval / 60f).toString(),
            "max_capture_weight" to maxWeight.toString(), "ground_only" to groundOnly.toString(),
            "starting_owner" to if (startingOwner < 0) "neutral" else startingOwner.toString(),
        )
    )

    companion object {
        fun parse(data: MapObjectData, defaultInterval: Float): ZoneRules {
            require(data.width > 0f && data.height > 0f) { "Zone dimensions must be greater than zero" }
            val properties = data.properties
            val scoreRate = properties["score_rate"]?.toIntOrNull()
                ?: if (properties["score_rate"] == null) 1 else error("Invalid score rate")
            require(scoreRate >= 0) { "Score rate must not be negative" }
            val owner = when (val value = properties["starting_owner"]?.trim()?.lowercase()) {
                null, "neutral", "none", "-1" -> -1
                else -> value.toIntOrNull()?.takeIf { it >= 0 }
                    ?: error("Starting owner must be neutral or an alliance id")
            }
            return ZoneRules(
                data, properties["shape"].equals("circle", true),
                seconds(properties, "capture_time", 20f) * 60f, seconds(properties, "neutralize_time", 10f) * 60f,
                scoreRate, seconds(properties, "score_interval", defaultInterval / 60f) * 60f,
                positive(properties["max_capture_weight"], 5f, "Max capture weight"),
                properties["ground_only"]?.let { it.equals("true", true) || it == "1" } ?: true, owner)
        }
    }
}

internal class Zone(val rules: ZoneRules) {
    var owner = rules.startingOwner
    var target = -1
    var capture = if (owner < 0) 0f else rules.captureTicks
    var scoreTimer = rules.scoreInterval
    var contested = false
}

data class ScoreView(
    val alliance: Int,
    val label: String,
    val members: List<String>,
    val score: Int,
    val color: RgbaColor
)

data class ZoneView(
    val id: String,
    val owner: String,
    val color: RgbaColor,
    val targetColor: RgbaColor,
    val progress: Float,
    val contested: Boolean
)

data class AreaHudState(val scoreLimit: Int, val scores: List<ScoreView>, val zones: List<ZoneView>, val ended: Boolean)

internal fun positive(value: String?, default: Float, label: String): Float =
    (value?.trim()?.toFloatOrNull() ?: if (value == null) default else error("$label must be a number"))
        .also { require(it.isFinite() && it > 0f) { "$label must be finite and greater than zero" } }

internal fun seconds(properties: Map<String, String>, key: String, default: Float): Float =
    positive(properties[key]?.trim()?.removeSuffix("s")?.removeSuffix("S"), default, key)

internal fun DataOutputStream.writeObject(data: MapObjectData) {
    writeUTF(data.id); writeUTF(data.type); writeFloat(data.x); writeFloat(data.y); writeFloat(data.width); writeFloat(
        data.height
    )
    writeInt(data.properties.size)
    data.properties.toSortedMap().forEach { (key, value) -> writeUTF(key); writeUTF(value) }
}

internal fun DataInputStream.readObject(): MapObjectData {
    val id = readUTF();
    val type = readUTF();
    val x = readFloat();
    val y = readFloat();
    val width = readFloat();
    val height = readFloat()
    val properties = linkedMapOf<String, String>()
    repeat(readInt().also { require(it in 0..256) { "Invalid zone property count" } }) {
        properties[readUTF()] = readUTF()
    }
    return MapObjectData(id, type, x, y, width, height, properties)
}
