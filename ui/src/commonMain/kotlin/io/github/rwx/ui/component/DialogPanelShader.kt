package io.github.rwx.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

internal interface DialogPanelRenderer {
    fun DrawScope.draw(aperture: Float, phase: Float, accent: Color, surface: Color)
}

@Composable
internal expect fun rememberDialogPanelRenderer(): DialogPanelRenderer

/** Shared panel ink for desktop and Android; only the modal aperture moves these registration marks. */
internal const val dialogPanelShader = """
    uniform float2 resolution;
    uniform float aperture;
    uniform float phase;
    uniform float density;
    uniform float3 accent;
    uniform float3 surface;

    half4 main(float2 position) {
        float2 p = position / density;
        float2 bounds = resolution / density;
        float2 q = p - bounds * 0.5;
        float front = max(0.5, aperture * bounds.y * 0.5);
        float d = abs(q.y) - front;
        float strength = 1.0 - smoothstep(0.84, 1.0, phase);
        float edge = 1.0 - smoothstep(0.35, 1.0, abs(d));
        float carriage = step(-5.0, d) * (1.0 - step(0.0, d));
        float tick = (1.0 - smoothstep(0.5, 1.1, abs(mod(p.x, 32.0) - 16.0)))
            * step(0.0, d) * (1.0 - step(3.0, d));
        float endX = min(p.x, bounds.x - p.x);
        float bracket = (1.0 - smoothstep(0.6, 1.3, abs(endX - 8.0)))
            * step(-5.0, d) * (1.0 - step(7.0, d));
        float cap = step(8.0, endX) * (1.0 - step(22.0, endX))
            * (1.0 - smoothstep(0.35, 1.0, abs(d - 6.0)));
        float inside = 1.0 - smoothstep(-2.0, 0.0, d);
        float nearEdge = 1.0 - smoothstep(0.0, 64.0, abs(d));
        float gridX = 1.0 - smoothstep(0.25, 0.9, abs(mod(p.x, 32.0) - 16.0));
        float gridY = 1.0 - smoothstep(0.25, 0.9, abs(mod(p.y, 32.0) - 16.0));
        float ink = clamp(edge * 0.42 + tick * 0.3 + bracket * 0.7 + cap * 0.65
            + max(gridX, gridY) * inside * nearEdge * 0.06, 0.0, 1.0);
        float alpha = clamp((carriage * 0.28 + ink) * strength, 0.0, 1.0);
        float3 color = mix(surface, accent, ink / max(carriage * 0.28 + ink, 0.001));
        return half4(color * alpha, alpha);
    }
""".trimIndent()
