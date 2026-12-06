package io.github.rwx.mod.impl

import com.corrodinggames.rts.game.units.actions.AbstractUnitAction
import io.github.rwx.geometry.PointF
import io.github.rwx.mod.api.EditorSelection
import io.github.rwx.mod.registry.EditorActionRegistry
import kotlin.math.abs

object EditorHooks {
    @JvmStatic
    fun actions() = EditorActionRegistry.all()
    @JvmStatic
    fun isAction(action: AbstractUnitAction) = EditorActionRegistry.contains(action)
    @JvmStatic
    fun isManagedAction(action: AbstractUnitAction) = EditorActionRegistry.isManaged(action)
    @JvmStatic
    fun isAddAction(action: AbstractUnitAction) = EditorActionRegistry.isAdd(action)
    @JvmStatic
    fun isCircleAction(action: AbstractUnitAction) = EditorActionRegistry.isCircle(action)
    @JvmStatic
    fun execute(action: AbstractUnitAction, position: PointF?, cancelled: Boolean): Boolean {
        if (!isManagedAction(action)) return false
        if (!cancelled && position != null) EditorActionRegistry.execute(
            action,
            EditorSelection(position.x, position.y)
        )
        return true
    }

    @JvmStatic
    fun addBounds(action: AbstractUnitAction, left: Float, top: Float, right: Float, bottom: Float) {
        EditorActionRegistry.execute(
            action, EditorSelection(
                (left + right) * 0.5f, (top + bottom) * 0.5f,
                abs(right - left), abs(bottom - top)
            )
        )
    }

    /** Returns true when the action's mod drew its own drag preview. */
    @JvmStatic
    fun drawPreview(action: AbstractUnitAction, left: Float, top: Float, right: Float, bottom: Float): Boolean {
        if (!isAddAction(action)) return false
        return EditorActionRegistry.preview(
            action, EditorSelection(
                (left + right) * 0.5f, (top + bottom) * 0.5f,
                abs(right - left), abs(bottom - top)
            )
        )
    }
}
