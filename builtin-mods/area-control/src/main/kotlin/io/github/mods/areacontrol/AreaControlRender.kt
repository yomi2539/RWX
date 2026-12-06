package io.github.mods.areacontrol

import io.github.rwx.mod.api.*
import kotlin.math.*

internal fun AreaControlMode.drawZones(context: GameModeRenderContext, canvas: RenderCanvas) {
    for (zone in zones) {
        val bounds = zone.rules.objectData
        val left = context.screenX(bounds.x);
        val top = context.screenY(bounds.y)
        val width = bounds.width * context.zoom;
        val height = bounds.height * context.zoom
        if (width <= 0f || height <= 0f || left + width < 0f || top + height < 0f || left > context.viewportWidth || top > context.viewportHeight) continue
        val alliance = if (zone.owner >= 0) zone.owner else zone.target
        val fill = if (zone.contested) RgbaColor(240, 184, 64, 42) else color(alliance, if (zone.owner < 0) 34 else 46)
        val border = if (zone.contested) RgbaColor(255, 205, 72, 230) else color(alliance, 220)
        val centerX = left + width * 0.5f;
        val centerY = top + height * 0.5f
        val progress = if (zone.target >= 0) (zone.capture / zone.rules.captureTicks).coerceIn(0f, 1f) else 0f
        if (zone.rules.circle) {
            val radius = min(width, height) * 0.5f
            canvas.drawCircle(centerX, centerY, radius, fill)
            canvas.drawCircle(centerX, centerY, radius, border, style = RenderShapeStyle.STROKE, strokeWidth = 2f)
            if (progress > 0f) {
                val steps = max(1, ceil((radius / 4f).toInt().coerceIn(12, 72) * progress).toInt())
                var previousX = centerX;
                var previousY = centerY - radius
                for (step in 1..steps) {
                    val angle = (-90f + progress * 360f * step / steps) * PI / 180.0
                    val x = centerX + cos(angle).toFloat() * radius;
                    val y = centerY + sin(angle).toFloat() * radius
                    canvas.drawLine(previousX, previousY, x, y, color(zone.target, 235), 4f)
                    previousX = x; previousY = y
                }
            }
        } else {
            canvas.drawRect(centerX, centerY, width, height, fill)
            canvas.drawRect(centerX, centerY, width, height, border, style = RenderShapeStyle.STROKE, strokeWidth = 2f)
            if (progress > 0f) {
                val barHeight = (height * 0.04f).coerceIn(4f, 8f)
                canvas.drawRect(
                    left + width * progress * 0.5f, top + height - barHeight * 0.5f,
                    width * progress, barHeight, color(zone.target, 205)
                )
            }
        }
        val text = if (zone.contested) "${zone.rules.id} contested" else "${zone.rules.id}: ${label(zone.owner)}"
        canvas.drawText(text, centerX, centerY, RgbaColor(245, 246, 241), 11f * context.uiScale)
    }
}
