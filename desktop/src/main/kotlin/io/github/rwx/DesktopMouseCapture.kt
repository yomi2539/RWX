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
import java.awt.event.WindowEvent
import javax.swing.SwingUtilities
import javax.swing.Timer

internal class DesktopMouseCapture(
    private val target: Component,
    private val canCapture: () -> Boolean,
) : AutoCloseable {
    var isCaptured by mutableStateOf(false)
        private set
    var isPointerInside by mutableStateOf(false)
        private set
    @Volatile
    private var requested = true
    private var robot: Robot? = null
    private var robotDevice: java.awt.GraphicsDevice? = null
    private var failed = false

    private val listener = AWTEventListener { event ->
        if (event is MouseEvent && owns(event.component)) processMouseEvent(event)
        if (event is WindowEvent && event.window === SwingUtilities.getWindowAncestor(target)) {
            when (event.id) {
                WindowEvent.WINDOW_LOST_FOCUS, WindowEvent.WINDOW_DEACTIVATED -> {
                    isPointerInside = false
                    releaseCapture()
                }
                WindowEvent.WINDOW_GAINED_FOCUS -> updateCapture()
            }
        }
    }
    private val timer = Timer(16) { updateCapture() }

    init {
        check(SwingUtilities.isEventDispatchThread())
        Toolkit.getDefaultToolkit().addAWTEventListener(
            listener, AWTEvent.MOUSE_EVENT_MASK or AWTEvent.MOUSE_MOTION_EVENT_MASK or AWTEvent.MOUSE_WHEEL_EVENT_MASK or
                AWTEvent.WINDOW_FOCUS_EVENT_MASK or AWTEvent.WINDOW_EVENT_MASK,
        )
        timer.start()
    }

    fun setRequested(value: Boolean) { requested = value }

    fun setCursor(cursor: Cursor) { target.cursor = cursor }

    private fun owns(component: Component?): Boolean = component != null &&
        (component === target || SwingUtilities.isDescendingFrom(component, target))

    private fun updateCapture() {
        val focused = owns(KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner)
        if (!requested || failed || !target.isShowing || !focused || !canCapture()) {
            releaseCapture()
            return
        }
        val pointer = MouseInfo.getPointerInfo()?.location ?: return
        val origin = target.locationOnScreen
        val local = Point(pointer.x - origin.x, pointer.y - origin.y)
        isPointerInside = contains(local)
        if (!isCaptured && !isPointerInside) return
        isCaptured = true
        GameEngine.isMouseCaptured = true
        constrainPointer(local, origin)
    }

    private fun processMouseEvent(event: MouseEvent) {
        val local = SwingUtilities.convertPoint(event.component, event.point, target)
        isPointerInside = contains(local)
        if (!isCaptured) return
        if (!requested || !canCapture() || SwingUtilities.getWindowAncestor(target)?.isFocused != true) {
            releaseCapture()
            return
        }
        if (!contains(local)) {
            val clamped = clampCapturedPointer(local, target.width, target.height)
            val translated = SwingUtilities.convertPoint(target, clamped, event.component)
            event.translatePoint(translated.x - event.x, translated.y - event.y)
            constrainPointer(local, target.locationOnScreen)
        }
    }

    private fun contains(point: Point): Boolean = point.x in 0 until target.width && point.y in 0 until target.height

    private fun constrainPointer(local: Point, origin: Point) {
        val clamped = clampCapturedPointer(local, target.width, target.height)
        if (clamped == local) return
        try {
            val device = target.graphicsConfiguration.device
            if (robot == null || robotDevice !== device) {
                robot = Robot(device)
                robotDevice = device
            }
            robot?.mouseMove(origin.x + clamped.x, origin.y + clamped.y)
            isPointerInside = true
        } catch (error: Exception) {
            failed = true
            releaseCapture()
            logger.warn(error) { "Unable to confine the desktop mouse" }
        }
    }

    private fun releaseCapture() {
        if (!isCaptured) return
        isCaptured = false
        GameEngine.isMouseCaptured = false
    }

    override fun close() {
        check(SwingUtilities.isEventDispatchThread())
        timer.stop()
        Toolkit.getDefaultToolkit().removeAWTEventListener(listener)
        releaseCapture()
    }
}

internal fun clampCapturedPointer(point: Point, width: Int, height: Int): Point = Point(
    point.x.coerceIn(0, (width - 1).coerceAtLeast(0)),
    point.y.coerceIn(0, (height - 1).coerceAtLeast(0)),
)
