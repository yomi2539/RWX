package io.github.rwx.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.SettingsEngine
import io.github.rwx.PlatformBridge
import io.github.rwx.ui.data.*
import io.github.rwx.ui.model.*
import io.github.rwx.ui.settings.GameSettingsRepository
import io.github.rwx.ui.settings.KeyBindingEditor
import kotlinx.coroutines.launch
import com.corrodinggames.rts.gameFramework.InputController as LegacyInputController

class SettingsViewModel(
    val model: SettingsModel = SettingsModel(),
    private val onAction: (SettingsAction) -> Unit = {},
) : StateViewModel<SettingsPageState>(SettingsPageState(SettingsPage.Display, emptyList())) {
    private val catalog = SettingsCatalog(model)
    private var settingsRepository: GameSettingsRepository? = null
    private var platformBridge: PlatformBridge? = null
    private var isCurrent: () -> Boolean = { true }

    fun configure(repository: GameSettingsRepository, bridge: PlatformBridge?, isCurrent: () -> Boolean = { true }) {
        settingsRepository = repository
        platformBridge = bridge
        this.isCurrent = isCurrent
        refreshState()
    }

    private var currentPageIndex: Int = 0
    private var active = false
    private val fallbackInputController: LegacyInputController by lazy {
        LegacyInputController().also { controller ->
            controller.initDefaultBindings()
            SettingsEngine.getInstance().loadKeyBindingsInto(controller)
        }
    }
    val keyBindingEditor = KeyBindingEditor(
        controllerProvider = { GameEngine.getInstance()?.inputController ?: fallbackInputController },
        persist = { controller ->
            SettingsEngine.getInstance().saveKeyBindingsFromInputController(controller)
            dispatch(SettingsAction.ApplyChanges)
        },
    )

    fun pageContent(): SettingsPageContent = catalog.pageAt(currentPageIndex)

    fun refreshState(): SettingsPageState {
        val page = pageContent().snapshot()
        val next =
            if (page.page == SettingsPage.KeyBindings) page.copy(keyBindings = keyBindingEditor.snapshot()) else page
        publish(next)
        return next
    }

    fun setActive(active: Boolean) {
        this.active = active
        keyBindingEditor.setEnabled(
            active && currentPageIndex == SettingsPage.KeyBindings.ordinal &&
                    SettingsPage.KeyBindings in visibleSettingsPages()
        )
        refreshState()
    }

    fun dispatch(action: SettingsAction) {
        if (action == SettingsAction.Back) keyBindingEditor.cancelCapture()
        if (!cleared) onAction(action)
        refreshState()
    }

    fun showPage(page: SettingsPage) {
        if (currentPageIndex != page.ordinal) keyBindingEditor.cancelCapture()
        currentPageIndex = page.ordinal
        setActive(active)
    }

    fun dispatchUi(action: SettingsUiAction) {
        if (cleared) return
        if (action is SettingsUiAction.CancelKeyCapture) {
            keyBindingEditor.cancelCapture(action.requestId)
            refreshState()
            return
        }
        when (action) {
            is SettingsUiAction.SelectUiStyle -> {
                val page = pageContent()
                if (page.page == SettingsPage.Theme &&
                    page.items.filterIsInstance<SettingsPageItem.UiStyleSelector>().any { it.id == action.id }
                ) {
                    model.selectedUiStyleId.value = action.id
                    dispatch(SettingsAction.ApplyChanges)
                }
            }

            is SettingsUiAction.SelectPage -> {
                if (action.page in visibleSettingsPages()) showPage(action.page)
            }

            is SettingsUiAction.SelectColorScheme -> {
                val page = pageContent()
                if (page.page == SettingsPage.Theme &&
                    page.items.filterIsInstance<SettingsPageItem.ColorSchemeSelector>().any { it.id == action.id }
                ) {
                    model.selectedColorSchemeId.value = action.id
                    dispatch(SettingsAction.ApplyChanges)
                }
            }

            is SettingsUiAction.BeginKeyCapture -> keyBindingEditor.beginCapture(action.capture)
            is SettingsUiAction.CaptureKey -> keyBindingEditor.captureKey(
                action.requestId,
                action.keyCode,
                action.modifiers
            )

            is SettingsUiAction.ClearKeyBinding -> keyBindingEditor.clear(action.target)
            is SettingsUiAction.SelectRenderBackend -> {
                (val page, val items) = pageContent()
                if (page == SettingsPage.Display &&
                    items.filterIsInstance<SettingsPageItem.RenderBackend>().isNotEmpty()
                ) {
                    val normalized = if (action.backendId.lowercase() == "skia") "skia" else "slick"
                    model.desktopRenderBackend.value = normalized
                    dispatch(SettingsAction.ApplyChanges)
                }
            }

            is SettingsUiAction.SelectStorage -> {
                (val page1 = page, val items) = pageContent()
                if (page1 == SettingsPage.Display &&
                    items.filterIsInstance<SettingsPageItem.StorageLocation>().isNotEmpty() &&
                    (action.storageType == 0 || action.storageType == 2)
                ) {
                    model.storageType.value = action.storageType
                    dispatch(SettingsAction.ApplyChanges)
                }
            }

            is SettingsUiAction.RequestExternalStorage -> {
                val host = platformBridge?.filePickerHost ?: return
                host.requestExternalStorage { selection ->
                    viewModelScope.launch {
                        if (selection == null) return@launch
                        if (cleared || !isCurrent()) return@launch
                        settingsRepository?.saveExternalStorageLink(selection.uri)
                        model.storageType.value = 2
                        dispatch(SettingsAction.ApplyChanges)
                    }
                }
            }

            SettingsUiAction.Back -> {
                keyBindingEditor.cancelCapture()
                dispatch(SettingsAction.Back)
            }

            else -> pageContent().applyEdit(action)?.let(::dispatch)
        }
        refreshState()
    }

    override fun dispose() {
        keyBindingEditor.cancelCapture()
    }
}
