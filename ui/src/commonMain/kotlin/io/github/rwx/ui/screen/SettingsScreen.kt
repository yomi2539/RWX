package io.github.rwx.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.rwx.i18n.I18n
import io.github.rwx.ui.*
import io.github.rwx.ui.component.itemAppear
import io.github.rwx.ui.component.pressScale
import io.github.rwx.ui.model.*
import io.github.rwx.ui.style.FilterChip
import io.github.rwx.ui.style.OutlinedButton
import io.github.rwx.ui.style.OutlinedTextField
import io.github.rwx.ui.style.RadioButton
import io.github.rwx.ui.style.Slider
import io.github.rwx.ui.style.Surface
import io.github.rwx.ui.style.Switch
import io.github.rwx.ui.style.stylePanelShape
import kotlin.math.roundToInt
@Composable
fun SettingsScreen(
    state: SettingsPageState,
    pages: List<SettingsPage>,
    onAction: (SettingsUiAction) -> Unit,
    menuBackgroundVisible: Boolean = false,
    enableAnimations: Boolean = true,
) {
    val palette = LocalColorScheme.current.palette
    Box(
        Modifier.fillMaxSize().background(if (menuBackgroundVisible) Color.Transparent else palette.panelOverlay),
        contentAlignment = Alignment.Center,
    ) {
        Column(Modifier.widthIn(max = 1560.dp).fillMaxSize().padding(Spacing.xl)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                OutlinedButton(onClick = { onAction(SettingsUiAction.Back) }, modifier = Modifier.testTag("settings-back")) {
                    Text(I18n.common.back())
                }
                Row(
                    Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    pages.forEach { page ->
                        FilterChip(
                            selected = state.page == page,
                            onClick = { onAction(SettingsUiAction.SelectPage(page)) },
                            label = { Text(page.tabTitle) },
                            modifier = Modifier.testTag("settings-page-${page.name}"),
                        )
                    }
                }
            }
            if (state.page == SettingsPage.KeyBindings) {
                state.keyBindings?.let { KeyBindingsContent(it, onAction, Modifier.weight(1f), enableAnimations = enableAnimations) }
            } else if (state.page == SettingsPage.Theme) {
                key(state.page) {
                    val styles = state.items.filterIsInstance<SettingsItemState.UiStyle>()
                    val colorSchemes = state.items.filterIsInstance<SettingsItemState.ColorScheme>()
                    val remaining = state.items.filterNot {
                        it is SettingsItemState.UiStyle || it is SettingsItemState.ColorScheme
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f).testTag("settings-list"),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        contentPadding = PaddingValues(bottom = Spacing.lg),
                    ) {
                        if (styles.isNotEmpty()) {
                            item(key = "ui-style-selector") {
                                Box(Modifier.then(if (enableAnimations) Modifier.animateItem() else Modifier).then(Modifier.itemAppear(enableAnimations))) {
                                    SettingsUiStyleDropdown(styles) { onAction(SettingsUiAction.SelectUiStyle(it)) }
                                }
                            }
                        }
                        if (colorSchemes.isNotEmpty()) {
                            item(key = "color-scheme-selector") {
                                Box(Modifier.then(if (enableAnimations) Modifier.animateItem() else Modifier).then(Modifier.itemAppear(enableAnimations))) {
                                    SettingsColorSchemeDropdown(colorSchemes) { onAction(SettingsUiAction.SelectColorScheme(it)) }
                                }
                            }
                        }
                        items(remaining, key = { it.stableKey }) { item ->
                            Box(Modifier.then(if (enableAnimations) Modifier.animateItem() else Modifier).then(Modifier.itemAppear(enableAnimations))) {
                                SettingsItemContent(item, state.page, onAction, enableAnimations)
                            }
                        }
                    }
                }
            } else {
                key(state.page) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f).testTag("settings-list"),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        contentPadding = PaddingValues(bottom = Spacing.lg),
                    ) {
                        items(state.items, key = { it.stableKey }) { item ->
                            Box(Modifier.then(if (enableAnimations) Modifier.animateItem() else Modifier).then(Modifier.itemAppear(enableAnimations))) {
                                SettingsItemContent(item, state.page, onAction, enableAnimations)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsItemContent(
    item: SettingsItemState,
    page: SettingsPage,
    onAction: (SettingsUiAction) -> Unit,
    enableAnimations: Boolean,
) {
    when (item) {
        is SettingsItemState.Toggle -> SettingsToggle(item, enableAnimations = enableAnimations) {
            onAction(SettingsUiAction.Toggle(page, item.key, it))
        }
        is SettingsItemState.Slider -> SettingsSlider(
            item = item,
            onChange = { onAction(SettingsUiAction.PreviewSlider(page, item.key, it)) },
            onCommit = { onAction(SettingsUiAction.CommitSlider(page, item.key)) },
        )
        is SettingsItemState.ColorScheme -> Unit
        is SettingsItemState.UiStyle -> Unit
        is SettingsItemState.StorageLocation -> SettingsStorageLocation(
            item = item,
            onSelectInternal = { onAction(SettingsUiAction.SelectStorage(0)) },
            onSelectExternal = { onAction(SettingsUiAction.RequestExternalStorage) },
        )
        is SettingsItemState.RenderBackend -> SettingsRenderBackend(
            item = item,
            onSelect = { onAction(SettingsUiAction.SelectRenderBackend(it)) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsDropdownCard(
    title: String,
    selectedLabel: String,
    testTag: String,
    note: String? = null,
    menuContent: @Composable (dismiss: () -> Unit) -> Unit,
) {
    var expanded by remember(selectedLabel) { mutableStateOf(false) }
    val textState = rememberTextFieldState(selectedLabel)
    LaunchedEffect(selectedLabel) {
        if (textState.text.toString() != selectedLabel) textState.setTextAndPlaceCursorAtEnd(selectedLabel)
    }
    SettingsCard {
        Column(Modifier.padding(Spacing.lg)) {
            Text(title)
            Spacer(Modifier.height(Spacing.sm))
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    state = textState,
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth().testTag(testTag),
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    menuContent { expanded = false }
                }
            }
            if (!note.isNullOrBlank()) {
                Text(note)
            }
        }
    }
}

@Composable
private fun SettingsStorageLocation(
    item: SettingsItemState.StorageLocation,
    onSelectInternal: () -> Unit,
    onSelectExternal: () -> Unit,
) {
    val selected = AndroidStoragePreference.fromStorageType(item.selectedType)
    fun label(preference: AndroidStoragePreference): String = when (preference) {
        AndroidStoragePreference.Internal -> I18n.settings.storage.internal()
        AndroidStoragePreference.External -> I18n.settings.storage.external()
    }
    SettingsDropdownCard(
        title = I18n.settings.storage.location(),
        selectedLabel = label(selected),
        testTag = "storage-selector",
        note = I18n.settings.storage.restartRequired(),
    ) { dismiss ->
        AndroidStoragePreference.entries.forEach { preference ->
            DropdownMenuItem(
                text = { Text(label(preference)) },
                leadingIcon = { RadioButton(selected = preference == selected, onClick = null) },
                onClick = {
                    dismiss()
                    if (preference == AndroidStoragePreference.External) onSelectExternal() else onSelectInternal()
                },
                modifier = Modifier.testTag("storage-${preference.name}"),
            )
        }
    }
}

@Composable
private fun SettingsRenderBackend(
    item: SettingsItemState.RenderBackend,
    onSelect: (String) -> Unit,
) {
    fun label(backendId: String): String = if (backendId == "skia") {
        I18n.settings.display.desktopRenderBackendSkia()
    } else {
        I18n.settings.display.desktopRenderBackendSlick()
    }
    SettingsDropdownCard(
        title = I18n.settings.display.desktopRenderBackend(),
        selectedLabel = label(item.selectedId),
        testTag = "render-backend-selector",
        note = I18n.settings.storage.restartRequired(),
    ) { dismiss ->
        listOf("slick", "skia").forEach { backendId ->
            DropdownMenuItem(
                text = { Text(label(backendId)) },
                leadingIcon = { RadioButton(selected = backendId == item.selectedId, onClick = null) },
                onClick = {
                    dismiss()
                    if (backendId != item.selectedId) onSelect(backendId)
                },
                modifier = Modifier.testTag("render-backend-$backendId"),
            )
        }
    }
}

@Composable
private fun SettingsUiStyleDropdown(
    items: List<SettingsItemState.UiStyle>,
    onSelect: (String) -> Unit,
) {
    val palette = LocalColorScheme.current.palette
    val selected = items.firstOrNull { it.selected } ?: items.firstOrNull() ?: return
    SettingsDropdownCard(
        title = I18n.settings.theme.uiStyle(),
        selectedLabel = selected.label,
        testTag = "ui-style-selector",
        note = selected.description.takeIf { it.isNotBlank() },
    ) { dismiss ->
        items.forEach { item ->
            DropdownMenuItem(
                text = {
                    Column {
                        Text(item.label, color = if (item.selected) palette.primary else palette.textPrimary)
                        if (item.description.isNotBlank()) {
                            Text(item.description, color = palette.textSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                leadingIcon = { RadioButton(selected = item.selected, onClick = null) },
                onClick = {
                    dismiss()
                    if (!item.selected) onSelect(item.id)
                },
                modifier = Modifier.testTag("ui-style:${item.id}"),
            )
        }
    }
}

@Composable
private fun SettingsColorSchemeDropdown(
    items: List<SettingsItemState.ColorScheme>,
    onSelect: (ColorSchemeId) -> Unit,
) {
    val selected = items.firstOrNull { it.selected } ?: items.firstOrNull() ?: return
    SettingsDropdownCard(
        title = I18n.settings.theme.colorScheme(),
        selectedLabel = selected.label,
        testTag = "color-scheme-selector",
    ) { dismiss ->
        items.forEach { item ->
            val preview = ColorSchemeRegistry.schemeFor(item.id).withOverlayOpacity(1f).palette
            DropdownMenuItem(
                text = { Text(item.label) },
                leadingIcon = { RadioButton(selected = item.selected, onClick = null) },
                trailingIcon = {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                        listOf(preview.primary, preview.secondary, preview.surfaceBase).forEach { color ->
                            Box(Modifier.size(16.dp).background(color, CircleShape))
                        }
                    }
                },
                onClick = {
                    dismiss()
                    if (!item.selected) onSelect(item.id)
                },
                modifier = Modifier.testTag("color-scheme:${item.id.value}"),
            )
        }
    }
}

private val SettingsItemState.stableKey: String
    get() = when (this) {
        is SettingsItemState.Toggle -> key
        is SettingsItemState.Slider -> key
        is SettingsItemState.ColorScheme -> "color-scheme:${id.value}"
        is SettingsItemState.StorageLocation -> "storage-location:$selectedType"
        is SettingsItemState.RenderBackend -> "desktop-render-backend"
        is SettingsItemState.UiStyle -> "ui-style:$id"
    }

@Composable
private fun SettingsCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val palette = LocalColorScheme.current.palette
    Surface(
        modifier = modifier.fillMaxWidth().border(1.dp, palette.borderSubtle, stylePanelShape(RoundedCornerShape(Corners.sm))),
        color = palette.surfaceSunken,
        shape = stylePanelShape(RoundedCornerShape(Corners.sm)),
        content = content,
    )
}

@Composable
private fun SettingsToggle(item: SettingsItemState.Toggle, enableAnimations: Boolean = true, onChange: (Boolean) -> Unit) {
    SettingsCard {
        Row(
            Modifier.fillMaxWidth().testTag(item.key)
                .toggleable(item.checked, role = Role.Switch, onValueChange = onChange).padding(Spacing.lg)
                .pressScale(enableAnimations),
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(item.label, modifier = Modifier.weight(1f))
            Switch(checked = item.checked, onCheckedChange = null)
        }
    }
}

@Composable
private fun SettingsSlider(item: SettingsItemState.Slider, onChange: (Float) -> Unit, onCommit: () -> Unit) {
    var dragging by remember(item.key) { mutableStateOf(false) }
    var draft by remember(item.key) { mutableFloatStateOf(item.value) }
    LaunchedEffect(item.value) {
        if (!dragging) draft = item.value
    }
    SettingsCard {
        Column(Modifier.padding(Spacing.lg)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Text(item.label, modifier = Modifier.weight(1f))
                Text(item.formattedValue)
            }
            Slider(
                value = draft.coerceIn(item.min, item.max),
                onValueChange = {
                    dragging = true
                    draft = it
                    onChange(it)
                },
                onValueChangeFinished = {
                    dragging = false
                    onCommit()
                },
                valueRange = item.min..item.max,
                steps = if (item.step > 0f) ((item.max - item.min) / item.step).roundToInt().minus(1).coerceAtLeast(0) else 0,
                modifier = Modifier.fillMaxWidth().testTag(item.key),
            )
        }
    }
}
