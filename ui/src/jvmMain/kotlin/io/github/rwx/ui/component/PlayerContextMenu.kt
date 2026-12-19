package io.github.rwx.ui.component

import androidx.compose.foundation.ContextMenuArea
import androidx.compose.foundation.ContextMenuItem
import androidx.compose.foundation.ContextMenuState
import androidx.compose.foundation.DefaultContextMenuRepresentation
import androidx.compose.foundation.LocalContextMenuRepresentation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import io.github.rwx.i18n.I18n
import io.github.rwx.ui.LocalColorScheme

@Composable
internal actual fun PlayerContextMenu(
    enabled: Boolean,
    canRemove: Boolean,
    onSelect: () -> Unit,
    onRemove: () -> Unit,
    content: @Composable () -> Unit,
) {
    val palette = LocalColorScheme.current.palette
    val state = remember(enabled) { ContextMenuState() }
    val representation = remember(palette) {
        DefaultContextMenuRepresentation(
            backgroundColor = palette.surfaceRaised,
            textColor = palette.textPrimary,
            itemHoverColor = palette.primaryContainer,
            disabledTextColor = palette.textDisabled,
        )
    }
    CompositionLocalProvider(LocalContextMenuRepresentation provides representation) {
        ContextMenuArea(
            items = {
                listOf(
                    ContextMenuItem(I18n.battleroom.batch.select(), onSelect),
                    ContextMenuItem(I18n.battleroom.batch.remove(), canRemove, onRemove),
                )
            },
            state = state,
            enabled = enabled,
            content = content,
        )
    }
}
