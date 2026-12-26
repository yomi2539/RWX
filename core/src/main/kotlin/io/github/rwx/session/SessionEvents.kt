package io.github.rwx.session

import io.github.rwx.logger
import com.corrodinggames.rts.gameFramework.network.PasswordHandler
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean

fun interface FormDialogSubmitHandler {
    fun submit(values: Map<String, String>)
}

fun interface FormDialogInfoRowPressHandler {
    fun onPress()
}

data class FormDialogTextFieldRequest(
    val id: String,
    val label: String,
    val initialText: String = "",
    val hint: String = "",
)

data class FormDialogInfoRowRequest(
    val label: String,
    val value: String,
    val onPress: FormDialogInfoRowPressHandler? = null,
)

sealed interface SessionEvent {
    data class SteamLobbyJoinRequested(val lobbyId: Long) : SessionEvent
    data class SteamLobbyInvite(val lobbyId: Long, val friendName: String) : SessionEvent
    data object OriginalRoomListRefresh : SessionEvent
    data object P2PRoomListRefresh : SessionEvent
    data object BattleRoomRefresh : SessionEvent
    data object BattleRoomGameStarted : SessionEvent
    data object ResourceBrowserSearchCompleted : SessionEvent
    data object ResourceBrowserDownloadProgress : SessionEvent
    data object ResourceBrowserDownloadCompleted : SessionEvent
    data object MenuBackgroundReady : SessionEvent
    data object InGameExitRequested : SessionEvent
    data object InGameReturnToBattleRoomRequested : SessionEvent
    data object InGameSettingsRequested : SessionEvent
    data object InGameSaveRequested : SessionEvent
    data object InGameExportMapRequested : SessionEvent
    data object InGameSurrenderRequested : SessionEvent
    data class InGameChatRequested(val teamOnly: Boolean) : SessionEvent
    data object InGamePlayerListRequested : SessionEvent

    data object InGameModWindowRequested : SessionEvent
    data object InGameModWindowBackRequested : SessionEvent

    data class BattleRoomChatMessage(
        val text: String,
        /** Author team id used for the chat tint; -1 for system/no team (matches the engine's color arg). */
        val teamColorIndex: Int = -1,
    ) : SessionEvent

    /** The network layer closed the battle room (kicked, server shut down, connection lost). */
    data class BattleRoomClosed(
        val reason: String?,
        val message: String?,
    ) : SessionEvent

    data class MessageDialogRequested(
        val title: String,
        val message: String,
    ) : SessionEvent

    data class PasswordDialogRequested(
        val handler: PasswordHandler,
        val title: String,
        val prompt: String,
        val confirmButtonLabel: String,
        val cancelButtonLabel: String,
    ) : SessionEvent

    data class FormDialogRequested(
        val handler: FormDialogSubmitHandler,
        val title: String,
        val message: String,
        val fields: List<FormDialogTextFieldRequest>,
        val confirmButtonLabel: String,
        val cancelButtonLabel: String,
        val infoRows: List<FormDialogInfoRowRequest> = emptyList(),
    ) : SessionEvent
}

object SessionEventQueue {
    fun requestSteamLobbyJoin(lobbyId: Long) {
        if (lobbyId > 0) enqueue(SessionEvent.SteamLobbyJoinRequested(lobbyId))
    }

    fun requestSteamLobbyInvite(lobbyId: Long, friendName: String) {
        if (lobbyId > 0) enqueue(SessionEvent.SteamLobbyInvite(lobbyId, friendName))
    }

    private val debugSlickMenu = System.getenv("RWX_DEBUG_SLICK_MENU") == "1"
    private val pending = ConcurrentLinkedQueue<SessionEvent>()
    private val originalRoomListRefreshPending = AtomicBoolean(false)
    private val p2pRoomListRefreshPending = AtomicBoolean(false)
    private val battleRoomRefreshPending = AtomicBoolean(false)

    @Volatile
    private var eventObserver: ((SessionEvent) -> Unit)? = null

    init {
        preloadSingletonEvents()
    }

