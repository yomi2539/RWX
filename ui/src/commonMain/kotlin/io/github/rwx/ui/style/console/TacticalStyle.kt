package io.github.rwx.ui.style.console

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import io.github.rwx.mod.api.LocalizedText.Companion.localized
import io.github.rwx.ui.*
import io.github.rwx.ui.style.*
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

object TacticalStyle : ComposeUiStyle {
    override val id = "tactical"
    override val name = "Tactical".localized()
    override val description = "Angular panels.".localized()
    private val shape = CutCornerShape(topEnd = 7.dp)
    override val panelShape: Shape = shape

    @Composable
    override fun Theme(scheme: Scheme, overlayOpacity: Float, content: @Composable () -> Unit) {
        UiTheme(scheme, overlayOpacity) {
            MaterialTheme(shapes = Shapes(shape, shape, shape, shape, shape), content = content)
        }
    }

    @Composable
    override fun Screen(context: UiScreenContext) {
        when (context.state.screen) {
            PageRoute.MainMenu -> MainMenu(context)
            else -> context.DefaultContent()
        }
    }

    @Composable
    override fun Button(onClick: () -> Unit, modifier: Modifier, enabled: Boolean, kind: ButtonKind,
        selected: Boolean, contentPadding: PaddingValues, containerColor: Color?, contentColor: Color?,
        shape: Shape?, content: @Composable RowScope.() -> Unit) {
        val buttonShape = shape ?: this.shape
        val p = LocalColorScheme.current.palette
        val interactions = remember { MutableInteractionSource() }
        val hovered by interactions.collectIsHoveredAsState()
        val focused by interactions.collectIsFocusedAsState()
        val pressed by interactions.collectIsPressedAsState()
        val primary = kind == ButtonKind.Primary
        val active = hovered || focused || selected
        val fill = when {
            !enabled -> p.surfaceSunken
            containerColor != null -> if (pressed) containerColor.copy(alpha = 0.72f) else containerColor
            primary -> p.primary.copy(alpha = if (pressed) 0.72f else 1f)
            pressed -> p.primary.copy(alpha = 0.25f)
            active -> p.primaryContainer
            kind == ButtonKind.Text || kind == ButtonKind.Icon -> Color.Transparent
            else -> p.surfaceSunken
        }
        val foreground = when {
            !enabled -> p.textDisabled
            contentColor != null -> contentColor
            primary -> p.onPrimary
            active -> p.primary
            else -> p.textPrimary
        }
        val border = when {
            focused && enabled -> if (primary) p.onPrimary else p.primary
            active && enabled -> p.primary
            kind == ButtonKind.Text || kind == ButtonKind.Icon -> Color.Transparent
            else -> p.borderSubtle
        }
        val clickable = if (kind == ButtonKind.Chip) {
            Modifier.selectable(selected, enabled = enabled, role = Role.Tab,
                interactionSource = interactions, indication = null, onClick = onClick)
        } else Modifier.clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
        Row(
            modifier.defaultMinSize(minWidth = if (kind == ButtonKind.Icon) 48.dp else 64.dp, minHeight = 48.dp)
                .clip(buttonShape).background(fill).border(if (focused && enabled) 2.dp else 1.dp, border, buttonShape)
                .hoverable(interactions, enabled).then(clickable).padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides foreground, LocalTextStyle provides MaterialTheme.typography.labelLarge) { content() }
        }
    }

    @Composable
    override fun TextField(state: TextFieldState, modifier: Modifier, enabled: Boolean,
                           readOnly: Boolean, singleLine: Boolean, maxLines: Int, label: (@Composable () -> Unit)?,
                           placeholder: (@Composable () -> Unit)?, leadingIcon: (@Composable () -> Unit)?, trailingIcon: (@Composable () -> Unit)?,
                           outputTransformation: OutputTransformation, keyboardOptions: KeyboardOptions, onKeyboardActions: KeyboardActionHandler) {
        val p = LocalColorScheme.current.palette
        val interactions = remember { MutableInteractionSource() }
        val focused by interactions.collectIsFocusedAsState()
        val color = if (enabled) p.textPrimary else p.textDisabled
        BasicTextField(
            state = state, modifier = modifier.defaultMinSize(minHeight = 56.dp),
            enabled = enabled, readOnly = readOnly,
            lineLimits = if (singleLine) TextFieldLineLimits.SingleLine
            else TextFieldLineLimits.MultiLine(maxHeightInLines = maxLines),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = color), cursorBrush = SolidColor(p.primary),
            outputTransformation = outputTransformation, keyboardOptions = keyboardOptions, onKeyboardAction = onKeyboardActions,
            interactionSource = interactions,
            decorator = TextFieldDecorator{ inner ->
                Row(
                    Modifier.clip(shape).background(p.surfaceSunken)
                        .border(if (focused) 2.dp else 1.dp, if (focused) p.primary else p.borderSubtle, shape)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    leadingIcon?.invoke()
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (label != null) CompositionLocalProvider(LocalContentColor provides p.textSecondary,
                            LocalTextStyle provides MaterialTheme.typography.labelSmall) { label() }
                        Box {
                            if (state.text.isEmpty() && placeholder != null) CompositionLocalProvider(LocalContentColor provides p.textSecondary) { placeholder() }
                            inner()
                        }
                    }
                    trailingIcon?.invoke()
                }
            },
        )
    }

    @Composable
    override fun Toggle(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier,
        enabled: Boolean, kind: ToggleKind) {
        val p = LocalColorScheme.current.palette
        val color = if (enabled) p.primary else p.textDisabled
        val role = when (kind) { ToggleKind.Switch -> Role.Switch; ToggleKind.Checkbox -> Role.Checkbox; ToggleKind.Radio -> Role.RadioButton }
        val interaction = if (onCheckedChange == null) Modifier else if (kind == ToggleKind.Radio) {
            Modifier.selectable(checked, enabled = enabled, role = role, onClick = { onCheckedChange(true) })
        } else Modifier.toggleable(checked, enabled = enabled, role = role, onValueChange = onCheckedChange)
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        Box(modifier.then(if (onCheckedChange != null) Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp) else Modifier)
            .then(interaction), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(if (kind == ToggleKind.Switch) 44.dp else 22.dp, 22.dp)) {
                drawRect(p.surfaceSunken)
                drawRect(if (checked) color else p.borderSubtle, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                if (kind == ToggleKind.Switch) {
                    val right = checked != rtl
                    drawRect(if (checked) color else p.textSecondary,
                        Offset(if (right) size.width - 18.dp.toPx() else 3.dp.toPx(), 3.dp.toPx()), Size(15.dp.toPx(), size.height - 6.dp.toPx()))
                } else if (checked) {
                    if (kind == ToggleKind.Checkbox) {
                        drawLine(color, Offset(size.width * 0.2f, size.height * 0.5f), Offset(size.width * 0.43f, size.height * 0.73f), 2.dp.toPx())
                        drawLine(color, Offset(size.width * 0.43f, size.height * 0.73f), Offset(size.width * 0.82f, size.height * 0.25f), 2.dp.toPx())
                    } else drawRect(color, Offset(5.dp.toPx(), 5.dp.toPx()), Size(size.width - 10.dp.toPx(), size.height - 10.dp.toPx()))
                }
            }
        }
    }

    @Composable
    override fun Slider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier, enabled: Boolean,
        valueRange: ClosedFloatingPointRange<Float>, steps: Int, onValueChangeFinished: (() -> Unit)?) {
        val p = LocalColorScheme.current.palette
        val span = valueRange.endInclusive - valueRange.start
        val fraction = if (span <= 0f) 0f else ((value - valueRange.start) / span).coerceIn(0f, 1f)
        var width by remember { mutableFloatStateOf(1f) }
        val currentValue by rememberUpdatedState(value)
        val currentChange by rememberUpdatedState(onValueChange)
        val currentFinish by rememberUpdatedState(onValueChangeFinished)
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        fun change(f: Float) {
            val clipped = f.coerceIn(0f, 1f)
            val snapped = if (steps > 0) (clipped * (steps + 1)).roundToInt().toFloat() / (steps + 1) else clipped
            currentChange(valueRange.start + snapped * span)
        }
        val drag = rememberDraggableState { delta ->
            if (span > 0f) change((currentValue - valueRange.start) / span + delta / width * if (rtl) -1 else 1)
        }
        val input = if (!enabled || span <= 0f) Modifier else Modifier
            .pointerInput(valueRange, steps, rtl) { detectTapGestures { pos -> change(if (rtl) 1 - pos.x / width else pos.x / width); currentFinish?.invoke() } }
            .draggable(drag, Orientation.Horizontal, onDragStopped = { currentFinish?.invoke() })
            .onKeyEvent { event ->
                val direction = when (event.key) { Key.DirectionLeft -> -1; Key.DirectionRight -> 1; else -> 0 }
                if (direction == 0) false else {
                    if (event.type == KeyEventType.KeyDown) {
                        val increment = if (steps > 0) 1f / (steps + 1) else 0.01f
                        change((currentValue - valueRange.start) / span + direction * increment * if (rtl) -1 else 1)
                    } else if (event.type == KeyEventType.KeyUp) currentFinish?.invoke()
                    true
                }
            }.focusable()
        Canvas(modifier.fillMaxWidth().height(48.dp).onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(valueRange), valueRange, steps)
                if (!enabled) disabled()
                if (enabled && span > 0f) setProgress { target -> change((target - valueRange.start) / span); currentFinish?.invoke(); true }
            }.then(input)) {
            val color = if (enabled) p.primary else p.textDisabled
            val y = size.height / 2
            drawLine(p.borderSubtle, Offset(0f, y), Offset(size.width, y), 3.dp.toPx())
            for (i in 0..20) drawLine(p.borderSubtle, Offset(size.width * i / 20, y - 6.dp.toPx()), Offset(size.width * i / 20, y + 6.dp.toPx()), 1.dp.toPx())
            val x = size.width * if (rtl) 1 - fraction else fraction
            drawLine(color, Offset(if (rtl) size.width else 0f, y), Offset(x, y), 3.dp.toPx())
            drawRect(color, Offset((x - 5.dp.toPx()).coerceIn(0f, (size.width - 10.dp.toPx()).coerceAtLeast(0f)), y - 10.dp.toPx()), Size(10.dp.toPx(), 20.dp.toPx()))
        }
    }

    @Composable
    override fun Surface(modifier: Modifier, shape: Shape, color: Color, contentColor: Color, border: BorderStroke?,
        tonalElevation: Dp, shadowElevation: Dp, content: @Composable () -> Unit) {
        val p = LocalColorScheme.current.palette
        Box(modifier.clip(this.shape).background(color).border(border ?: BorderStroke(1.dp, p.borderSubtle), this.shape)
            .drawBehind { drawLine(p.primary.copy(alpha = 0.75f), Offset.Zero, Offset(size.width * 0.22f, 0f), 2.dp.toPx()) }) {
            CompositionLocalProvider(LocalContentColor provides contentColor) { content() }
        }
    }

    @Composable
    override fun Progress(progress: Float?, modifier: Modifier, color: Color, circular: Boolean, strokeWidth: Dp) {
        val p = LocalColorScheme.current.palette
        val animate = LocalUiAnimations.current
        var phase by remember { mutableIntStateOf(0) }
        LaunchedEffect(animate, progress == null) {
            if (animate && progress == null) while (true) { delay(110.milliseconds); phase = (phase + 1) % 24 }
        }
        if (circular) {
            Canvas(modifier.defaultMinSize(minWidth = 32.dp, minHeight = 32.dp).semantics {
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            }) {
                val inset = strokeWidth.toPx() / 2
                val a = Offset(inset, inset)
                val b = Offset(size.width - inset, inset)
                val c = Offset(size.width - inset, size.height - inset)
                val d = Offset(inset, size.height - inset)
                val edges = listOf(a to b, b to c, c to d, d to a)
                edges.forEachIndexed { index, [start, end] ->
                    drawLine(color.copy(alpha = if (index == phase / 6) 1f else 0.22f), start, end, strokeWidth.toPx())
                }
            }
        } else {
            Canvas(modifier.fillMaxWidth().height(8.dp).semantics {
                progressBarRangeInfo = if (progress == null) ProgressBarRangeInfo.Indeterminate else ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
            }) {
                val gap = 3.dp.toPx()
                val count = 24
                val segment = ((size.width - gap * (count - 1)) / count).coerceAtLeast(0f)
                for (i in 0 until count) drawRect(if (if (progress == null) (i - phase + count) % count < 5 else (i + 1).toFloat() / count <= progress.coerceIn(0f, 1f)) color else p.borderSubtle,
                    Offset(i * (segment + gap), 0f), Size(segment, size.height))
            }
        }
    }
}
