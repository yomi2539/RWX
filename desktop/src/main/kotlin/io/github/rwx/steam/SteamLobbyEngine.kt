package io.github.rwx.steam

import com.codedisaster.steamworks.*
import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.network.NetworkConnection
import com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.session.SessionEventQueue
import java.io.IOException
import java.net.Socket
import java.nio.ByteBuffer
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicLong

/** Reuses the original engine's lobby lifecycle and network protocol.*/
internal class SteamLobbyEngine : DisabledSteamEngine(), SteamLobbyConnection {
    private val commands = ConcurrentLinkedQueue<() -> Unit>()
    private val roomEpoch = AtomicLong()
    private val joinEpoch = AtomicLong()
    private val peers = mutableMapOf<SteamID, SteamPeerSocket>()
    @Volatile private var hostingRequested = false
    @Volatile private var disposed = false
    private var activeLobby: SteamID? = null
    private var lobbyOwner: SteamID? = null
    private var creatingEpoch: Long? = null
    private var invitePending = false
    private var pendingJoin: LobbyJoin? = null
    private var receiveBuffer = ByteBuffer.allocateDirect(100_000)
    private val packetSize = IntArray(1)

    private val friends: SteamFriends = SteamFriends(object : SteamFriendsCallback {
        override fun onGameLobbyJoinRequested(lobby: SteamID, friend: SteamID) {
            SessionEventQueue.requestSteamLobbyJoin(SteamNativeHandle.getNativeHandle(lobby))
        }
    })
    private val matchmaking: SteamMatchmaking = SteamMatchmaking(object : SteamMatchmakingCallback {
        override fun onLobbyInvite(user: SteamID, lobby: SteamID, gameId: Long) {
            if (gameId != SteamBridge.STEAM_APP_ID.toLong()) return
            SessionEventQueue.requestSteamLobbyInvite(
                SteamNativeHandle.getNativeHandle(lobby), friends.getFriendPersonaName(user),
            )
        }

        override fun onLobbyCreated(result: SteamResult, lobby: SteamID) {
            val epoch = creatingEpoch
            creatingEpoch = null
            if (!hostingRequested || epoch != roomEpoch.get()) {
                if (result == SteamResult.OK) matchmaking.leaveLobby(lobby)
                maybeCreateLobby()
                return
            }
            if (result != SteamResult.OK) {
                hostingRequested = false
                invitePending = false
                reportError(I18n.steam.createFailed(result.toString()))
                return
            }
            activeLobby = lobby
            lobbyOwner = matchmaking.getLobbyOwner(lobby)
            SessionEventQueue.requestBattleRoomRefresh()
            if (invitePending) openInviteDialog()
        }

        override fun onLobbyEnter(lobby: SteamID, permissions: Int, blocked: Boolean, response: SteamMatchmaking.ChatRoomEnterResponse) {
            val join = pendingJoin
            if (join == null || join.lobby != lobby) {
                if (activeLobby != lobby) matchmaking.leaveLobby(lobby)
                return
            }
            pendingJoin = null
            if (join.epoch != joinEpoch.get()) {
                matchmaking.leaveLobby(lobby)
                return
            }
            if (blocked || response != SteamMatchmaking.ChatRoomEnterResponse.Success) {
                matchmaking.leaveLobby(lobby)
                join.complete(Result.failure(IOException(I18n.steam.joinFailed(response.toString()))))
                return
            }
            activeLobby = lobby
            lobbyOwner = matchmaking.getLobbyOwner(lobby)
            val owner = lobbyOwner
            if (owner == null || !owner.isValid) {
                leaveNativeLobby()
                join.complete(Result.failure(IOException(I18n.steam.joinFailed("Invalid lobby owner"))))
                return
            }
            join.complete(Result.success(socketFor(owner)))
        }

        override fun onLobbyKicked(lobby: SteamID, admin: SteamID, disconnected: Boolean) {
            if (activeLobby == lobby) leaveNativeLobby()
        }
    })
    private val networking: SteamNetworking = SteamNetworking(object : SteamNetworkingCallback {
        override fun onP2PSessionRequest(remote: SteamID) {
            if (isAllowedPeer(remote)) networking.acceptP2PSessionWithUser(remote)
        }

        override fun onP2PSessionConnectFail(remote: SteamID, error: SteamNetworking.P2PSessionError) {
            peers.remove(remote)?.close()
            logger.warn { "Steam peer connection failed: $error" }
        }
    })

    override val canInviteFriends: Boolean
        get() = !disposed && hostingRequested

    override fun init() = Unit
    override fun update(delta: Float) = Unit
    override fun isSteamDisabled(): Boolean = disposed
    override fun getPersonaName(): String? = if (disposed) null else friends.personaName

    override fun createLobby() {
        roomEpoch.incrementAndGet()
        hostingRequested = true
        submit { maybeCreateLobby() }
    }

    private fun maybeCreateLobby() {
        if (!hostingRequested || activeLobby != null || creatingEpoch != null) return
        creatingEpoch = roomEpoch.get()
        try {
            matchmaking.createLobby(SteamMatchmaking.LobbyType.FriendsOnly, 10)
        } catch (error: Exception) {
            creatingEpoch = null
            hostingRequested = false
            invitePending = false
            reportError(I18n.steam.createFailed(error.message.orEmpty()))
        }
    }