    private fun preloadSingletonEvents() {
        // Load nested singleton event classes before long-running game callbacks need them.
        arrayOf<SessionEvent>(
            SessionEvent.OriginalRoomListRefresh,
            SessionEvent.P2PRoomListRefresh,
            SessionEvent.BattleRoomRefresh,
            SessionEvent.BattleRoomGameStarted,
            SessionEvent.ResourceBrowserSearchCompleted,
            SessionEvent.ResourceBrowserDownloadProgress,
            SessionEvent.ResourceBrowserDownloadCompleted,
            SessionEvent.MenuBackgroundReady,
            SessionEvent.InGameExitRequested,
            SessionEvent.InGameReturnToBattleRoomRequested,
            SessionEvent.InGamePlayerListRequested,
            SessionEvent.InGameSettingsRequested,
            SessionEvent.InGameSaveRequested,
            SessionEvent.InGameExportMapRequested,
            SessionEvent.InGameSurrenderRequested,
            SessionEvent.InGameModWindowRequested,
            SessionEvent.InGameModWindowBackRequested,
        ).forEach { it.javaClass.name }
    }

    private fun enqueue(event: SessionEvent) {
        if (debugSlickMenu) {
            logger.debug {
                "RWX_DEBUG_SLICK_MENU SessionEventQueue.enqueue event=$event" +
                        " sizeBefore=${pending.size}" +
                        " thread=${Thread.currentThread().name}"
            }
        }
        pending.add(event)
        eventObserver?.let { handler ->
            runCatching {
                handler(event)
            }.onFailure { error ->
                logger.warn(error) { "Session event observer failed" }
            }
        }
    }

    fun setEventObserver(handler: ((SessionEvent) -> Unit)?) {
        eventObserver = handler
    }

    @JvmStatic
    fun requestOriginalRoomListRefresh() {
        enqueueSingleton(
            event = SessionEvent.OriginalRoomListRefresh,
            pendingFlag = originalRoomListRefreshPending,
        )
    }

    @JvmStatic
    fun requestP2PRoomListRefresh() {
        enqueueSingleton(
            event = SessionEvent.P2PRoomListRefresh,
            pendingFlag = p2pRoomListRefreshPending,
        )
    }

    @JvmStatic
    fun requestBattleRoomRefresh() {
        enqueueSingleton(
            event = SessionEvent.BattleRoomRefresh,
            pendingFlag = battleRoomRefreshPending,
        )
    }

    @JvmStatic
    fun requestBattleRoomGameStarted() {
        enqueue(SessionEvent.BattleRoomGameStarted)
    }

    fun requestResourceBrowserSearchCompleted() {
        enqueue(SessionEvent.ResourceBrowserSearchCompleted)
    }

    fun requestResourceBrowserDownloadProgress() {
        enqueue(SessionEvent.ResourceBrowserDownloadProgress)
    }

    fun requestResourceBrowserDownloadCompleted() {
        enqueue(SessionEvent.ResourceBrowserDownloadCompleted)
    }

    fun requestMenuBackgroundReady() {
        enqueue(SessionEvent.MenuBackgroundReady)
    }

    @JvmStatic
    fun requestInGameExit() {
        enqueue(SessionEvent.InGameExitRequested)
    }

    @JvmStatic
    fun requestInGameReturnToBattleRoom() {
        enqueue(SessionEvent.InGameReturnToBattleRoomRequested)
    }

    @JvmStatic
    fun requestInGameSettings() {
        enqueue(SessionEvent.InGameSettingsRequested)
    }

    @JvmStatic
    fun requestInGameSave() {
        enqueue(SessionEvent.InGameSaveRequested)
    }

    @JvmStatic
    fun requestInGameExportMap() {
        enqueue(SessionEvent.InGameExportMapRequested)
    }

    @JvmStatic
    fun requestInGameSurrender() {
        enqueue(SessionEvent.InGameSurrenderRequested)
    }

    @JvmStatic
    fun requestInGameChat(teamOnly: Boolean) {
        enqueue(SessionEvent.InGameChatRequested(teamOnly))
    }

    @JvmStatic
    fun requestInGamePlayerList() {
        enqueue(SessionEvent.InGamePlayerListRequested)
    }

    @JvmStatic
    fun requestInGameModWindow() {
        enqueue(SessionEvent.InGameModWindowRequested)
    }

    @JvmStatic
    fun requestInGameModWindowBack() {
        enqueue(SessionEvent.InGameModWindowBackRequested)
    }

