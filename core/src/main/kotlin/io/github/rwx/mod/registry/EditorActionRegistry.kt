package io.github.rwx.mod.registry

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.game.units.BaseUnit
import com.corrodinggames.rts.game.units.EditorOrBuilder
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction
import com.corrodinggames.rts.game.units.actions.ActionDisplayType
import com.corrodinggames.rts.game.units.actions.ActionType
import io.github.rwx.mod.api.*
import io.github.rwx.mod.impl.ApiImpl

object EditorActionRegistry : OwnedRegistry {
    private val actions = linkedMapOf<String, HostEditorAction>()
    private val failures = ModFailureLog("Editor action")

    @Synchronized
    fun register(owner: ApiImpl, definition: EditorActionDefinition) {
        require(definition.id.isNotBlank()) { "Editor action id must not be blank" }
        GameModeRegistry.requireOwnedMode(owner, definition.modeId)
        require(definition.id !in actions) { "Editor action already registered: ${definition.id}" }
        actions[definition.id] = HostEditorAction(owner, definition)
    }

    @Synchronized
    override fun unregister(owner: ApiImpl) {
        actions.values.removeIf { it.owner === owner }
    }

    @Synchronized
    fun all(): List<AbstractUnitAction> = actions.values.toList()
    @Synchronized
    fun contains(action: AbstractUnitAction): Boolean = actions.values.any { it === action }
    fun isManaged(action: AbstractUnitAction) = action is HostEditorAction
    fun isAdd(action: AbstractUnitAction) = action is HostEditorAction && contains(action)
            && action.definition.selection != EditorSelectionKind.POINT

    fun isCircle(action: AbstractUnitAction) = isAdd(action)
            && (action as HostEditorAction).definition.selection == EditorSelectionKind.CIRCLE

    fun execute(action: AbstractUnitAction, selection: EditorSelection) {
        if (action is HostEditorAction && contains(action) && EditorOrBuilder.isEditorAvailable()) {
            action.definition.handler.execute(EditorActionContext(action.owner, selection))
        }
    }

    /** Returns true when the action's mod drew its own drag preview. */
    fun preview(action: AbstractUnitAction, selection: EditorSelection): Boolean {
        val host = actions.values.firstOrNull { it === action } ?: return false
        val preview = host.definition.preview ?: return false
        if (!EditorOrBuilder.isEditorAvailable()) return false
        val engine = GameEngine.getInstance() ?: return false
        val graphics = engine.renderGraphicsEngine ?: return false
        val canvas = RenderRegistry.EngineRenderCanvas(graphics)
        canvas.save()
        try {
            failures.runSafelyOncePerId("preview:${host.definition.id}") {
                preview.draw(
                    EditorPreviewContext(
                        host.owner,
                        selection,
                        RenderRegistry.gameModeRenderContext(engine),
                    ),
                    canvas,
                )
            }
        } finally {
            canvas.finish()
        }
        return true
    }

    private class HostEditorAction(val owner: ApiImpl, val definition: EditorActionDefinition) :
        AbstractUnitAction(definition.id) {
        override fun getDisplayName(): String = definition.displayName.resolve()
        override fun getDescription(): String = definition.description.resolve()
        override fun shouldShowDisplayText() = false
        override fun getCostAmount() = 0
        override fun getActiveCount(unit: BaseUnit?, queued: Boolean) = -1
        override fun getUnitType() = null
        override fun getActionType() = ActionType.targetGround
        override fun getActionDisplayType() = ActionDisplayType.action
        override fun isHighPriority() = false
        override fun canAfford(unit: BaseUnit?, queued: Boolean) = contains(this) && EditorOrBuilder.isEditorAvailable()
        override fun alwaysShowsTooltip() = true
    }
}
