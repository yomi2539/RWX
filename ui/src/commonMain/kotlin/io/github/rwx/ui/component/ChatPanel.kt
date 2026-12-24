package io.github.rwx.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.github.rwx.session.BattleRoomPlayerSnapshot
import io.github.rwx.session.MultiplayerChatSnapshot
import io.github.rwx.ui.Corners
import io.github.rwx.ui.Layout
import io.github.rwx.ui.LocalColorScheme
import io.github.rwx.ui.Spacing
import io.github.rwx.ui.generated.resources.Res
import io.github.rwx.ui.generated.resources.send
import io.github.rwx.ui.model.BattleRoomTeamColors
import io.github.rwx.ui.model.battleRoomChatColorIndexFor
import io.github.rwx.ui.style.Button
import io.github.rwx.ui.style.OutlinedTextField
import io.github.rwx.ui.style.stylePanelShape

@Composable
fun ChatPanel(
    lines: List<MultiplayerChatSnapshot>,
    players: List<BattleRoomPlayerSnapshot>,
    draft: TextFieldState,
    onSend: () -> Unit,
    placeholder: String,
    emptyText: String,
    sendLabel: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    logTestTag: String? = null,
    inputTestTag: String? = null,
    sendTestTag: String? = null,
) {
    val palette = LocalColorScheme.current.palette
    val hasDraft by remember(draft) { derivedStateOf { draft.text.isNotBlank() } }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.tight)) {
        title?.let {
            Text(it, style = MaterialTheme.typography.titleMedium, color = palette.primary)
        }
        ChatLog(
            lines = lines,
            players = players,
            emptyText = emptyText,
            modifier = Modifier.fillMaxWidth().weight(1f)
                .then(if (logTestTag != null) Modifier.testTag(logTestTag) else Modifier),
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                state = draft,
                singleLine = true,
                label = { Text(placeholder) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                onKeyboardAction = {
                    if (draft.text.isNotBlank()) onSend() else it()
                },
                modifier = Modifier.weight(1f)
                    .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier),
            )
            Button(
                onClick = onSend,
                enabled = hasDraft,
                modifier = Modifier.then(if (sendTestTag != null) Modifier.testTag(sendTestTag) else Modifier),
            ) {
                AssetIcon(Res.drawable.send, Layout.contentIconSize, MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(Spacing.xs))
                Text(sendLabel)
            }
        }
    }
}

@Composable
private fun ChatLog(
    lines: List<MultiplayerChatSnapshot>,
    players: List<BattleRoomPlayerSnapshot>,
    emptyText: String,
    modifier: Modifier,
) {
    val palette = LocalColorScheme.current.palette
    val shape = stylePanelShape(RoundedCornerShape(Corners.sm))
    val container = modifier
        .background(palette.surfaceSunken, shape)
        .border(1.dp, palette.borderSubtle, shape)
    if (lines.isEmpty()) {
        Box(container, contentAlignment = Alignment.Center) {
            Text(emptyText, color = palette.textSecondary, modifier = Modifier.padding(Spacing.lg))
        }
        return
    }
    val logState = rememberLazyListState()
    var previousLineCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(lines) {
        val lastVisible = logState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        val followingLatest = previousLineCount == 0 || lastVisible == null || lastVisible >= previousLineCount - 2
        previousLineCount = lines.size
        if (followingLatest) logState.scrollToItem(lines.lastIndex)
    }
    val chatKeys = remember(lines) { lines.withStableKeys { it.text } }
    LazyColumn(
        container,
        state = logState,
        contentPadding = PaddingValues(Spacing.xs),
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        itemsIndexed(lines, key = { index, _ -> chatKeys[index] }) { _, line ->
            val color = battleRoomChatColorIndexFor(line, players)
                ?.let { teamColor(it, palette.textPrimary) }
                ?: palette.textSecondary
            Text(
                line.text,
                Modifier.fillMaxWidth().padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                color = color,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

private fun teamColor(index: Int, fallback: Color): Color =
    BattleRoomTeamColors.colorFor(index, fallback)
