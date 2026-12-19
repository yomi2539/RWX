package io.github.rwx.mod.registry

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope
import com.corrodinggames.rts.gameFramework.GameEngine
import io.github.rwx.mod.api.FormDefinition
import io.github.rwx.mod.api.LocalizedText
import io.github.rwx.mod.api.Ui
import io.github.rwx.mod.api.UiAdapter
import io.github.rwx.mod.impl.ApiImpl
import io.github.rwx.session.SessionEventQueue

data class ModMenuItem(val menuId: Int, val label: String)

/** Implemented by an optional frontend; engine code never stores rendering content. */
interface ModFrontend {
    fun createUi(owner: ApiImpl): Ui
    fun getInGameMenuItems(): List<ModMenuItem>
    fun handleInGameMenuSelection(menuId: Int): Boolean
    fun isNativeHudVisible(): Boolean
    fun hasSettingsPanel(modId: String): Boolean
    fun clear()
    fun unregister(owner: ApiImpl)
}

object ModFrontendBridge : OwnedRegistry {
    @Volatile private var frontend: ModFrontend? = null

    fun install(frontend: ModFrontend?) {
        this.frontend = frontend
    }

    fun createUi(owner: ApiImpl): Ui = frontend?.createUi(owner) ?: RuntimeModUi(owner)

    @JvmStatic fun getInGameMenuItems(): List<ModMenuItem> = frontend?.getInGameMenuItems().orEmpty()
    @JvmStatic fun handleInGameMenuSelection(menuId: Int): Boolean = frontend?.handleInGameMenuSelection(menuId) == true
    @JvmStatic fun isNativeHudVisible(): Boolean = frontend?.isNativeHudVisible() ?: true
    fun hasSettingsPanel(modId: String): Boolean = frontend?.hasSettingsPanel(modId) == true
    @JvmStatic fun clear() { frontend?.clear() }
    override fun unregister(owner: ApiImpl) { frontend?.unregister(owner) }
}

private class RuntimeModUi(private val api: ApiImpl) : UiAdapter() {
    override fun selectedUnits() = api.selectedUnits()

    override fun showMessage(message: LocalizedText, durationTicks: Int) {
        GameEngine.getInstance()?.alert(message.literal ?: message.key ?: VariableScope.nullOrMissingString)
    }

    override fun showGameMessage(message: LocalizedText, priority: Boolean, durationTicks: Int) {
        val gameUi = GameEngine.getInstance()?.gameUI ?: return
        val text = message.resolve()
        if (priority) gameUi.showMediumPriorityMessage(text)
        gameUi.warLogDisplay?.logMessage(text, durationTicks * 1000 / 60)
    }

    override fun showForm(definition: FormDefinition, onSubmit: (Map<String, String>) -> Unit) {
        require(definition.fields.map { it.id }.distinct().size == definition.fields.size) { "Form field ids must be unique" }
        val submit = api.commandHandler(onSubmit)
        SessionEventQueue.requestFormDialog(
            definition.title.resolve(), definition.message.resolve(),
            definition.fields.map { it.id }.toTypedArray(), definition.fields.map { it.label.resolve() }.toTypedArray(),
            definition.fields.map { it.value }.toTypedArray(), definition.fields.map { it.hint }.toTypedArray(),
            definition.confirmText.resolve(), definition.cancelText.resolve(),
        ) { values -> submit(values) }
    }
}
