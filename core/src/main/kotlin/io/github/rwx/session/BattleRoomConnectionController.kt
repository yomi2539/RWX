package io.github.rwx.session

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.network.SocketConnector
import io.github.rwx.logger
import io.github.rwx.steam.SteamLobbyConnection
import java.net.Socket

/** Owns connection attempts and their resources; engine access goes through the backend dispatcher. */
internal class BattleRoomConnectionController(
    private val postEngineCommand: (String, (GameEngine) -> Unit) -> Unit,
    private val connection: BattleRoomConnection = BattleRoomConnection(),
    private val createConnector: (String, Boolean, Runnable) -> SocketConnector = ::SocketConnector,
) {
    private val lifecycleLock = Any()

    val status: BattleRoomJoinState get() = connection.status
    val error: String? get() = connection.error
    val isJoining: Boolean get() = connection.isJoining

    fun startDirect(address: String, p2pSession: Boolean): Boolean {
        lateinit var attempt: RoomConnectionAttempt.Direct
        val connector = createConnector(address, true, Runnable {
            val connector = attempt.connector
            val error = connector.errorMessage
            if (error != null) {
                fail(attempt, "Connection failed: $error")
                return@Runnable
            }
            val socket = connector.connectedSocket
            if (socket == null) fail(attempt, "Connection failed: no socket returned")
            else deliver(attempt, socket)
        })
        attempt = RoomConnectionAttempt.Direct(connector, p2pSession)
        return start(attempt, connector::startConnection)
    }

    fun startSteam(steam: SteamLobbyConnection, lobbyId: Long): Boolean {
        val attempt = RoomConnectionAttempt.Steam(lobbyId, steam)
        return start(attempt) {
            steam.requestLobbyConnection(lobbyId) { result ->
                result.fold(
                    onSuccess = { socket -> deliver(attempt, socket) },
                    onFailure = { error -> fail(attempt, error.message ?: "Steam connection failed") },
                )
            }
        }
    }

    fun roomReady(socket: Socket) = connection.roomReady(socket)

    fun cancel() {
        synchronized(lifecycleLock) { release(connection.cancel()) }
    }

    fun clear() {
        synchronized(lifecycleLock) { release(connection.reset()) }
    }

    fun reportFailure(message: String) {
        synchronized(lifecycleLock) { release(connection.reportFailure(message)) }
    }

    private fun start(attempt: RoomConnectionAttempt, action: () -> Unit): Boolean = synchronized(lifecycleLock) {
        release(connection.begin(attempt))
        runCatching(action).fold(
            onSuccess = { true },
            onFailure = { error ->
                val message = when (attempt) {
                    is RoomConnectionAttempt.Direct -> "Connection failed: ${error.message ?: error.javaClass.simpleName}"
                    is RoomConnectionAttempt.Steam -> error.message ?: "Steam connection failed"
                }
                fail(attempt, message)
                false
            },
        )
    }

    private fun deliver(attempt: RoomConnectionAttempt, socket: Socket) {
        when (connection.deliver(attempt, socket)) {
            BattleRoomConnection.SocketDelivery.Accepted -> runCatching { install(attempt) }
                .onFailure { error -> fail(attempt, error.message ?: "Connection failed") }
            BattleRoomConnection.SocketDelivery.AlreadyOwned -> Unit
            BattleRoomConnection.SocketDelivery.Obsolete -> closeSocket(socket)
        }
    }

    private fun install(attempt: RoomConnectionAttempt) {
        postEngineCommand("connect battle room socket") { engine ->
            val pending = connection.pending(attempt) ?: return@postEngineCommand
            runCatching {
                val network = engine.networkEngine ?: error("Battle room network engine is unavailable")
                check(network.a(pending.socket)) { "Network engine rejected the connection" }
                network.p2pSession = (attempt as? RoomConnectionAttempt.Direct)?.p2pSession == true
                if (attempt is RoomConnectionAttempt.Steam) {
                    network.sendQueue.filter { it.socket === pending.socket }.forEach { it.isSteam = true }
                }
                BattleRoomRuntime.refreshNetworkState()
            }.onSuccess {
                if (!connection.engineAccepted(pending)) closeSocket(pending.socket)
            }.onFailure { error ->
                fail(attempt, "Connection failed: ${error.message ?: error.javaClass.simpleName}")
                closeSocket(pending.socket)
            }
        }
    }

    private fun fail(attempt: RoomConnectionAttempt, message: String) {
        synchronized(lifecycleLock) { connection.fail(attempt, message)?.let(::release) }
    }

    private fun release(previous: RoomConnectionState) {
        val attempt = previous.pendingAttempt ?: return
        val pendingSocket = previous.pendingSocket
        closeSocket(pendingSocket)
        when (attempt) {
            is RoomConnectionAttempt.Direct -> {
                attempt.connector.cancel()
                val socket = attempt.connector.connectedSocket
                if (socket !== pendingSocket) closeSocket(socket)
            }
            is RoomConnectionAttempt.Steam -> attempt.steam.cancelLobbyConnection()
        }
    }

    private fun closeSocket(socket: Socket?) {
        runCatching { socket?.close() }
            .onFailure { error -> logger.warn(error) { "Failed to close a pending battle room connection" } }
    }
}
