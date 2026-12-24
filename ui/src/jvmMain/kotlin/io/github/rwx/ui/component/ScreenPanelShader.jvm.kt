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

private val screenEffect by lazy { RuntimeEffect.makeForShader(screenPanelShader) }

@Composable
internal actual fun rememberScreenPanelRenderer(): ScreenPanelRenderer {
    val renderer = remember { DesktopScreenPanelRenderer() }
    DisposableEffect(renderer) { onDispose { renderer.close() } }
    return renderer
}

private class DesktopScreenPanelRenderer : ScreenPanelRenderer {
    private val builder = RuntimeShaderBuilder(screenEffect)
    private val paint = Paint()

    override fun DrawScope.draw(progress: Float, direction: Float, accent: Color, surface: Color) {
        builder.uniform("resolution", size.width, size.height)
        builder.uniform("progress", progress)
        builder.uniform("direction", direction)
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
