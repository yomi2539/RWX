package io.github.rwx.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.skiaCanvas
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

private val panelEffect by lazy { RuntimeEffect.makeForShader(dialogPanelShader) }

@Composable
internal actual fun rememberDialogPanelRenderer(): DialogPanelRenderer {
    val renderer = remember { DesktopDialogPanelRenderer() }
    DisposableEffect(renderer) { onDispose { renderer.close() } }
    return renderer
}

private class DesktopDialogPanelRenderer : DialogPanelRenderer {
    private val builder = RuntimeShaderBuilder(panelEffect)
    private val paint = Paint()

    override fun DrawScope.draw(aperture: Float, phase: Float, accent: Color, surface: Color) {
        builder.uniform("resolution", size.width, size.height)
        builder.uniform("aperture", aperture)
        builder.uniform("phase", phase)
        builder.uniform("density", density)
        builder.uniform("accent", accent.red, accent.green, accent.blue)
        builder.uniform("surface", surface.red, surface.green, surface.blue)
        builder.makeShader().use { shader ->
            paint.shader = shader
            try {
                drawIntoCanvas { it.skiaCanvas.drawRect(Rect.makeWH(size.width, size.height), paint) }
            } finally { paint.shader = null }
        }
    }

    fun close() { paint.close(); builder.close() }
}
