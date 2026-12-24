package io.github.rwx.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipPath
import io.github.rwx.ui.LocalColorScheme

/** Read the sweep during drawing so animation frames do not recompose the page. */
@Composable
internal fun Modifier.screenPanelReveal(
    progress: () -> Float,
    direction: Float,
    entering: Boolean,
): Modifier {
    val panels = rememberScreenPanelRenderer()
    val palette = LocalColorScheme.current.palette
    return drawWithContent {
        val phase = progress().coerceIn(0f, 1f)
        when {
            (entering && phase == 1f) || (!entering && phase == 0f) -> drawContent()
            (entering && phase == 0f) || (!entering && phase == 1f) -> Unit
            else -> clipPath(screenPanelPath(size, density, phase, direction, entering)) {
                this@drawWithContent.drawContent()
                with(panels) { draw(phase, direction, palette.primary, palette.surfaceSunken) }
            }
        }
    }
}