    @JvmStatic
    fun appendBattleRoomChatMessage(text: String, teamColorIndex: Int = -1) {
        enqueue(SessionEvent.BattleRoomChatMessage(text, teamColorIndex))
    }

    @JvmStatic
    fun requestBattleRoomClosed(reason: String?, message: String?) {
        enqueue(
            SessionEvent.BattleRoomClosed(
                reason = reason?.takeIf { it.isNotBlank() },
                message = message?.takeIf { it.isNotBlank() },
            )
        )
    }

    @JvmStatic
    fun requestMessageDialog(title: String?, message: String?) {
        enqueue(
            SessionEvent.MessageDialogRequested(
                title = title?.takeIf { it.isNotBlank() } ?: "Message",
                message = message.orEmpty(),
            )
        )
    }

    @JvmStatic
    fun requestPasswordDialog(
        handler: PasswordHandler,
        title: String?,
        prompt: String?,
        confirmButtonLabel: String?,
        cancelButtonLabel: String?,
    ) {
        enqueue(
            SessionEvent.PasswordDialogRequested(
                handler = handler,
                title = title?.takeIf { it.isNotBlank() } ?: "Password Required",
                prompt = prompt?.takeIf { it.isNotBlank() } ?: "This server requires a password to join",
                confirmButtonLabel = confirmButtonLabel?.takeIf { it.isNotBlank() } ?: "OK",
                cancelButtonLabel = cancelButtonLabel?.takeIf { it.isNotBlank() } ?: "Cancel",
            )
        )
    }

    @JvmStatic
    fun requestFormDialog(
        title: String?,
        message: String?,
        fieldIds: Array<String>,
        labels: Array<String>,
        initialTexts: Array<String>,
        hints: Array<String>,
        confirmButtonLabel: String?,
        cancelButtonLabel: String?,
        handler: FormDialogSubmitHandler,
    ) {
        enqueueFormDialog(
            title = title,
            message = message,
            infoRows = emptyList(),
            fieldIds = fieldIds,
            labels = labels,
            initialTexts = initialTexts,
            hints = hints,
            confirmButtonLabel = confirmButtonLabel,
            cancelButtonLabel = cancelButtonLabel,
            handler = handler,
        )
    }

    private fun enqueueFormDialog(
        title: String?,
        message: String?,
        infoRows: List<FormDialogInfoRowRequest>,
        fieldIds: Array<String>,
        labels: Array<String>,
        initialTexts: Array<String>,
        hints: Array<String>,
        confirmButtonLabel: String?,
        cancelButtonLabel: String?,
        handler: FormDialogSubmitHandler,
    ) {
        val count = minOf(fieldIds.size, labels.size)
        val fields = (0 until count).map { index ->
            FormDialogTextFieldRequest(
                id = fieldIds[index],
                label = labels[index],
                initialText = initialTexts.getOrNull(index).orEmpty(),
                hint = hints.getOrNull(index).orEmpty(),
            )
        }
        enqueue(
            SessionEvent.FormDialogRequested(
                handler = handler,
                title = title?.takeIf { it.isNotBlank() } ?: "Input",
                message = message.orEmpty(),
                fields = fields,
                confirmButtonLabel = confirmButtonLabel?.takeIf { it.isNotBlank() } ?: "OK",
                cancelButtonLabel = cancelButtonLabel?.takeIf { it.isNotBlank() } ?: "Cancel",
                infoRows = infoRows,
            )
        )
    }

    fun drain(handler: (SessionEvent) -> Unit) {
        while (true) {
            val event = pending.poll() ?: break
            when (event) {
                SessionEvent.OriginalRoomListRefresh -> originalRoomListRefreshPending.set(false)
                SessionEvent.P2PRoomListRefresh -> p2pRoomListRefreshPending.set(false)
                SessionEvent.BattleRoomRefresh -> battleRoomRefreshPending.set(false)
                else -> Unit
            }
            if (debugSlickMenu) {
                logger.debug {
                    "RWX_DEBUG_SLICK_MENU SessionEventQueue.drain event=$event" +
                            " sizeAfter=${pending.size}" +
                            " thread=${Thread.currentThread().name}"
                }
            }
            handler(event)
        }
    }

    private fun enqueueSingleton(event: SessionEvent, pendingFlag: AtomicBoolean) {
        if (!pendingFlag.compareAndSet(false, true)) return
        enqueue(event)
    }
}
