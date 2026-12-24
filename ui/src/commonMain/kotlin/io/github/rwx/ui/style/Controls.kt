package io.github.rwx.ui.style

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.rwx.ui.LocalColorScheme

@Composable
fun Button(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 10.dp), content: @Composable RowScope.() -> Unit) =
    LocalUiStyle.current.Button(onClick, modifier, enabled, ButtonKind.Primary, false, contentPadding, content = content)

@Composable
fun OutlinedButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp), content: @Composable RowScope.() -> Unit) =
    LocalUiStyle.current.Button(onClick, modifier, enabled, ButtonKind.Outline, false, contentPadding, content = content)

@Composable
fun TextButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp), content: @Composable RowScope.() -> Unit) =
    LocalUiStyle.current.Button(onClick, modifier, enabled, ButtonKind.Text, false, contentPadding, content = content)

@Composable
fun IconButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable () -> Unit) =
    LocalUiStyle.current.Button(onClick, modifier, enabled, ButtonKind.Icon, false, PaddingValues(10.dp), content = { content() })

@Composable
fun FilterChip(selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true) =
    LocalUiStyle.current.Button(onClick, modifier, enabled, ButtonKind.Chip, selected, PaddingValues(horizontal = 14.dp, vertical = 8.dp), content = { label() })

@Composable
fun OutlinedTextField(state: TextFieldState, modifier: Modifier = Modifier,
    enabled: Boolean = true, readOnly: Boolean = false, singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE, label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null, leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    outputTransformation: OutputTransformation = OutputTransformation {},
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler = KeyboardActionHandler { it() }) =
    LocalUiStyle.current.TextField(state, modifier, enabled, readOnly, singleLine, maxLines, label,
        placeholder, leadingIcon, trailingIcon, outputTransformation, keyboardOptions, onKeyboardAction)

@Composable
fun Switch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) =
    LocalUiStyle.current.Toggle(checked, onCheckedChange, modifier, enabled, ToggleKind.Switch)

@Composable
fun Checkbox(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) =
    LocalUiStyle.current.Toggle(checked, onCheckedChange, modifier, enabled, ToggleKind.Checkbox)

@Composable
fun RadioButton(selected: Boolean, onClick: (() -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) =
    LocalUiStyle.current.Toggle(selected, onClick?.let { { _: Boolean -> it() } }, modifier, enabled, ToggleKind.Radio)

@Composable
fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null, valueRange: ClosedFloatingPointRange<Float> = 0f..1f, steps: Int = 0) =
    LocalUiStyle.current.Slider(value, onValueChange, modifier, enabled, valueRange, steps, onValueChangeFinished)

@Composable
fun Surface(modifier: Modifier = Modifier, shape: Shape = RectangleShape,
    color: Color = LocalColorScheme.current.palette.surfaceBase, contentColor: Color = LocalContentColor.current,
    tonalElevation: Dp = 0.dp, shadowElevation: Dp = 0.dp, border: BorderStroke? = null, content: @Composable () -> Unit) =
    LocalUiStyle.current.Surface(modifier, shape, color, contentColor, border, tonalElevation, shadowElevation, content)

@Composable
fun CircularProgressIndicator(modifier: Modifier = Modifier, color: Color = LocalColorScheme.current.palette.primary, strokeWidth: Dp = 4.dp) =
    LocalUiStyle.current.Progress(null, modifier, color, true, strokeWidth)

@Composable
fun LinearProgressIndicator(modifier: Modifier = Modifier, color: Color = LocalColorScheme.current.palette.primary) =
    LocalUiStyle.current.Progress(null, modifier, color, false, 4.dp)

@Composable
fun LinearProgressIndicator(progress: () -> Float, modifier: Modifier = Modifier, color: Color = LocalColorScheme.current.palette.primary) =
    LocalUiStyle.current.Progress(progress(), modifier, color, false, 4.dp)

@Composable
fun FloatingActionButton(onClick: () -> Unit, modifier: Modifier = Modifier, shape: Shape? = null,
    containerColor: Color = LocalColorScheme.current.palette.primaryContainer,
    contentColor: Color = LocalColorScheme.current.palette.onPrimary, content: @Composable () -> Unit) {
    LocalUiStyle.current.Button(
        onClick,
        modifier.defaultMinSize(minWidth = 56.dp, minHeight = 56.dp),
        true,
        ButtonKind.Primary,
        false,
        PaddingValues(16.dp),
        containerColor = containerColor,
        contentColor = contentColor,
        shape = shape,
        content = { content() },
    )
}

@Composable
fun ExtendedFloatingActionButton(onClick: () -> Unit, modifier: Modifier = Modifier, shape: Shape? = null,
    containerColor: Color = LocalColorScheme.current.palette.primaryContainer,
    contentColor: Color = LocalColorScheme.current.palette.onPrimary, content: @Composable RowScope.() -> Unit) {
    LocalUiStyle.current.Button(
        onClick,
        modifier,
        true,
        ButtonKind.Primary,
        false,
        PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        containerColor = containerColor,
        contentColor = contentColor,
        shape = shape,
        content = content,
    )
}
