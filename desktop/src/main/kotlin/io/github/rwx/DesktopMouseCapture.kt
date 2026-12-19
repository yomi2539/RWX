package io.github.rwx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.corrodinggames.rts.gameFramework.GameEngine
import java.awt.AWTEvent
import java.awt.Component
import java.awt.Cursor
import java.awt.KeyboardFocusManager
import java.awt.MouseInfo
import java.awt.Point
import java.awt.Robot
import java.awt.Toolkit
import java.awt.event.AWTEventListener
import java.awt.event.MouseEvent
import java.awt.image.BufferedImage
import javax.swing.SwingUtilities
import javax.swing.Timer

/** AWT counterpart of the original game's relative mouse input and virtual cursor. */
internal class DesktopMouseCapture(
    private val target: Component,
    private val canCapture: () -> Boolean,
) : AutoCloseable {
    var isCaptured by mutableStateOf(false)
        private set
    @Volatile
    private var requested = true
    private var robot: Robot? = null
    private var robotDevice: java.awt.GraphicsDevice? = null
    private var failed = false
    private var normalCursor = target.cursor
    private var nativePosition = Point()
    @Volatile
    private var virtualPosition = Point()
    private var warpTarget: Point? = null
    private var warpStartedNanos = 0L
    private var warpEventTime = 0L

    val hiddenCursor: Cursor by lazy {
        Toolkit.getDefaultToolkit().createCustomCursor(
            BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), Point(), "game-capture",
        )
    }

    private val listener = AWTEventListener { event ->
        if (event is MouseEvent && owns(event.component)) processMouseEvent(event)
    }
    private val timer = Timer(16) { updateCapture() }

    init {
        check(SwingUtilities.isEventDispatchThread())
        Toolkit.getDefaultToolkit().addAWTEventListener(
            listener, AWTEvent.MOUSE_EVENT_MASK or AWTEvent.MOUSE_MOTION_EVENT_MASK or AWTEvent.MOUSE_WHEEL_EVENT_MASK,
        )
        timer.start()
    }

    fun setRequested(value: Boolean) { requested = value }

    fun setCursor(cursor: Cursor) {
        normalCursor = cursor
        target.cursor = if (isCaptured) hiddenCursor else cursor
    }

    fun position(): Point = Point(virtualPosition)

    private fun owns(component: Component?): Boolean = component != null &&
        (component === target || SwingUtilities.isDescendingFrom(component, target))

    private fun updateCapture() {
        val focused = owns(KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner)
        val active = requested && !failed && target.isShowing && focused && canCapture()
        if (active && !isCaptured) {
            val pointer = MouseInfo.getPointerInfo()?.location ?: return
            val origin = target.locationOnScreen
            val local = Point(pointer.x - origin.x, pointer.y - origin.y)
            if (local.x !in 0 until target.width || local.y !in 0 until target.height) return
            try {
                ensureRobot()
                virtualPosition = local
                nativePosition = local
                target.cursor = hiddenCursor
                isCaptured = true
                GameEngine.isMouseCaptured = true
                recenter()
            } catch (error: Exception) {
                failCapture(error)
            }
        } else if (!active && isCaptured) {
            releaseCapture(restorePosition = target.isShowing && SwingUtilities.getWindowAncestor(target)?.isFocused == true)
        }
        if (isCaptured) {
            virtualPosition = clampCapturedPointer(virtualPosition, target.width, target.height)
            try {
                ensureRobot()
                recenter()
            } catch (error: Exception) {
                failCapture(error)
            }
        }
    }

    private fun ensureRobot() {
        val device = target.graphicsConfiguration.device
        if (robot == null || robotDevice !== device) {
            robot = Robot(device)
            robotDevice = device
            warpTarget = null
        }
    }

    private fun processMouseEvent(event: MouseEvent) {
        if (!isCaptured) return
        val local = SwingUtilities.convertPoint(event.component, event.point, target)
        if (event.id == MouseEvent.MOUSE_EXITED &&
            (local.x !in 0 until target.width || local.y !in 0 until target.height)
        ) {
            releaseCapture(restorePosition = false)
            return
        }
        if (event.id == MouseEvent.MOUSE_MOVED || event.id == MouseEvent.MOUSE_DRAGGED) {
            val pending = warpTarget
            // AWT can coalesce the recenter event with the user's next move. In
            // that case only the movement from the warp target is real input.
            if (pending != null && (local == pending ||
                    (event.`when` >= warpEventTime && local.distanceSq(pending) < local.distanceSq(nativePosition)))) {
                nativePosition = pending
                warpTarget = null
            }
            virtualPosition = clampCapturedPointer(
                Point(virtualPosition.x + local.x - nativePosition.x, virtualPosition.y + local.y - nativePosition.y),
                target.width, target.height,
            )
            nativePosition = local
        }
        val translated = SwingUtilities.convertPoint(target, virtualPosition, event.component)
        event.translatePoint(translated.x - event.x, translated.y - event.y)
    }

    private fun recenter() {
        // Never latch capture forever if the platform drops the warp event.
        val now = System.nanoTime()
        if (warpTarget != null && now - warpStartedNanos < WARP_RETRY_NANOS) return
        warpTarget = null
        val center = Point(target.width / 2, target.height / 2)
        if (nativePosition == center) return
        val origin = target.locationOnScreen
        warpTarget = center
        warpStartedNanos = now
        warpEventTime = System.currentTimeMillis()
        robot?.mouseMove(origin.x + center.x, origin.y + center.y)
    }

    private fun releaseCapture(restorePosition: Boolean) {
        isCaptured = false
        GameEngine.isMouseCaptured = false
        warpTarget = null
        target.cursor = normalCursor
        if (restorePosition) {
            val origin = target.locationOnScreen
            val position = clampCapturedPointer(virtualPosition, target.width, target.height)
            robot?.mouseMove(origin.x + position.x, origin.y + position.y)
        }
    }

    private fun failCapture(error: Exception) {
        failed = true
        if (isCaptured) releaseCapture(restorePosition = false)
        logger.warn(error) { "Unable to capture the desktop mouse" }
    }

    override fun close() {
        check(SwingUtilities.isEventDispatchThread())
        timer.stop()
        Toolkit.getDefaultToolkit().removeAWTEventListener(listener)
        if (isCaptured) releaseCapture(restorePosition = false)
    }
}

private const val WARP_RETRY_NANOS = 100_000_000L

internal fun clampCapturedPointer(point: Point, width: Int, height: Int): Point = Point(
    point.x.coerceIn(0, (width - 1).coerceAtLeast(0)),
    point.y.coerceIn(0, (height - 1).coerceAtLeast(0)),
)