    override fun showInviteDialog() {
        submit {
            val network = GameEngine.getInstance()?.networkEngine
            if (!hostingRequested || network?.isServer != true || network.singleplayerServer) {
                reportError(I18n.steam.inviteRequiresHost())
            } else {
                invitePending = true
                if (activeLobby != null) openInviteDialog() else maybeCreateLobby()
            }
        }
    }

    private fun openInviteDialog() {
        val lobby = activeLobby ?: return
        invitePending = false
        friends.activateGameOverlayInviteDialog(lobby)
    }

    override fun requestLobbyConnection(lobbyId: Long, onConnected: (Result<Socket>) -> Unit) {
        val epoch = joinEpoch.incrementAndGet()
        submit {
            if (epoch != joinEpoch.get()) return@submit
            leaveNativeLobby()
            hostingRequested = false
            val lobby = SteamID.createFromNativeHandle(lobbyId)
            pendingJoin = LobbyJoin(lobby, epoch, onConnected)
            runCatching { matchmaking.joinLobby(lobby) }.onFailure { error ->
                pendingJoin = null
                onConnected(Result.failure(error))
            }
        }
    }

    override fun cancelLobbyConnection() {
        joinEpoch.incrementAndGet()
        submit {
            pendingJoin = null
            if (!hostingRequested) leaveNativeLobby()
        }
    }

    override fun stopLobby() {
        hostingRequested = false
        roomEpoch.incrementAndGet()
        joinEpoch.incrementAndGet()
        submit { leaveNativeLobby() }
    }

    private fun leaveNativeLobby() {
        pendingJoin = null
        invitePending = false
        activeLobby?.let(matchmaking::leaveLobby)
        activeLobby = null
        lobbyOwner = null
        val sockets = peers.values.toList()
        peers.clear()
        sockets.forEach { it.close() }
    }

    private fun isAllowedPeer(remote: SteamID): Boolean {
        val lobby = activeLobby ?: return false
        if (!hostingRequested) return remote == lobbyOwner
        val network = GameEngine.getInstance()?.networkEngine ?: return false
        if (!network.isServer || !network.networkGameActive || network.singleplayerServer) return false
        return (0 until matchmaking.getNumLobbyMembers(lobby)).any { matchmaking.getLobbyMemberByIndex(lobby, it) == remote }
    }

    private fun socketFor(remote: SteamID): SteamPeerSocket {
        peers[remote]?.takeUnless { it.isClosed }?.let { return it }
        lateinit var socket: SteamPeerSocket
        socket = SteamPeerSocket(
            send = { bytes ->
                submit {
                    if (peers[remote] !== socket || socket.isClosed) return@submit
                    val buffer = ByteBuffer.allocateDirect(bytes.size).apply { put(bytes); flip() }
                    val sent = try {
                        networking.sendP2PPacket(remote, buffer, SteamNetworking.P2PSend.Reliable, 0)
                    } catch (error: Exception) {
                        logger.warn(error) { "Unable to send Steam packet" }
                        false
                    }
                    if (!sent) socket.close()
                }
            },
            onClose = {
                submit {
                    if (peers[remote] === socket) peers.remove(remote)
                    if (peers[remote] == null) networking.closeP2PSessionWithUser(remote)
                }
            },
        )
        peers[remote] = socket
        return socket
    }

    private fun receivePackets() {
        repeat(128) {
            if (!networking.isP2PPacketAvailable(0, packetSize)) return
            if (packetSize[0] > receiveBuffer.capacity()) receiveBuffer = ByteBuffer.allocateDirect(packetSize[0])
            receiveBuffer.clear()
            val remote = SteamID()
            val count = networking.readP2PPacket(remote, receiveBuffer, 0)
            if (count <= 0 || !isAllowedPeer(remote)) return@repeat
            var socket = peers[remote]?.takeUnless { it.isClosed }
            if (socket == null) {
                if (!hostingRequested) return@repeat
                socket = socketFor(remote)
                val network = GameEngine.getInstance().networkEngine
                val connection = NetworkConnection(network, socket)
                try {
                    connection.isSteam = true
                    connection.startWorkers()
                    network.sendQueue.add(connection)
                    network.sendPlayerUpdateNow()
                } catch (error: IOException) {
                    socket.close()
                    logger.warn(error) { "Unable to accept Steam peer" }
                    return@repeat
                }
            }
            receiveBuffer.position(0)
            socket.receive(ByteArray(count).also(receiveBuffer::get))
        }
    }

    fun pump() {
        if (disposed) return
        repeat (256) {
            val command = commands.poll() ?: return@repeat
            runCatching(command).onFailure { error ->
                logger.warn(error) { "Steam lobby command failed" }
                pendingJoin?.let { join ->
                    pendingJoin = null
                    join.complete(Result.failure(error))
                } ?: reportError(I18n.steam.operationFailed(error.message.orEmpty()))
            }
        }
        runCatching { receivePackets() }.onFailure { error ->
            logger.warn(error) { "Unable to receive Steam packets" }
            peers.values.toList().forEach { it.close() }
        }
    }

    fun dispose() {
        if (disposed) return
        disposed = true
        leaveNativeLobby()
        commands.clear()
        networking.dispose()
        matchmaking.dispose()
        friends.dispose()
    }

    private fun submit(command: () -> Unit) {
        if (!disposed) commands.add(command)
    }

    private fun reportError(message: String) = SessionEventQueue.requestMessageDialog(I18n.steam.title(), message)

    private data class LobbyJoin(val lobby: SteamID, val epoch: Long, val complete: (Result<Socket>) -> Unit)
}
