package io.github.rwx.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import io.github.rwx.ui.viewmodel.rememberPageTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.rwx.i18n.I18n
import io.github.rwx.ui.Corners
import io.github.rwx.ui.Layout
import io.github.rwx.ui.LocalColorScheme
import io.github.rwx.ui.Spacing
import io.github.rwx.ui.component.*
import io.github.rwx.ui.generated.resources.*
import io.github.rwx.ui.model.BattleRoomAction
import io.github.rwx.ui.model.BattleRoomModel
import io.github.rwx.ui.model.BattleRoomPlayerOperation
import io.github.rwx.ui.style.FloatingActionButton
import io.github.rwx.ui.style.OutlinedButton
import io.github.rwx.ui.style.TextButton
import io.github.rwx.ui.style.stylePanelShape

@Composable
fun BattleRoomScreen(
    model: BattleRoomModel,
    onAction: (BattleRoomAction) -> Unit,
    previewLoader: MapPreviewLoader = defaultMapPreviewLoader,
    enableAnimations: Boolean = true,
) {
    (val panelOverlay, val primaryContainer, val onPrimary) = LocalColorScheme.current.palette
    BoxWithConstraints(Modifier.fillMaxSize().background(panelOverlay)) {
        val compact = maxWidth < 600.dp
        val viewportMinH = maxHeight
        val contentPadding = Spacing.sm
        val rowSpacing = Spacing.sm
        Column(
            Modifier.widthIn(max = 1600.dp).fillMaxSize().align(Alignment.Center)
                .padding(contentPadding).imePadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(rowSpacing)) {
                OutlinedButton(onClick = { onAction(BattleRoomAction.Back) }, modifier = Modifier.testTag("battle-room-back")) {
                    Text(I18n.common.back())
                }
                Text(model.info.mapName, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!model.isAvailable) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text(I18n.battleroom.unavailable(), modifier = Modifier.testTag("battle-room-unavailable"))
                }
            } else {
                val pageTag = if (compact) "battle-room-page" else "battle-room-landscape"
                val infoWeight = if (compact) 0.42f else 0.35f
                val playersWeight = if (compact) 0.58f else 0.65f
                val previewH = if (compact) 96.dp else 120.dp
                Column(
                    Modifier.fillMaxWidth().weight(1f)
                        .verticalScroll(rememberScrollState())
                        .testTag(pageTag),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = viewportMinH).testTag("battle-room-top"),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        RoomInfo(
                            model, onAction, previewLoader,
                            Modifier.weight(infoWeight).fillMaxHeight(),
                            enableAnimations = enableAnimations,
                            mapPreviewHeight = previewH,
                        )
                        RoomPlayers(model, onAction, Modifier.weight(playersWeight).fillMaxHeight(), enableAnimations)
                    }
                    RoomChat(model, onAction, Modifier.fillMaxWidth().heightIn(min = 240.dp))
                    Spacer(Modifier.fillMaxWidth().height(88.dp))
                }
            }
        }
        if (model.isHost && model.isAvailable) {
            Box(Modifier.widthIn(max = 1600.dp).fillMaxSize().align(Alignment.Center)) {
                FloatingActionButton(
                    onClick = { onAction(BattleRoomAction.AddAI) },
                    modifier = Modifier.align(Alignment.BottomStart).padding(Spacing.md).testTag("battle-room-add-ai"),
                    shape = CircleShape,
                    containerColor = primaryContainer,
                    contentColor = onPrimary,
                ) {
                    AssetIcon(Res.drawable.addPerson, Layout.contentIconSize, onPrimary)
                }
                FloatingActionButton(
                    onClick = { onAction(BattleRoomAction.Start) },
                    modifier = Modifier.align(Alignment.BottomEnd).padding( Spacing.md).testTag("battle-room-start"),
                    shape = CircleShape,
                    containerColor = primaryContainer,
                    contentColor = onPrimary,
                ) {
                    AssetIcon(Res.drawable.start, Layout.contentIconSize, onPrimary)
                }
            }
        }
    }
}

