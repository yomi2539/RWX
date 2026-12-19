package io.github.rwx.mod.api

import androidx.compose.runtime.Composable

/** Default UI adapter for runtimes without a frontend. */
open class UiAdapter : Ui {
    override fun addInGameMenuItem(menuId: Int?, text: LocalizedText, onClick: (Int) -> Unit): Int = menuId ?: -1
    override fun removeInGameMenuItem(menuId: Int) = Unit
    override fun selectedUnits(): List<UnitRuntimeState> = emptyList()
    override fun registerHud(id: String, order: Int, content: @Composable () -> Unit) = Unit
    override fun unregisterHud(id: String) = Unit
    override fun setNativeHudVisible(visible: Boolean) = Unit
    override fun registerWindow(id: String, title: LocalizedText, content: @Composable (ModWindowContext) -> Unit) = Unit
    override fun openWindow(id: String) = Unit
    override fun closeWindow() = Unit
    override fun refreshWindow() = Unit
    override fun registerSettingsPanel(title: LocalizedText, content: @Composable (ModSettingsContext) -> Unit) = Unit
    override fun unregisterSettingsPanel() = Unit
    override fun showMessage(message: LocalizedText, durationTicks: Int) = Unit
    override fun requestWorldPosition(onSelected: (WorldPosition) -> Unit, onCancelled: () -> Unit): WorldPositionSelection =
        object : WorldPositionSelection {
            override val active: Boolean = false
            override fun cancel() = Unit
        }
}
