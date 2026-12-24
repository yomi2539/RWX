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
internal actual fun rememberDialogPanelRenderer(): DialogPanelRenderer = remember {
    if (Build.VERSION.SDK_INT >= 33) AndroidDialogPanelRenderer() else CompatibleDialogPanelRenderer()
}

@RequiresApi(33)
private class AndroidDialogPanelRenderer : DialogPanelRenderer {
    private val shader = RuntimeShader(dialogPanelShader)
    private val paint = Paint().apply { shader = this@AndroidDialogPanelRenderer.shader }

    override fun DrawScope.draw(aperture: Float, phase: Float, accent: Color, surface: Color) {
        shader.setFloatUniform("resolution", size.width, size.height)
        shader.setFloatUniform("aperture", aperture)
        shader.setFloatUniform("phase", phase)
        shader.setFloatUniform("density", density)
        shader.setFloatUniform("accent", accent.red, accent.green, accent.blue)
        shader.setFloatUniform("surface", surface.red, surface.green, surface.blue)
        drawIntoCanvas { it.nativeCanvas.drawRect(0f, 0f, size.width, size.height, paint) }
    }
}

/** The same panel seams on Android versions that predate programmable canvas shaders. */
private class CompatibleDialogPanelRenderer : DialogPanelRenderer {
    override fun DrawScope.draw(aperture: Float, phase: Float, accent: Color, surface: Color) {
        val strength = ((1f - phase) / 0.16f).coerceIn(0f, 1f)
        val ink = accent.copy(alpha = strength * 0.48f)
        val front = (size.height * aperture / 2f).coerceAtLeast(0.5f * density)
        for (side in listOf(-1f, 1f)) {
            val y = size.height / 2f + front * side
            drawLine(ink, Offset(0f, y), Offset(size.width, y), density)
            for (x in listOf(8f * density, size.width - 8f * density)) {
                drawLine(ink, Offset(x, y - side * 5f * density), Offset(x, y + side * 7f * density), density)
                drawLine(ink, Offset(x, y + side * 6f * density),
                    Offset(x + (if (x < size.width / 2f) 14f else -14f) * density, y + side * 6f * density), density)
            }
        }
    }
}