@Composable
private fun RoomInfo(
    model: BattleRoomModel,
    onAction: (BattleRoomAction) -> Unit,
    loader: MapPreviewLoader,
    modifier: Modifier = Modifier,
    enableAnimations: Boolean = true,
    mapPreviewHeight: Dp = 160.dp,
    contentPadding: Dp = Spacing.md,
) {
    val palette = LocalColorScheme.current.palette
    Column(modifier.fillMaxWidth().testTag("battle-room-info").border(1.dp, palette.borderSubtle, stylePanelShape(RoundedCornerShape(
        Corners.sm))).padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Box(Modifier.fillMaxWidth().height(mapPreviewHeight).testTag("battle-room-map")
            .clickable(enabled = model.isHost, role = Role.Button, onClick = { onAction(BattleRoomAction.SelectMap) })
            .pressScale(enableAnimations && model.isHost)) {
            MapPreviewImage(model.info.mapPreviewAssetPath, model.mapRevision, Modifier.fillMaxSize(), loader, model.info.mapAssetPath)
        }
        Text(model.info.mapTypeLabel, color = palette.textSecondary)
        model.info.rwxModeLabel?.let { Text(it, color = palette.primary, modifier = Modifier.testTag("battle-room-mode")) }
        model.info.rwxCompatibilityLabel?.let { Text(it, color = palette.textSecondary, modifier = Modifier.testTag("battle-room-compatibility")) }
        model.info.detailLines.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
        if (model.isHost) {
            if (model.canInviteSteamFriends) {
                OutlinedButton(
                    onClick = { onAction(BattleRoomAction.InviteSteamFriends) },
                    modifier = Modifier.fillMaxWidth().testTag("battle-room-invite-steam"),
                ) {
                    Text(I18n.steam.inviteFriends())
                }
            }
            OutlinedButton(onClick = { onAction(BattleRoomAction.OpenOptions) }, modifier = Modifier.fillMaxWidth().testTag("battle-room-options")) {
                Text(I18n.battleroom.options())
            }
        }
    }
}

