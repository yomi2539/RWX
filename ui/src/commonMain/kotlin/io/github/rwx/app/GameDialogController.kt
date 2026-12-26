package io.github.rwx.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.corrodinggames.rts.gameFramework.local.Locale
import io.github.rwx.geometry.Viewport
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.session.GameSession
import io.github.rwx.session.SessionEvent
import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.component.ChatPanel
import io.github.rwx.ui.component.PlayerTableHeader
import io.github.rwx.ui.component.PlayerTableRow
import io.github.rwx.ui.generated.resources.Res
import io.github.rwx.ui.generated.resources.map
import io.github.rwx.ui.viewmodel.DialogViewModel
import io.github.rwx.ui.viewmodel.LoadingDialogViewModel
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.*
import io.github.rwx.ui.Corners
import io.github.rwx.ui.LocalColorScheme
import io.github.rwx.ui.Spacing
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.milliseconds

internal class GameDialogController(
    private val gameSession: GameSession,
    private val dialogViewModel: DialogViewModel,
    private val loadingDialogViewModel: LoadingDialogViewModel,
    private val currentState: () -> AppFlowState,
    private val viewport: () -> Viewport,
    private val showUnavailableDialog: (String) -> Unit
) {
    fun showDialogOverGame(dialog: Dialog) {
        val state = currentState()
        val shouldOverlayGameCanvas = state is AppFlowState.Playing

        fun restoreGameCanvas() {
            if (currentState() is AppFlowState.Playing) {
                gameSession.setGameVisible(
                    true,
                    viewport(),
                    uiOverlay = UiRegistry.hasActiveHudLayers(),
                    pausedBackground = false,
                )
            }
        }

        fun DialogButton.restoreGameAfterPress(): DialogButton {
            if (!shouldOverlayGameCanvas) return this
            return copy(
                onPress = if (onInputPress == null && onFormPress == null) {
                    {
                        try {
                            onPress?.invoke()
                        } finally {
                            restoreGameCanvas()
                        }
                        Unit
                    }
                } else {
                    onPress
                },
                onInputPress = onInputPress?.let { original ->
                    { input: String ->
                        try {
                            original(input)
                        } finally {
                            restoreGameCanvas()
                        }
                    }
                },
                onFormPress = onFormPress?.let { original ->
                    { values: Map<String, String> ->
                        try {
                            original(values)
                        } finally {
                            restoreGameCanvas()
                        }
                    }
                },
            )
        }

        if (shouldOverlayGameCanvas) {
            gameSession.setGameVisible(true, viewport(), uiOverlay = true, pausedBackground = true)
        }
        dialogViewModel.show(
            dialog.copy(buttons = dialog.buttons.map { it.restoreGameAfterPress() })
        )
    }

    fun showLegacyMessageDialog(event: SessionEvent.MessageDialogRequested) {
        showDialogOverGame(
            Dialog(
                title = event.title,
                message = event.message,
                buttons = listOf(DialogButton(I18n.common.ok())),
            )
        )
    }

    fun showLegacyPasswordDialog(event: SessionEvent.PasswordDialogRequested) {
        val loadingDialogSuspended = loadingDialogViewModel.suspendCurrent()
        showDialogOverGame(
            Dialog(
                title = event.title,
                message = event.prompt,
                textInput = DialogTextInput(hint = event.title),
                dismissButtonIndex = 1,
                buttons = listOf(
                    DialogButton(
                        label = event.confirmButtonLabel,
                        onInputPress = { input ->
                            runCatching {
                                event.handler.submitPassword(input)
                            }.onFailure { error ->
                                logger.warn(error) { "Legacy password dialog submit failed" }
                                showUnavailableDialog("Unable to submit input: ${error.message ?: error.javaClass.simpleName}")
                            }.also {
                                loadingDialogSuspended?.let(loadingDialogViewModel::resume)
                            }
                        },
                    ),
                    DialogButton(
                        label = event.cancelButtonLabel,
                        onPress = {
                            runCatching {
                                event.handler.cancelPasswordEntry()
                            }.onFailure { error ->
                                logger.warn(error) { "Legacy password dialog cancel failed" }
                            }.also {
                                loadingDialogSuspended?.let(loadingDialogViewModel::resume)
                            }
                        },
                    ),
                ),
            )
        )
    }

    fun showLegacyFormDialog(event: SessionEvent.FormDialogRequested) {
        showDialogOverGame(
            Dialog(
                title = event.title,
                message = event.message,
                infoRows = event.infoRows.map { row ->
                    DialogInfoRow(
                        icon = Res.drawable.map,
                        label = row.label,
                        value = row.value,
                        onPress = row.onPress?.let { press -> { press.onPress() } },
                    )
                },
                form = event.fields.map { field ->
                    DialogFormField.Text(
                        id = field.id,
                        label = field.label,
                        initialText = field.initialText,
                        hint = field.hint,
                    )
                },
                buttons = listOf(
                    DialogButton(
                        label = event.confirmButtonLabel,
                        onFormPress = { values ->
                            runCatching {
                                event.handler.submit(values)
                            }.onFailure { error ->
                                logger.warn(error) { "Legacy form dialog submit failed" }
                                showUnavailableDialog("Unable to submit input: ${error.message ?: error.javaClass.simpleName}")
                            }
                        },
                    ),
                    DialogButton(event.cancelButtonLabel),
                ),
                scrollableForm = event.fields.size > 6,
            )
        )
    }

    fun showSaveGameDialog() {
        showDialogOverGame(
            Dialog(
                title = I18n.ingame.save.title(),
                message = I18n.ingame.save.message(),
                textInput = DialogTextInput(
                    initialText = "rwx_save",
                    hint = I18n.ingame.save.hint(),
                ),
                buttons = listOf(
                    DialogButton(
                        label = I18n.common.save(),
                        onInputPress = { name ->
                            val saveName = name.trim().ifBlank { "rwx_save" }
                            gameSession.requestSaveGame(saveName)
                        },
                    ),
                    DialogButton(I18n.common.cancel()),
                ),
            ),
        )
    }

    fun showExportMapDialog() {
        val initialName = defaultExportMapName()
        showDialogOverGame(
            Dialog(
                title = I18n.ingame.export.title(),
                message = I18n.ingame.export.message(),
                textInput = DialogTextInput(
                    initialText = initialName,
                    hint = I18n.ingame.export.hint(),
                ),
                buttons = listOf(
                    DialogButton(
                        label = "Export",
                        onInputPress = { name ->
                            val exportName = name.trim().ifBlank { initialName }
                            gameSession.requestExportMap(exportName)
                        },
                    ),
                    DialogButton(I18n.common.cancel()),
                ),
            ),
        )
    }

    fun showInGameChatDialog(teamOnly: Boolean) {
        showDialogOverGame(
            Dialog(
                title = if (teamOnly) I18n.ingame.chat.teamChat() else I18n.battleroom.chat(),
                message = "",
                content ={
                    val draft = rememberTextFieldState()
                    val lines by produceState(initialValue = gameSession.multiplayerChatHistory(), gameSession) {
                        while (true) {
                            value = gameSession.multiplayerChatHistory()
                            delay(300.milliseconds)
                        }
                    }
                    val players by produceState(initialValue = emptyList(),gameSession) {
                        while (true) {
                            value = gameSession.multiplayerPlayerList()
                            delay(500.milliseconds)
                        }
                    }

                    fun send() {
                        val text = draft.text.toString().trim()
                        if (text.isNotEmpty()) {
                            gameSession.requestChatMessage(text, teamOnly)
                            draft.clearText()
                        }
                    }
                    ChatPanel(
                        lines = lines,
                        players = players,
                        draft = draft,
                        onSend = ::send,
                        placeholder = I18n.ingame.chat.hint(),
                        emptyText = I18n.ingame.chat.empty(),
                        sendLabel = I18n.battleroom.send(),
                        modifier = Modifier.fillMaxWidth().height(320.dp).testTag("ingame-chat"),
                        logTestTag = "ingame-chat-log",
                        inputTestTag = "ingame-chat-input",
                        sendTestTag = "ingame-chat-send",
                    )
                },
                buttons = listOf(DialogButton(I18n.common.close())),
            ),
        )
    }

    fun showInGamePlayerListDialog() {
        showDialogOverGame(
            Dialog(
                title = I18n.battleroom.players(),
                message = "",
                content ={
                    val palette = LocalColorScheme.current.palette
                    fun currentPlayers() = gameSession.multiplayerPlayerList().map { player ->
                        player.copy(pingLabel = inGamePlayerPingSuffix(player.pingLabel).trim())
                    }
                    val players by produceState(initialValue = currentPlayers(), gameSession) {
                        while (true) {
                            value = currentPlayers()
                            delay(500.milliseconds)
                        }
                    }
                    Column(
                        Modifier.fillMaxWidth().testTag("ingame-players"),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                    ) {
                        if (players.isEmpty()) {
                            val shape = RoundedCornerShape(Corners.sm)
                            Box(
                                Modifier.fillMaxWidth().heightIn(min = 120.dp)
                                    .background(palette.surfaceSunken, shape)
                                    .border(1.dp, palette.borderSubtle, shape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    I18n.ingame.players.empty(),
                                    color = palette.textSecondary,
                                    modifier = Modifier.padding(Spacing.lg)
                                )
                            }
                        } else {
                            PlayerTableHeader()
                            players.forEach { player ->
                                key(player.id) {
                                    PlayerTableRow(
                                        player = player,
                                        modifier = Modifier.testTag("ingame-player:${player.id}"),
                                    )
                                }
                            }
                        }
                    }
                },
                buttons = listOf(DialogButton(I18n.battleroom.close())),
            )
        )
    }

    fun showExitGameDialog(onExit: () -> Unit) {
        val multiplayer = gameSession.runningMultiplayerExitInfo()
        val title = when {
            multiplayer?.isHost == true -> Locale.get("menus.ingame.multiplayerClose.title")
            multiplayer != null -> Locale.get("menus.ingame.multiplayerClose.titleDisconnect")
            else -> I18n.pausemenu.exitGame()
        }
        val message = when {
            multiplayer?.isHost == true -> Locale.get("menus.ingame.multiplayerClose.messageEndGame")
            multiplayer != null -> Locale.get("menus.ingame.multiplayerClose.messageDisconnect")
            else -> I18n.ingame.exit.message()
        }
        val exitLabel = when {
            multiplayer?.isHost == true -> Locale.get("menus.ingame.exitGame")
            multiplayer != null -> Locale.get("menus.ingame.multiplayerClose.disconnectButton")
            else -> I18n.mainmenu.exit()
        }
        val buttons = buildList {
            add(
                DialogButton(exitLabel) {
                    if (multiplayer != null) {
                        gameSession.disconnectRunningMultiplayer()
                    }
                    onExit()
                }
            )
            if (multiplayer?.isHost == true) {
                add(
                    DialogButton(Locale.get("menus.ingame.multiplayerClose.returnToBattleroom")) {
                        if (!gameSession.scheduleReturnToBattleRoom()) {
                            showUnavailableDialog("Unable to schedule return to battle room")
                        }
                    }
                )
            }
            add(DialogButton(I18n.common.cancel()) {
                if (!gameSession.isEngineGameLoaded()) {
                    if (multiplayer != null) {
                        gameSession.disconnectRunningMultiplayer()
                    }
                    onExit()
                }
            })
        }
        showDialogOverGame(
            Dialog(
                title = title,
                message = message,
                buttons = buttons,
            ),
        )
    }

    fun requestInGameOverlay(enqueue: () -> Unit) {

        enqueue()
        if (currentState() is AppFlowState.Playing) {
            gameSession.setGameVisible(true, viewport(), uiOverlay = true, pausedBackground = true)
        }
    }

    fun requestOverlayForQueuedEvent(event: SessionEvent) {
        if (!requiresGameOverlay(event)) return
        if (currentState() !is AppFlowState.Playing) return

        gameSession.setGameVisible(true, viewport(), uiOverlay = true, pausedBackground = true)
    }

    private fun defaultExportMapName(): String {
        val mapName = gameSession.currentMapDisplayName()
            ?.takeIf { it.isNotBlank() }
            ?: gameSession.runningMapPath()
                ?.substringAfterLast('/')
                ?.removeSuffix(".tmx")
                ?.replace('_', ' ')
                ?.takeIf { it.isNotBlank() }
            ?: "Map"
        val date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("d MMM yyyy"))
        return "New $mapName - $date".replace("  ", " ")
    }
}

internal fun requiresGameOverlay(event: SessionEvent): Boolean = when (event) {
    SessionEvent.InGameExitRequested,
    SessionEvent.InGameReturnToBattleRoomRequested,
    SessionEvent.InGameSettingsRequested,
    SessionEvent.InGameSaveRequested,
    SessionEvent.InGameExportMapRequested,
    SessionEvent.InGameSurrenderRequested,
    is SessionEvent.InGameChatRequested,
    is SessionEvent.SteamLobbyInvite,
    SessionEvent.InGamePlayerListRequested,
    SessionEvent.InGameModWindowRequested,
    is SessionEvent.MessageDialogRequested,
    is SessionEvent.PasswordDialogRequested,
    is SessionEvent.FormDialogRequested -> true

    else -> false
}

internal fun inGamePlayerPingSuffix(pingLabel: String): String {
    val label = pingLabel.trim()
    if (label.isEmpty()) return ""
    return if (label.toIntOrNull() != null) "  ${label}ms" else "  $label"
}
