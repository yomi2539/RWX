package io.github.rwx.ui.style

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import io.github.rwx.app.AppAction
import io.github.rwx.mod.api.UiStyleDefinition
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.ColorSchemeRegistry
import io.github.rwx.ui.Scheme
import io.github.rwx.ui.UiTheme
import io.github.rwx.ui.style.console.TacticalStyle

enum class ButtonKind { Primary, Outline, Text, Icon, Chip }
enum class ToggleKind { Switch, Checkbox, Radio }

class UiScreenContext(
    val state: AppUiState,
    private val dispatch: (AppAction) -> Unit,
    private val defaultContent: @Composable () -> Unit,
) {
    fun dispatch(action: AppAction) {
        if (state.canInteractWithScreen) dispatch.invoke(action)
    }

    @Composable fun DefaultContent() = defaultContent()
}

@OptIn(ExperimentalMaterial3Api::class)
interface ComposeUiStyle : UiStyleDefinition {
    /** Null keeps each host panel's existing shape. */
    val panelShape: Shape? get() = null
    @Composable fun Theme(scheme: Scheme, overlayOpacity: Float, content: @Composable () -> Unit) {
        UiTheme(scheme, overlayOpacity, content)
    }

    @Composable fun Screen(context: UiScreenContext) = context.DefaultContent()

    @Composable fun Button(
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        kind: ButtonKind,
        selected: Boolean,
        contentPadding: PaddingValues,
        containerColor: Color? = null,
        contentColor: Color? = null,
        shape: Shape? = null,
        content: @Composable RowScope.() -> Unit,
    ) {
        when (kind) {
            ButtonKind.Primary -> androidx.compose.material3.Button(
                onClick, modifier, enabled, shape = shape ?: ButtonDefaults.shape,
                contentPadding = contentPadding,
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor ?: Color.Unspecified,
                    contentColor = contentColor ?: Color.Unspecified,
                ),
                content = content,
            )
            ButtonKind.Outline -> androidx.compose.material3.OutlinedButton(
                onClick, modifier, enabled, shape = shape ?: ButtonDefaults.outlinedShape,
                contentPadding = contentPadding,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = containerColor ?: Color.Unspecified,
                    contentColor = contentColor ?: Color.Unspecified,
                ),
                content = content,
            )
            ButtonKind.Text -> androidx.compose.material3.TextButton(
                onClick, modifier, enabled, shape = shape ?: ButtonDefaults.textShape,
                contentPadding = contentPadding,
                colors = ButtonDefaults.textButtonColors(
                    containerColor = containerColor ?: Color.Unspecified,
                    contentColor = contentColor ?: Color.Unspecified,
                ),
                content = content,
            )
            ButtonKind.Icon -> androidx.compose.material3.IconButton(
                onClick, modifier, enabled,
                shape = shape ?: IconButtonDefaults.standardShape,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = containerColor ?: Color.Unspecified,
                    contentColor = contentColor ?: Color.Unspecified,
                ),
            ) { androidx.compose.foundation.layout.Row(content = content) }
            ButtonKind.Chip -> androidx.compose.material3.FilterChip(
                selected, onClick,
                label = { androidx.compose.foundation.layout.Row(content = content) },
                modifier = modifier,
                enabled = enabled,
                shape = shape ?: FilterChipDefaults.shape,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = containerColor ?: Color.Unspecified,
                    labelColor = contentColor ?: Color.Unspecified,
                ),
            )
        }
    }

    @Composable fun TextField(
        state: TextFieldState,
        modifier: Modifier,
        enabled: Boolean,
        readOnly: Boolean,
        singleLine: Boolean,
        maxLines: Int,
        label: (@Composable () -> Unit)?,
        placeholder: (@Composable () -> Unit)?,
        leadingIcon: (@Composable () -> Unit)?,
        trailingIcon: (@Composable () -> Unit)?,
        outputTransformation: OutputTransformation,
        keyboardOptions: KeyboardOptions,
        onKeyboardActions: KeyboardActionHandler,
    ) {
        androidx.compose.material3.OutlinedTextField(
            state = state,
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            label = label?.let { { it() } },
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            outputTransformation = outputTransformation,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardActions,
            lineLimits = if (singleLine) TextFieldLineLimits.SingleLine
            else TextFieldLineLimits.MultiLine(maxHeightInLines = maxLines),
        )
    }

    @Composable fun Toggle(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier, enabled: Boolean, kind: ToggleKind) {
        when (kind) {
            ToggleKind.Switch -> androidx.compose.material3.Switch(checked, onCheckedChange, modifier, enabled = enabled)
            ToggleKind.Checkbox -> androidx.compose.material3.Checkbox(checked, onCheckedChange, modifier, enabled)
            ToggleKind.Radio -> androidx.compose.material3.RadioButton(checked, onCheckedChange?.let { { it(true) } }, modifier, enabled)
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier, enabled: Boolean,
        valueRange: ClosedFloatingPointRange<Float>, steps: Int, onValueChangeFinished: (() -> Unit)?) {
        androidx.compose.material3.Slider(value, onValueChange, modifier, enabled, onValueChangeFinished, valueRange = valueRange, steps = steps)
    }

    @Composable fun Surface(modifier: Modifier, shape: Shape, color: Color, contentColor: Color, border: BorderStroke?,
        tonalElevation: Dp, shadowElevation: Dp, content: @Composable () -> Unit) {
        androidx.compose.material3.Surface(modifier, shape, color, contentColor, tonalElevation, shadowElevation, border, content)
    }

    /** A null progress represents an indeterminate operation; the host still supplies its text. */
    @Composable fun Progress(progress: Float?, modifier: Modifier, color: Color, circular: Boolean, strokeWidth: Dp) {
        if (circular) androidx.compose.material3.CircularProgressIndicator(modifier, color, strokeWidth)
        else if (progress == null) androidx.compose.material3.LinearProgressIndicator(modifier, color)
        else androidx.compose.material3.LinearProgressIndicator(progress = { progress }, modifier = modifier, color = color)
    }
}

val LocalUiStyle = staticCompositionLocalOf<ComposeUiStyle> { TacticalStyle }
val LocalUiAnimations = staticCompositionLocalOf { true }

@Composable
fun StyleTheme(state: AppUiState, content: @Composable () -> Unit) {
    val scheme = ColorSchemeRegistry.schemeFor(state.colorSchemeId)
    CompositionLocalProvider(LocalUiStyle provides state.uiStyle, LocalUiAnimations provides state.enableAnimations) {
        state.uiStyle.Theme(scheme, state.overlayOpacity, content)
    }
}

@Composable
fun StyleScreen(state: AppUiState, dispatch: (AppAction) -> Unit, content: @Composable () -> Unit) {
    state.uiStyle.Screen(UiScreenContext(state, dispatch, content))
}

@Composable
fun stylePanelShape(fallback: Shape): Shape = LocalUiStyle.current.panelShape ?: fallback
