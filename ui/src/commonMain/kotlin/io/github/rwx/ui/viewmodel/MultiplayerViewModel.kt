package io.github.rwx.ui.viewmodel

import io.github.rwx.app.EngineMultiplayerLobbyBackend
import io.github.rwx.app.MultiplayerLobbyBackend
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.ui.model.MultiplayerAction
import io.github.rwx.ui.model.MultiplayerLobbyKind
import io.github.rwx.ui.model.MultiplayerRoomItem
import io.github.rwx.ui.model.MultiplayerRoomListModel

class MultiplayerViewModel(private val onAction: (MultiplayerAction) -> Unit = {}) :
    StateViewModel<MultiplayerRoomListModel>(
        MultiplayerRoomListModel(
            "Multiplayer Rooms",
            MultiplayerLobbyKind.Original,
            emptyList()
        )
    ) {
    private var lastJoinByLobby: Map<MultiplayerLobbyKind, String> = emptyMap()

    fun setLastJoin(lobbyKind: MultiplayerLobbyKind, address: String) {
        val trimmed = address.trim()
        if (trimmed.isBlank() || cleared) return
        lastJoinByLobby = lastJoinByLobby + (lobbyKind to trimmed)
        publish(state.value.copy(lastJoinAddress = lastJoinByLobby[state.value.lobbyKind]))
    }

    fun clearLastJoin(lobbyKind: MultiplayerLobbyKind) {
        lastJoinByLobby = lastJoinByLobby - lobbyKind
        publish(state.value.copy(lastJoinAddress = lastJoinByLobby[state.value.lobbyKind]))
    }

    fun beginRefresh(kind: MultiplayerLobbyKind) {
        val current = state.value
        publish(
            current.copy(
                revision = current.revision + 1, lobbyKind = kind,
                rooms = if (kind == current.lobbyKind) current.rooms else emptyList(), isRefreshing = true,
                errorText = null, statusText = "Searching for rooms...", lastJoinAddress = lastJoinByLobby[kind]
            )
        )
    }

    fun updateRooms(
        rooms: List<MultiplayerRoomItem>,
        statusText: String = "",
        lobbyKind: MultiplayerLobbyKind = state.value.lobbyKind,
        isRefreshing: Boolean = false,
        errorText: String? = null
    ) {
        val current = state.value
        publish(
            current.copy(
                rooms = rooms.toList(), statusText = statusText, lobbyKind = lobbyKind,
                isRefreshing = isRefreshing, errorText = errorText, lastJoinAddress = lastJoinByLobby[lobbyKind],
                revision = current.revision + if (current.lobbyKind != lobbyKind) 1 else 0
            )
        )
    }

    fun dispatch(
        action: MultiplayerAction,
        lobbyKind: MultiplayerLobbyKind = state.value.lobbyKind,
        revision: Long = state.value.revision
    ) {
        if (!cleared) state.value.resolveAction(lobbyKind, revision, action)?.let(onAction)
    }

    private var backend: MultiplayerLobbyBackend = EngineMultiplayerLobbyBackend

    internal fun configure(backend: MultiplayerLobbyBackend) {
        this.backend = backend
    }


    var activeLobbyKind: MultiplayerLobbyKind = MultiplayerLobbyKind.Original
        private set

    fun roomById(roomId: String): MultiplayerRoomItem? {
        val state = state.value
        if (roomId.isBlank() || state.lobbyKind != activeLobbyKind || state.errorText != null) return null
        return state.rooms.firstOrNull { it.roomId == roomId }
    }

    fun requestRefresh() {
        val kind = activeLobbyKind
        beginRefresh(kind)
        try {
            val unavailable = backend.unavailableReason(kind)
            if (unavailable != null) {
                fail(kind, unavailable)
                return
            }
            backend.requestRefresh(kind)
            updateRooms(kind, isRefreshing = true)
        } catch (error: Exception) {
            reportFailure(kind, "refresh", error)
        } catch (error: LinkageError) {
            // An unavailable native transport must not cancel the frontend's coroutine scope.
            reportFailure(kind, "refresh", error)
        }
    }

    fun switchLobby(lobbyKind: MultiplayerLobbyKind) {
        // Selecting the active tab is not a new discovery attempt and must not hide an error.
        if (activeLobbyKind == lobbyKind) return
        activeLobbyKind = lobbyKind
        requestRefresh()
    }

    fun handleOriginalRoomListRefresh() = updateRooms(MultiplayerLobbyKind.Original)

    fun handleP2PRoomListRefresh() = updateRooms(MultiplayerLobbyKind.P2P)

    private fun updateRooms(kind: MultiplayerLobbyKind, isRefreshing: Boolean = false) {
        if (kind != activeLobbyKind) return
        try {
            val unavailable = backend.unavailableReason(kind)
            if (unavailable != null) {
                fail(kind, unavailable)
                return
            }
            val rooms = backend.readRooms(kind)
            updateRooms(
                rooms = rooms,
                statusText = when {
                    isRefreshing -> I18n.multiplayer.searching()
                    rooms.isEmpty() -> I18n.multiplayer.noRooms()
                    else -> ""
                },
                lobbyKind = kind,
                isRefreshing = isRefreshing,
            )
        } catch (error: Exception) {
            reportFailure(kind, "list read", error)
        } catch (error: LinkageError) {
            reportFailure(kind, "list read", error)
        }
    }

    private fun reportFailure(kind: MultiplayerLobbyKind, operation: String, error: Throwable) {
        logger.warn(error) { "${kind.label} room $operation failed" }
        fail(kind, unavailableMessage(kind, error.message ?: error.javaClass.simpleName))
    }

    private fun fail(kind: MultiplayerLobbyKind, message: String) {
        if (kind != activeLobbyKind) return
        // The visible list is also the authoritative join lookup: failures must not leave old rooms joinable.
        updateRooms(emptyList(), message, kind, errorText = message)
    }

    private fun unavailableMessage(kind: MultiplayerLobbyKind, detail: String): String =
        if (kind == MultiplayerLobbyKind.Original) "Original lobby unavailable: $detail" else "P2P unavailable: $detail"

}
