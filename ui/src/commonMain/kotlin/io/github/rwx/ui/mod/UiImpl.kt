package io.github.rwx.ui.mod

import androidx.compose.runtime.Composable
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope
import com.corrodinggames.rts.gameFramework.GameEngine
import io.github.rwx.mod.api.*
import io.github.rwx.mod.impl.ApiImpl
import io.github.rwx.session.SessionEventQueue
import io.github.rwx.ui.toUiPalette

internal class UiImpl(private val api: ApiImpl) : Ui {
    override fun registerStyle(style: UiStyleDefinition) = UiRegistry.registerStyle(api, style)
    override fun unregisterStyle(id: String) = UiRegistry.unregisterStyle(api, id)
    override fun registerColorScheme(scheme: UiColorSchemeDefinition) = UiRegistry.registerColorScheme(api, scheme)
    override fun unregisterColorScheme(id: String) = UiRegistry.unregisterColorScheme(api, id)
    override fun colorSchemes(): List<UiColorSchemeDefinition> = io.github.rwx.ui.ColorSchemeRegistry.schemes.map {
        UiColorSchemeDefinition(it.id.value, LocalizedText.literal(it.displayName), it.palette.toUiPalette())
    }
    override fun addInGameMenuItem(menuId: Int?, text: LocalizedText, onClick: (Int) -> Unit): Int =
        UiRegistry.addInGameMenuItem(api, menuId, text, onClick)

    override fun removeInGameMenuItem(menuId: Int) {
        UiRegistry.removeInGameMenuItem(menuId)
    }

    override fun selectedUnits(): List<UnitRuntimeState> = api.selectedUnits()

    override fun registerHud(id: String, order: Int, content: @Composable () -> Unit) {
        UiRegistry.registerHud(api, id, order, content)
    }

    override fun unregisterHud(id: String) {
        UiRegistry.unregisterHud(api, id)
    }

    override fun setNativeHudVisible(visible: Boolean) {
        UiRegistry.setNativeHudVisible(api, visible)
    }

    override fun registerWindow(
        id: String,
        title: LocalizedText,
        content: @Composable (ModWindowContext) -> Unit,
    ) {
        UiRegistry.registerWindow(api, id, title, content)
    }

    override fun openWindow(id: String) {
        UiRegistry.openWindow(id)
    }

    override fun closeWindow() {
        UiRegistry.closeWindow()
    }

    override fun refreshWindow() {
        UiRegistry.refreshWindow()
    }

    override fun registerSettingsPanel(
        title: LocalizedText,
        content: @Composable (context: ModSettingsContext) -> Unit
    ) {
        UiRegistry.registerSettingsPanel(api, title, content)
    }

    override fun unregisterSettingsPanel() {
        UiRegistry.unregisterSettingsPanel(api)
    }

    override fun showMessage(message: LocalizedText, durationTicks: Int) {
        GameEngine.getInstance().alert(message.literal ?: message.key ?: VariableScope.nullOrMissingString)
    }

    override fun showGameMessage(message: LocalizedText, priority: Boolean, durationTicks: Int) {
        val ui = GameEngine.getInstance()?.gameUI ?: return
        val text = message.resolve()
        if (priority) ui.showMediumPriorityMessage(text)
        ui.warLogDisplay?.logMessage(text, durationTicks * 1000 / 60)
    }

    override fun showForm(definition: FormDefinition, onSubmit: (Map<String, String>) -> Unit) {
        require(definition.fields.map { it.id }
            .distinct().size == definition.fields.size) { "Form field ids must be unique" }
        val submit = api.commandHandler(onSubmit)
        SessionEventQueue.requestFormDialog(
            definition.title.resolve(), definition.message.resolve(),
            definition.fields.map { it.id }.toTypedArray(), definition.fields.map { it.label.resolve() }.toTypedArray(),
            definition.fields.map { it.value }.toTypedArray(), definition.fields.map { it.hint }.toTypedArray(),
            definition.confirmText.resolve(), definition.cancelText.resolve(),
        ) { values ->
            submit(values)
        }
    }

    override fun requestWorldPosition(
        onSelected: (WorldPosition) -> Unit,
        onCancelled: () -> Unit,
    ): WorldPositionSelection = UiRegistry.requestWorldPosition(api, onSelected, onCancelled)
}
