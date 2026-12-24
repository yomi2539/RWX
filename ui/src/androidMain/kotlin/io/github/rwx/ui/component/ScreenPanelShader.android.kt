package io.github.rwx.ui.component

import android.graphics.Paint
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas

@Composable
internal actual fun rememberScreenPanelRenderer(): ScreenPanelRenderer = remember {
    if (Build.VERSION.SDK_INT >= 33) AndroidScreenPanelRenderer() else CompatibleScreenPanelRenderer()
}

@RequiresApi(33)
private class AndroidScreenPanelRenderer : ScreenPanelRenderer {
    private val shader = RuntimeShader(screenPanelShader)
    private val paint = Paint().apply {
        shader = this@AndroidScreenPanelRenderer.shader
    }

    override fun DrawScope.draw(progress: Float, direction: Float, accent: Color, surface: Color) {
        shader.setFloatUniform("resolution", size.width, size.height)
        shader.setFloatUniform("progress", progress)
        shader.setFloatUniform("direction", direction)
        shader.setFloatUniform("density", density)
        shader.setFloatUniform("accent", accent.red, accent.green, accent.blue)
        shader.setFloatUniform("surface", surface.red, surface.green, surface.blue)
        drawIntoCanvas { it.nativeCanvas.drawRect(0f, 0f, size.width, size.height, paint) }
    }
}

private class CompatibleScreenPanelRenderer : ScreenPanelRenderer {
    override fun DrawScope.draw(progress: Float, direction: Float, accent: Color, surface: Color) {
        val count = screenPanelBandCount(size.height, density)
        val height = size.height / count
        val corner = minOf(7f * density, height * 0.4f)
        val strength = (progress / 0.12f).coerceIn(0f, 1f) * ((1f - progress) / 0.18f).coerceIn(0f, 1f)
        fun x(value: Float) = if (direction > 0f) value else size.width - value
        repeat(count) { index ->
            val front = screenPanelFront(size.width, density, progress, index, count)
            val top = index * height
            val middle = top + height / 2f
            val ink = accent.copy(alpha = strength * 0.48f)
            drawLine(ink, Offset(x(front - corner), top), Offset(x(front), top + corner), density)
            drawLine(ink, Offset(x(front), top + corner), Offset(x(front), top + height), density)
            drawLine(ink, Offset(x(front - 17f * density), middle), Offset(x(front + 5f * density), middle), density)
            drawLine(ink, Offset(x(front - 16f * density), middle - 5f * density),
                Offset(x(front - 16f * density), middle + 5f * density), density)
        }
    }
}
