package io.github.rwx.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope

internal interface ScreenPanelRenderer {
    fun DrawScope.draw(progress: Float, direction: Float, accent: Color, surface: Color)
}

@Composable
internal expect fun rememberScreenPanelRenderer(): ScreenPanelRenderer

internal fun screenPanelBandCount(height: Float, density: Float): Int =
    (height / (120f * density)).toInt().coerceIn(4, 8)

internal fun screenPanelFront(width: Float, density: Float, progress: Float, index: Int, count: Int): Float {
    val travel = ((progress - index * 0.023f) / (1f - (count - 1) * 0.023f)).coerceIn(0f, 1f)
    val eased = travel * travel * (3f - 2f * travel)
    return -16f * density + eased * (width + 32f * density)
}

internal fun screenPanelPath(size: Size, density: Float, progress: Float, direction: Float, entering: Boolean): Path {
    val count = screenPanelBandCount(size.height, density)
    val height = size.height / count
    val corner = minOf(7f * density, height * 0.4f)
    fun x(value: Float) = if (direction > 0f) value else size.width - value
    val side = x(if (entering) 0f else size.width)
    return Path().apply {
        repeat(count) { index ->
            val top = height * index
            val bottom = height * (index + 1)
            val front = screenPanelFront(size.width, density, progress, index, count)
            moveTo(side, top)
            lineTo(x(front - corner), top)
            lineTo(x(front), top + corner)
            lineTo(x(front), bottom)
            lineTo(side, bottom)
            close()
        }
    }
}

internal const val screenPanelShader = """
    uniform float2 resolution;
    uniform float progress;
    uniform float direction;
    uniform float density;
    uniform float3 accent;
    uniform float3 surface;

    half4 main(float2 position) {
        float2 p = position / density;
        float2 bounds = resolution / density;
        p.x = mix(bounds.x - p.x, p.x, step(0.0, direction));
        float count = clamp(floor(bounds.y / 120.0), 4.0, 8.0);
        float bandHeight = bounds.y / count;
        float index = clamp(floor(p.y / max(bandHeight, 1.0)), 0.0, count - 1.0);
        float localY = p.y - index * bandHeight;
        float travel = clamp((progress - index * 0.023) / (1.0 - (count - 1.0) * 0.023), 0.0, 1.0);
        float eased = travel * travel * (3.0 - 2.0 * travel);
        float front = -16.0 + eased * (bounds.x + 32.0);
        float corner = min(7.0, bandHeight * 0.4);
        float edge = front - max(corner - localY, 0.0);
        float d = p.x - edge;
        float strength = smoothstep(0.02, 0.12, progress) * (1.0 - smoothstep(0.82, 1.0, progress));
        float border = 1.0 - smoothstep(0.45, 1.1, abs(d));
        float carriage = step(-8.0, d) * (1.0 - step(0.0, d));
        float hatch = (1.0 - smoothstep(0.8, 1.4, abs(mod(p.x + p.y, 8.0) - 4.0))) * carriage;
        float marker = (1.0 - smoothstep(0.65, 1.25, abs(localY - bandHeight * 0.5)))
            * step(-17.0, d) * (1.0 - step(5.0, d));
        float bracket = step(-17.0, d) * (1.0 - step(-15.0, d))
            * (1.0 - step(5.0, abs(localY - bandHeight * 0.5)));
        float behind = 1.0 - smoothstep(-2.0, 1.0, d);
        float wake = (1.0 - smoothstep(0.0, 220.0, abs(d))) * behind;
        float gridX = 1.0 - smoothstep(0.25, 0.85, abs(mod(p.x, 40.0) - 20.0));
        float gridY = 1.0 - smoothstep(0.25, 0.85, abs(mod(p.y, 40.0) - 20.0));
        float seam = 1.0 - smoothstep(0.2, 0.9, min(localY, bandHeight - localY));
        float ink = clamp(border * 0.48 + marker * 0.75 + bracket * 0.7 + hatch * 0.13
            + wake * (max(gridX, gridY) * 0.07 + seam * 0.13), 0.0, 1.0);
        float alpha = clamp((carriage * 0.42 + ink) * strength, 0.0, 1.0);
        float3 color = mix(surface, accent, ink / max(carriage * 0.42 + ink, 0.001));
        return half4(color * alpha, alpha);
    }
""".trimIndent()