@Composable
private fun RoomPlayers(
    model: BattleRoomModel,
    onAction: (BattleRoomAction) -> Unit,
    modifier: Modifier,
    enableAnimations: Boolean = true,
) {
    val palette = LocalColorScheme.current.palette
    var multiSelect by remember(model.revision, model.isHost, model.isAvailable) { mutableStateOf(false) }
    var selectedIds by remember(model.revision, model.isHost, model.isAvailable) { mutableStateOf(emptySet<String>()) }
    val playerIds = model.players.map { it.id }.toSet()
    val selectedPlayers = model.players.filter { it.id in selectedIds }
    LaunchedEffect(playerIds) { selectedIds = selectedIds.intersect(playerIds) }
    fun configureSelected(operation: BattleRoomPlayerOperation) {
        onAction(BattleRoomAction.ConfigurePlayers(selectedPlayers.map { it.id }, operation))
    }
    fun selectPlayer(playerId: String) {
        selectedIds = setOf(playerId)
        multiSelect = true
    }
    Column(modifier.testTag("battle-room-players"), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        if (model.isHost && multiSelect) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = { multiSelect = false; selectedIds = emptySet() },
                    modifier = Modifier.testTag("battle-room-cancel-selection"),
                ) { Text(I18n.common.cancel()) }
                Text(I18n.battleroom.batch.selected(selectedPlayers.size), color = palette.textSecondary)
            }
            FlowRow(
                Modifier.fillMaxWidth().testTag("battle-room-batch-actions"),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                val allSelected = playerIds.isNotEmpty() && selectedPlayers.size == playerIds.size
                OutlinedButton(
                    onClick = { selectedIds = if (allSelected) emptySet() else playerIds },
                    enabled = playerIds.isNotEmpty(),
                    modifier = Modifier.testTag("battle-room-select-all"),
                ) {
                    if(allSelected) {
                        AssetIcon(Res.drawable.select_none)
                    }else{
                        AssetIcon(Res.drawable.select_all)
                    }
                    Text(if (allSelected) I18n.battleroom.batch.clear() else I18n.battleroom.batch.selectAll(),
                        modifier = Modifier.padding(start = Spacing.sm))
                }
                OutlinedButton(
                    onClick = { configureSelected(BattleRoomPlayerOperation.Remove) },
                    enabled = selectedPlayers.any { !it.isLocal },
                    modifier = Modifier.testTag("battle-room-remove-selected"),
                ) { Text(I18n.battleroom.batch.remove()) }
                OutlinedButton(
                    onClick = { configureSelected(BattleRoomPlayerOperation.SetTeam) },
                    enabled = selectedPlayers.isNotEmpty(),
                    modifier = Modifier.testTag("battle-room-set-team-selected"),
                ) { Text(I18n.battleroom.batch.setTeam()) }
                OutlinedButton(
                    onClick = { configureSelected(BattleRoomPlayerOperation.OverrideStartingUnits) },
                    enabled = selectedPlayers.isNotEmpty(),
                    modifier = Modifier.testTag("battle-room-starting-units-selected"),
                ) { Text(I18n.battleroom.options.overrideStartingUnits()) }
            }
        }
        PlayerTableHeader(multiSelect = multiSelect)
        if (model.players.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(Spacing.lg), contentAlignment = Alignment.Center) { Text(I18n.battleroom.noPlayers(), Modifier.testTag("battle-room-no-players")) }
        } else {
            Column(Modifier
                .fillMaxWidth()
                .heightIn(max= 600.dp)
                .verticalScroll(rememberScrollState())
                ,verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                model.players.forEach { player ->
                    key(player.id) {
                        PlayerContextMenu(
                            enabled = model.isHost && !multiSelect,
                            canRemove = !player.isLocal,
                            onSelect = { selectPlayer(player.id) },
                            onRemove = { onAction(BattleRoomAction.ConfigurePlayers(listOf(player.id), BattleRoomPlayerOperation.Remove)) },
                        ) {
                            Box(Modifier.itemAppear(enableAnimations)) {
                                val status = when {
                                    player.isSpectator -> I18n.battleroom.status.spectator()
                                    !player.isReady -> I18n.battleroom.status.notReady()
                                    player.isAI -> I18n.battleroom.status.ai()
                                    player.isLocal -> I18n.battleroom.status.you()
                                    else -> I18n.battleroom.status.ready()
                                }
                                val selected = player.id in selectedIds
                                val interaction = if (multiSelect) {
                                    Modifier.toggleable(selected, role = Role.Checkbox, onValueChange = { checked ->
                                        selectedIds = if (checked) selectedIds + player.id else selectedIds - player.id
                                    })
                                } else {
                                    Modifier.combinedClickable(
                                        enabled = model.canConfigurePlayer(player.id),
                                        role = Role.Button,
                                        onLongClickLabel = I18n.battleroom.batch.select(),
                                        onLongClick = if (model.isHost) ({ selectPlayer(player.id) }) else null,
                                        onClick = { onAction(BattleRoomAction.SelectPlayer(player.id)) },
                                    )
                                }
                                PlayerTableRow(
                                    player = player,
                                    modifier = Modifier.testTag("battle-room-player:${player.id}"),
                                    multiSelect = multiSelect,
                                    selected = selected,
                                    statusDescription = status,
                                    interactionModifier = interaction,
                                    animatePress = enableAnimations && model.canConfigurePlayer(player.id),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun RoomChat(model: BattleRoomModel, onAction: (BattleRoomAction) -> Unit, modifier: Modifier) {
    val draft = rememberPageTextField("query")
    fun send() {
        val text = draft.text.toString().trim()
        if (text.isNotEmpty()) {
            onAction(BattleRoomAction.SendChat(text))
            draft.clearText()
        }
    }
    ChatPanel(
        lines = model.chatLines,
        players = model.players,
        draft = draft,
        onSend = ::send,
        title = I18n.battleroom.chat(),
        placeholder = I18n.battleroom.sendMessage(),
        emptyText = I18n.battleroom.emptyChat(),
        sendLabel = I18n.battleroom.send(),
        modifier = modifier.heightIn(min = 600.dp).testTag("battle-room-chat"),
        logTestTag = "battle-room-chat-log",
        inputTestTag = "battle-room-chat-input",
        sendTestTag = "battle-room-send",
    )
}
