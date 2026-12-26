package io.github.rwx.skia

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import io.github.rwx.app.OverlayGameInputSink
import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.input.forwardUnconsumedInputToGame
import io.github.rwx.ui.model.GameInputEvent
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt

@Composable
fun SkiaGameView(
    session: SkiaGameSession,
    modifier: Modifier = Modifier,
    running: Boolean = true,
    inputEnabled: Boolean = true,
    pointerInside: Boolean = true,
) {
    var frameNanos by remember(session) { mutableLongStateOf(0L) }
    val lastDrawNanos = remember(session) { AtomicLong(0L) }
    val input = remember(session) { OverlayGameInputSink(session) }
    val focusRequester = remember(session) { FocusRequester() }
    val density = LocalDensity.current.density
    val acceptsInput = running && inputEnabled && LocalWindowInfo.current.isWindowFocused
    SideEffect {
        session.setInputCoordinateScale(density)
        session.setInputActive(acceptsInput)
        session.setPointerInside(pointerInside)
    }
    val forwardInput = remember(input, focusRequester) {
        { event: GameInputEvent ->
            if (event is GameInputEvent.PointerButton && event.isDown) focusRequester.requestFocus()
            input.handle(event)
        }
    }
    DisposableEffect(session) {
        onDispose { session.setInputActive(false) }
    }
    DisposableEffect(input, acceptsInput) {
        onDispose { input.release() }
    }
    LaunchedEffect(session, running) {
        if (running) {
            Executors.newSingleThreadExecutor { task ->
                Thread(task, "skia-frame-pacer").apply { isDaemon = true }
            }.asCoroutineDispatcher().use { dispatcher ->
                withContext(dispatcher) {
                    val pacer = SkiaFramePacer(FRAME_BUDGET_NANOS)
                    while (isActive) {
                        pacer.awaitNextFrame()
                        withFrameNanos { frameNanos = it }
                    }
                }
            }
        }
    }
    LaunchedEffect(session, acceptsInput) {
        if (acceptsInput) focusRequester.requestFocus()
    }
    Canvas(
        modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .onFocusChanged { if (!it.isFocused) input.release() }
            .focusable()
            .let { if (acceptsInput) it.forwardUnconsumedInputToGame(forwardInput) else it }
    ) {
        val width = size.width.roundToInt()
        val height = size.height.roundToInt()
        val timestamp = frameNanos
        if (width > 0 && height > 0 && timestamp != 0L) {
            val previous = lastDrawNanos.getAndSet(timestamp)
            val deltaSeconds = if (previous == 0L) {
                1f / 60f
            } else {
                ((timestamp - previous) / 1_000_000_000.0).toFloat().coerceIn(0f, 0.25f)
            }
            drawIntoCanvas { canvas ->
                session.renderInto(canvas.skiaCanvas, width, height, deltaSeconds)
            }
        }
    }
}

private const val TARGET_FRAME_RATE = 300
private const val FRAME_BUDGET_NANOS = 1_000_000_000L / TARGET_FRAME_RATE

internal fun acceptsDirectSkiaInput(state: AppUiState?): Boolean =
    acceptsSkiaGameInput(state) && state?.inGameOverlay?.visible != true

internal fun acceptsSkiaGameInput(state: AppUiState?): Boolean =
    state?.flow is AppFlowState.Playing && state.inGameOverlay?.pausesGame != true
