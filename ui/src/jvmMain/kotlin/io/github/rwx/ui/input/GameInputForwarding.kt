package io.github.rwx.ui.input

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.awtEventOrNull
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.nativeKeyLocation
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isTertiaryPressed
import io.github.rwx.ui.model.GameInputEvent
import io.github.rwx.ui.model.GamePointerButton


fun Modifier.forwardUnconsumedInputToGame(onGameInput: (GameInputEvent) -> Unit): Modifier = this
    .pointerInput(onGameInput) {
        val scale = density
        val input = DesktopGamePointerInput(onGameInput)
        try {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    val change = event.changes.lastOrNull() ?: continue
                    input.handle(event, change.position.x / scale, change.position.y / scale, change.isConsumed)
                }
            }
        } finally {
            input.release()
        }
    }
    .onKeyEvent { event ->
        val isDown = when (event.type) {
            KeyEventType.KeyDown -> true
            KeyEventType.KeyUp -> false
            else -> return@onKeyEvent false
        }
        val code = DesktopKeyCodeMapping.gameKeyCode(event) ?: return@onKeyEvent false
        onGameInput(GameInputEvent.Key(code, isDown))
        true
    }

@OptIn(ExperimentalComposeUiApi::class)
internal class DesktopGamePointerInput(private val onGameInput: (GameInputEvent) -> Unit) {
    private val pressed = linkedMapOf<PointerButton, GamePointerButton>()
    private var previousButtons = PointerButtons()

    fun handle(event: PointerEvent, x: Float, y: Float, consumed: Boolean = false) {
        when (event.type) {
            PointerEventType.Press -> if (!consumed) {
                val button = event.button ?: supportedButtons.firstOrNull {
                    event.buttons.isPressed(it) && !previousButtons.isPressed(it)
                }
                val gameButton = if (button == PointerButton.Primary &&
                    event.buttons.isSecondaryPressed && !event.buttons.isPrimaryPressed
                ) GamePointerButton.Right else button?.toGameButton()
                if (button != null && gameButton != null && button !in pressed) {
                    pressed[button] = gameButton
                    onGameInput(GameInputEvent.PointerButton(x, y, gameButton, true))
                }
            }
            PointerEventType.Release -> {
                val button = event.button
                if (button != null) releaseButton(button, x, y)
                else releaseMissingButtons(event.buttons, x, y)
            }
            PointerEventType.Move, PointerEventType.Enter -> {
                // Synthetic moves may carry an old snapshot; only native moves prove a release was lost.
                if (event.awtEventOrNull != null) releaseMissingButtons(event.buttons, x, y)
                if (!consumed) onGameInput(GameInputEvent.PointerMove(x, y))
            }
            PointerEventType.Exit -> release()
            PointerEventType.Scroll -> if (!consumed) {
                // Compose reports wheel-down as a positive delta; the game counts notches upward.
                event.changes.lastOrNull()?.scrollDelta?.y?.takeIf { it != 0f }
                    ?.let { onGameInput(GameInputEvent.Scroll(-it)) }
            }
            else -> Unit
        }
        previousButtons = event.buttons
    }

    fun release() {
        pressed.clear()
        previousButtons = PointerButtons()
        onGameInput(GameInputEvent.ReleaseAll)
    }

    private fun releaseMissingButtons(buttons: PointerButtons, x: Float, y: Float) {
        pressed.keys.toList().forEach { button ->
            val mapped = pressed[button]
            if (!buttons.isPressed(button) && !buttons.isPressed(mapped)) releaseButton(button, x, y)
        }
    }

    private fun releaseButton(button: PointerButton, x: Float, y: Float) {
        pressed.remove(button)?.let { onGameInput(GameInputEvent.PointerButton(x, y, it, false)) }
    }

    private companion object {
        val supportedButtons = listOf(PointerButton.Primary, PointerButton.Secondary, PointerButton.Tertiary)
    }
}

private fun PointerButtons.isPressed(button: PointerButton): Boolean = isPressed(button.toGameButton())

private fun PointerButtons.isPressed(button: GamePointerButton?): Boolean = when (button) {
    GamePointerButton.Left -> isPrimaryPressed
    GamePointerButton.Right -> isSecondaryPressed
    GamePointerButton.Middle -> isTertiaryPressed
    null -> false
}

private fun PointerButton.toGameButton(): GamePointerButton? = when (this) {
    PointerButton.Primary -> GamePointerButton.Left
    PointerButton.Secondary -> GamePointerButton.Right
    PointerButton.Tertiary -> GamePointerButton.Middle
    else -> null
}

/** Game hotkeys include the modifier keys themselves, which key bindings deliberately ignore. */
internal fun DesktopKeyCodeMapping.gameKeyCode(event: KeyEvent): Int? =
    gameKeyCode(event.key.nativeKeyCode, event.key.nativeKeyLocation)
