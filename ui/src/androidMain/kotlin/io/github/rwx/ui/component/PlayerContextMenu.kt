package io.github.rwx.ui.component

import androidx.compose.runtime.Composable

@Composable
internal actual fun PlayerContextMenu(
    enabled: Boolean,
    canRemove: Boolean,
    onSelect: () -> Unit,
    onRemove: () -> Unit,
    content: @Composable () -> Unit,
) {
    content()
}
