package io.github.rwx.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.github.rwx.ui.LocalColorScheme
import kotlin.math.pow

/** Reveal a fully measured panel through a slit, keeping its text and controls at their normal size. */
@Composable
internal fun DialogReveal(
    visibility: MutableTransitionState<Boolean>,
    enableAnimations: Boolean,
    content: @Composable () -> Unit,
) {
    val palette = LocalColorScheme.current.palette
    val panels = rememberDialogPanelRenderer()
    AnimatedVisibility(visibility, enter = EnterTransition.None, exit = ExitTransition.None) {
        val phase by transition.animateFloat(
            transitionSpec = {
                when {
                    !enableAnimations -> snap()
                    targetState == EnterExitState.Visible -> tween(440, easing = LinearEasing)
                    else -> tween(320, easing = LinearEasing)
                }
            },
            label = "dialog-reveal",
        ) { if (it == EnterExitState.Visible) 1f else 0f }
        Box(Modifier.testTag("dialog-reveal").pointerInput(visibility.targetState) {
            if (!visibility.targetState) awaitPointerEventScope {
                while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }.drawWithContent {
            val sweep = ((phase - 0.12f) / 0.78f).coerceIn(0f, 1f)
            val fraction = 1f - (1f - sweep).pow(3)
            if (fraction >= 1f) {
                drawContent()
            } else {
                val halfHeight = (size.height * fraction / 2f).coerceAtLeast(0.5.dp.toPx())
                val top = (size.height / 2f - halfHeight).coerceAtLeast(0f)
                val bottom = (size.height / 2f + halfHeight).coerceAtMost(size.height)
                clipRect(top = top, bottom = bottom) { this@drawWithContent.drawContent() }
            }
            if (enableAnimations && phase < 1f) with(panels) {
                draw(fraction, phase.coerceIn(0f, 1f), palette.primary, palette.surfaceSunken)
            }
        }) { content() }
    }
}
