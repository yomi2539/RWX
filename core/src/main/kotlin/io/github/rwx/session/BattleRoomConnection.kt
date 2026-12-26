package io.github.rwx.session

import com.corrodinggames.rts.gameFramework.network.SocketConnector
import io.github.rwx.steam.SteamLobbyConnection
import java.net.Socket
import java.util.concurrent.atomic.AtomicReference

/** An attempt is an identity token; callbacks can only advance the attempt they belong to. */
internal sealed interface RoomConnectionAttempt {
    class Direct(val connector: SocketConnector, val p2pSession: Boolean) : RoomConnectionAttempt
    class Steam(val lobbyId: Long, val steam: SteamLobbyConnection) : RoomConnectionAttempt
}

internal sealed interface RoomConnectionState {
    data object Idle : RoomConnectionState
    data class Connecting(val attempt: RoomConnectionAttempt) : RoomConnectionState
    data class AwaitingEngine(val attempt: RoomConnectionAttempt, val socket: Socket) : RoomConnectionState
    data class AwaitingRoom(val attempt: RoomConnectionAttempt, val socket: Socket) : RoomConnectionState
    data class Connected(val attempt: RoomConnectionAttempt, val socket: Socket) : RoomConnectionState
    data class Failed(val message: String) : RoomConnectionState
    data object Cancelled : RoomConnectionState

    val pendingAttempt: RoomConnectionAttempt?
        get() = when (this) {
            is Connecting -> attempt
            is AwaitingEngine -> attempt
            is AwaitingRoom -> attempt
            else -> null
        }
    val pendingSocket: Socket?
        get() = when (this) {
            is AwaitingEngine -> socket
            is AwaitingRoom -> socket
            else -> null
        }
}

/** Connection resources belong to exactly one attempt until the engine accepts the socket. */
internal class BattleRoomConnection {
    enum class SocketDelivery { Accepted, AlreadyOwned, Obsolete }
    private val state = AtomicReference<RoomConnectionState>(RoomConnectionState.Idle)
    val snapshot: RoomConnectionState get() = state.get()
    val status: BattleRoomJoinState
        get() = when (val current = snapshot) {
            RoomConnectionState.Idle -> BattleRoomJoinState.Idle
            is RoomConnectionState.Connecting -> BattleRoomJoinState.Connecting
            is RoomConnectionState.AwaitingEngine -> BattleRoomJoinState.AwaitingEngine
            is RoomConnectionState.AwaitingRoom -> BattleRoomJoinState.AwaitingRoom
            is RoomConnectionState.Connected -> BattleRoomJoinState.Connected
            is RoomConnectionState.Failed -> BattleRoomJoinState.Failed(current.message)
            RoomConnectionState.Cancelled -> BattleRoomJoinState.Cancelled
        }
    val isJoining: Boolean
        get() = when (snapshot) {
            is RoomConnectionState.Connecting, is RoomConnectionState.AwaitingEngine, is RoomConnectionState.AwaitingRoom -> true
            else -> false
        }
    val error: String? get() = (snapshot as? RoomConnectionState.Failed)?.message

    fun begin(attempt: RoomConnectionAttempt): RoomConnectionState =
        state.getAndSet(RoomConnectionState.Connecting(attempt))

    fun deliver(attempt: RoomConnectionAttempt, socket: Socket): SocketDelivery {
        while (true) {
            when (val current = snapshot) {
                is RoomConnectionState.Connecting -> {
                    if (current.attempt !== attempt) return SocketDelivery.Obsolete
                    if (state.compareAndSet(current, RoomConnectionState.AwaitingEngine(attempt, socket))) return SocketDelivery.Accepted
                }
                is RoomConnectionState.AwaitingEngine -> return if (current.attempt === attempt && current.socket === socket) {
                    SocketDelivery.AlreadyOwned
                } else SocketDelivery.Obsolete
                is RoomConnectionState.AwaitingRoom -> return if (current.attempt === attempt && current.socket === socket) {
                    SocketDelivery.AlreadyOwned
                } else SocketDelivery.Obsolete
                is RoomConnectionState.Connected -> return if (current.attempt === attempt && current.socket === socket) {
                    SocketDelivery.AlreadyOwned
                } else SocketDelivery.Obsolete
                else -> return SocketDelivery.Obsolete
            }
        }
    }

    fun pending(attempt: RoomConnectionAttempt): RoomConnectionState.AwaitingEngine? =
        (snapshot as? RoomConnectionState.AwaitingEngine)?.takeIf { it.attempt === attempt }

    fun engineAccepted(pending: RoomConnectionState.AwaitingEngine): Boolean =
        state.compareAndSet(pending, RoomConnectionState.AwaitingRoom(pending.attempt, pending.socket))

    fun roomReady(socket: Socket) {
        val pending = snapshot as? RoomConnectionState.AwaitingRoom ?: return
        if (pending.socket !== socket) return
        state.compareAndSet(pending, RoomConnectionState.Connected(pending.attempt, pending.socket))
    }

    fun fail(attempt: RoomConnectionAttempt, message: String): RoomConnectionState? {
        while (true) {
            val current = snapshot
            val owner = current.pendingAttempt ?: return null
            if (owner !== attempt) return null
            if (state.compareAndSet(current, RoomConnectionState.Failed(message))) return current
        }
    }

    fun cancel(): RoomConnectionState = state.getAndSet(RoomConnectionState.Cancelled)
    fun reset(): RoomConnectionState = state.getAndSet(RoomConnectionState.Idle)
    fun reportFailure(message: String): RoomConnectionState = state.getAndSet(RoomConnectionState.Failed(message))
}
