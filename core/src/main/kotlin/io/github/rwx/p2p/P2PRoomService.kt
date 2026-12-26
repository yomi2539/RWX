package io.github.rwx.p2p

import com.corrodinggames.rts.game.PlayerTeam
import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.network.GameModeType
import io.github.rwx.PlatformStorage
import io.github.rwx.PlatformBridge
import io.github.rwx.logger
import io.github.rwx.p2p.WebRtcTransferPipe.Companion.TRANSFER_PURPOSE_LABEL
import io.github.rwx.p2p.WebRtcTunnelProxy.Companion.GAME_PURPOSE_LABEL
import io.github.rwx.p2p.transfer.*
import io.github.rwx.session.SessionEventQueue
import org.koin.mp.KoinPlatform.getKoin
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class PreparedP2PPeer internal constructor(
    val room: P2PRoomAdvertisement,
    internal val exchange: WebRtcSignalExchange,
)

class P2PRoomService private constructor() : AutoCloseable {
    companion object {
        private val singleton by lazy { P2PRoomService() }
        @JvmStatic fun getInstance(): P2PRoomService = singleton
    }

    private val discoveredRooms = ConcurrentHashMap<String, P2PRoomAdvertisement>()
    private val scheduler = Executors.newScheduledThreadPool(2) { Thread(it, "peer-session").apply { isDaemon = true } }
    private var started = false
    private var closed = false
    @Volatile @JvmField var inLobby = false
    private var config = P2PConfigLoader.load()
    private var discovery: PeerRoomNetwork? = null
    private var lanMulticast: AutoCloseable? = null
    private var proxy = WebRtcTunnelProxy.create(config.webRtcProxy)
    private val localClientId: String get() = identity.fingerprint
    val identity: DhtIdentity by lazy {
        DhtIdentity.loadOrCreate(getKoin().get<PlatformStorage>().localDir.file.toPath())
    }
    private val transferSignals by lazy { TransferSignaling(identity, localClientId) }
    @Volatile private var hostedRoom: P2PRoomAdvertisement? = null
    @Volatile private var prepared: PreparedP2PPeer? = null
    @Volatile private var exchange: WebRtcSignalExchange? = null
    @Volatile private var activeEndpoints: List<String> = emptyList()
    @Volatile private var transferHandler: ((WebRtcTransferConnection, String) -> Unit)? = null
    private var lastPublish = 0L
    private var lastPublishedFingerprint: String? = null
    private var detectedMap: String? = null
    private var requiredFeatures: List<String> = emptyList()
    private var advertisedClientFeatures: List<String> = emptyList()

    @Synchronized
    fun startIfNeeded() {
        check(!closed) { "Peer discovery has been closed" }
        if (started) return
        config = P2PConfigLoader.load()
        proxy = WebRtcTunnelProxy.create(config.webRtcProxy)
        if (config.discovery.lan.enable) lanMulticast = runCatching {
            getKoin().get<PlatformBridge>().acquireLanMulticast()
        }.onFailure { logger.warn(it) { "Wi-Fi multicast reception could not be enabled" } }.getOrNull()
        try {
            discovery = PeerRoomNetwork(config.discovery.dht, identity,
                getKoin().get<PlatformStorage>().localDir.file.toPath().resolve("mainline-routing"),
                onRoom = { room ->
                    if (room.type == "room_close") discoveredRooms.remove(room.roomId)
                    else discoveredRooms.compute(room.roomId!!) { _, previous ->
                        if (previous == null || previous.seq <= room.seq) room else previous
                    }
                    refreshUi()
                },
                onSignal = { incoming -> exchange?.let { handleIncomingSignal(it, incoming) } },
                lanConfig = config.discovery.lan,
                stunServers = config.webrtcIceServers,
                gameVersion = GameEngine.getInstance()?.getVersionCode(true)
                    ?: io.github.rwx.AppMetadata.COMPATIBLE_CORE_VERSION_CODE,
                onRoomRemoved = { id -> discoveredRooms.remove(id); refreshUi() },
            )
        } catch (error: Exception) {
            lanMulticast?.close()
            lanMulticast = null
            throw error
        }
        scheduler.scheduleWithFixedDelay(::tick, 0, config.discovery.roomAnnounceIntervalMs, TimeUnit.MILLISECONDS)
        started = true
    }

    init {
        Runtime.getRuntime().addShutdownHook(Thread({ close() }, "peer-discovery-shutdown"))
    }

    @Synchronized
    override fun close() {
        if (closed) return
        closed = true
        try { stopSession() } finally {
            scheduler.shutdownNow()
            try { discovery?.close() } finally {
                lanMulticast?.close()
                lanMulticast = null
            }
            discovery = null
            discoveredRooms.clear()
        }
    }

    fun leaveLobby() { inLobby = false }
    fun setTransferHandler(handler: (WebRtcTransferConnection, String) -> Unit) { transferHandler = handler }

    fun hostCurrentServer(shareMods: Boolean = false) {
        startIfNeeded()
        val network = discovery!!
        val endpoints = network.signalingEndpoints()
        val engine = GameEngine.getInstance()
        val room = P2PRoomAdvertisement(roomId = "$localClientId-${UUID.randomUUID()}", hostClientId = localClientId,
            webrtcSignaling = "dht-udp", transfer = TransferAdvertisement(listOf(1), "webrtc-datachannel",
                identity.publicKey, endpoints, if (shareMods) "preparing" else "disabled"))
        updateRoom(room)
        synchronized(this) {
            clearExchange()
            hostedRoom = room
            prepared = null
            activeEndpoints = endpoints
            val current = WebRtcSignalExchange(room.roomId!!, localClientId)
            exchange = current
            try {
                proxy.startHostSide(room.roomId!!, localClientId, engine.settingsEngine.networkPort, currentIceServers()) {
                    send(current, it)
                }
                proxy.startTransferHost(room.roomId!!, localClientId, currentIceServers(), { send(current, it) }) { connection ->
                    val peer = transferSignals.peerIdentity(connection.sessionId)
                    val handler = transferHandler
                    if (peer == null || handler == null) connection.close()
                    else handler(wrap(connection), peer)
                }
                network.publish(room)
                engine.networkEngine.p2pSession = true
                discoveredRooms[room.roomId!!] = room
                lastPublish = System.currentTimeMillis()
                lastPublishedFingerprint = publishFingerprint(room)
            } catch (error: Exception) {
                stopSession()
                throw error
            }
        }
        refreshUi()
    }

    fun preparePeer(roomId: String): PreparedP2PPeer {
        startIfNeeded()
        val room = discovery!!.findRoom(roomId, config.webrtc.proxy.openTimeoutMs)?.copy()
            ?: throw TransferException(TransferErrorCode.ROOM_CLOSED)
        if (!room.isValid()) throw TransferException(TransferErrorCode.UNSUPPORTED_VERSION)
        synchronized(this) {
            if (hostedRoom != null || prepared != null) throw TransferException(TransferErrorCode.BUSY)
            val current = WebRtcSignalExchange(roomId, localClientId)
            clearExchange()
            exchange = current
            activeEndpoints = room.transfer!!.signalingEndpoints
            return PreparedP2PPeer(room, current).also { prepared = it }
        }
    }

    @Synchronized
    fun openTransfer(peer: PreparedP2PPeer): WebRtcTransferConnection {
        check(prepared === peer && peer.exchange.isActive())
        val id = UUID.randomUUID().toString()
        transferSignals.prepareClient(peer.room.roomId!!, id, peer.room.hostClientId!!, peer.room.transfer!!.hostKey!!)
        return try {
            wrap(proxy.openTransfer(peer.room.roomId!!, id, localClientId, peer.room.hostClientId!!, currentIceServers()) {
                send(peer.exchange, it)
            })
        } catch (error: Exception) {
            transferSignals.close(id)
            throw error
        }
    }

    @Synchronized
    fun connectPreparedPeer(peer: PreparedP2PPeer): String {
        check(prepared === peer && peer.exchange.isActive())
        val port = proxy.startClientSide(peer.room.roomId!!, localClientId, peer.room.hostClientId!!, currentIceServers()) {
            send(peer.exchange, it)
        }
        GameEngine.getInstance().networkEngine.p2pSession = true
        return "127.0.0.1:$port"
    }

    fun prepareJoin(roomId: String): String = connectPreparedPeer(preparePeer(roomId))

    @Synchronized
    fun cancelPeer(peer: PreparedP2PPeer) {
        if (prepared !== peer) return
        stopSession()
    }

    @Synchronized
    fun stopSession() {
        var failure: Throwable? = null
        fun cleanup(action: () -> Unit) {
            try {
                action()
            } catch (error: Throwable) {
                if (failure == null) failure = error else failure.addSuppressed(error)
            }
        }

        val room = hostedRoom
        cleanup { clearExchange() }
        room?.roomId?.let { discoveredRooms.remove(it) }
        cleanup { room?.roomId?.let(transferSignals::closeRoom) }
        cleanup { prepared?.room?.roomId?.let(transferSignals::closeRoom) }
        hostedRoom = null
        prepared = null
        lastPublishedFingerprint = null
        activeEndpoints = emptyList()
        cleanup { proxy.stop() }
        detectedMap = null
        requiredFeatures = emptyList()
        GameEngine.getInstance()?.networkEngine?.p2pSession = false
        cleanup { if (room != null) discovery?.closeRoom(room) }
        cleanup { refreshUi() }
        failure?.let { throw it }
    }

    fun hostedRoomId(): String? = hostedRoom?.roomId
    fun hostPassword(): String? = GameEngine.getInstance()?.networkEngine?.roomPassword
    fun hostIsJoinable(): Boolean = hostedRoom?.gameState == "battleroom"
    fun signalingEndpoints(): List<String> = activeEndpoints

    @Synchronized
    fun updateTransferAdvertisement(roomId: String, value: TransferAdvertisement) {
        val room = hostedRoom?.takeIf { it.roomId == roomId } ?: return
        room.transfer = value
        lastPublish = 0
    }

    fun requestRefresh() { startIfNeeded(); discovery?.requestRefresh(); scheduler.execute(::tick) }
    fun findRoom(roomId: String): P2PRoomAdvertisement? = discoveredRooms[roomId]
    fun getRooms(): ArrayList<P2PRoomAdvertisement> = discoveredRooms.values.filter { it.isValid() && !it.isExpired(System.currentTimeMillis()) }
        .sortedWith(compareBy<P2PRoomAdvertisement> { it.gameState ?: "" }.thenBy { it.createdBy ?: "" }).toCollection(ArrayList())

    @Synchronized
    fun currentMissingRequiredFeatureSummary(): String? {
        val room = hostedRoom ?: return null
        updateRoom(room)
        val supported = proxy.peerFeatureSnapshot()
        val missing = proxy.getConnectedPeerIds().mapNotNull { peer ->
            val missing = requiredFeatures.filterNot { it in supported[peer].orEmpty() }
            if (missing.isEmpty()) null else "${peer.take(8)}=${missing.joinToString(",")}"
        }
        return missing.takeIf { it.isNotEmpty() }?.joinToString("; ", "Missing client features: ")
    }

    private fun currentIceServers(): List<String> = config.webrtcIceServers
    private fun publishFingerprint(room: P2PRoomAdvertisement): String =
        P2PJson.encodeToString(P2PRoomAdvertisement.serializer(), room.copy(seq = 0, expiresAtMs = 0))

    private fun refreshUi() = SessionEventQueue.requestP2PRoomListRefresh()
    private fun clearExchange() {
        exchange?.close()
        exchange = null
        discovery?.cancelSignals()
    }

    private fun wrap(connection: WebRtcTransferConnection): WebRtcTransferConnection = object : WebRtcTransferConnection by connection {
        override fun close() { connection.close(); transferSignals.close(connection.sessionId) }
    }

    private fun send(current: WebRtcSignalExchange, signal: WebRtcTunnelProxy.Signal) {
        if (!current.isActive() || current.roomId != signal.roomId) return
        val envelope = if (signal.purpose == TRANSFER_PURPOSE_LABEL) transferSignals.encode(signal)
            else current.prepareOutgoing(signal, System.currentTimeMillis()) ?: return
        discovery?.sendSignal(envelope)
    }

    private fun handleIncomingSignal(
        current: WebRtcSignalExchange,
        envelope: SignalEnvelope,
    ) {
        current.receivePeer(envelope, System.currentTimeMillis(), handle = { incoming ->
            val remoteHost = prepared?.room?.hostClientId
            if (remoteHost != null && incoming.fromClientId != remoteHost) return@receivePeer
            if (hostedRoom == null && prepared == null) return@receivePeer
            if (incoming.purpose == GAME_PURPOSE_LABEL) proxy.handleSignal(incoming.toProxySignal())
            else transferSignals.decode(incoming, hostedRoom?.roomId)?.let(proxy::handleTransferSignal)
        }, onError = { logger.warn(it) { "Rejected invalid signaling message" } })
    }

    @Synchronized
    private fun tick() {
        try {
            val clientFeatures = FeatureIds.currentClientFeatures()
            if (clientFeatures != advertisedClientFeatures) {
                proxy.broadcastFeatureMessage(FeatureMessage(type = "capabilities", features = clientFeatures))
                advertisedClientFeatures = clientFeatures
            }
            val now = System.currentTimeMillis()
            discoveredRooms.entries.removeIf { it.value.isExpired(now) }
            hostedRoom?.let { room ->
                updateRoom(room)
                val fingerprint = publishFingerprint(room)
                if (fingerprint != lastPublishedFingerprint ||
                    now - lastPublish >= 15000L) {
                    lastPublish = now
                    lastPublishedFingerprint = fingerprint
                    discovery?.publish(room)
                }
            }
            if (inLobby) refreshUi()
        } catch (error: Exception) { logger.warn(error) { "Peer session update failed" } }
    }

    private fun activeModTitles(engine: GameEngine): List<String> {
        return try {
            val manager = engine.modManager
            val jvmIds = manager.jvmMods.mapNotNull { it.manifest.id }.toSet()
            manager.mods.asSequence()
                .filter { it.isEnabled }
                .filter { !it.isBuiltIn && !it.isCoreMod && it.id !in jvmIds }
                .map { it.displayTitle.replace('\n', ' ').replace('\r', ' ').trim() }
                .filter { it.isNotBlank() }
                .toList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun truncateModTitles(joined: String, maxChars: Int = 512): String {
        if (joined.length <= maxChars) return joined
        var end = maxChars
        if (joined[end - 1].isHighSurrogate()) end--
        return joined.substring(0, end)
    }

    private fun updateRoom(room: P2PRoomAdvertisement) {
        val engine = GameEngine.getInstance()
        val network = engine.networkEngine
        val map = network.selectedMapPath ?: engine.currentMapPath ?: network.roomSettings.mapPath
        if (map != detectedMap) {
            detectedMap = map
            requiredFeatures = MapFeatureDetector.requiredFeaturesForMap(map)
            proxy.broadcastMapFeatures(network.roomSettings.mapPath, requiredFeatures)
        }
        room.apply {
            type = "room_announce"
            createdBy = network.playerName?.take(256)
            gameVersionCode = engine.getVersionCode(true)
            gameVersionString = engine.getVersionName()
            requiresPassword = network.roomPassword != null
            mapPath = network.roomSettings.mapPath
            requiredFeatures = this@P2PRoomService.requiredFeatures.toMutableList()
            gameMode = network.roomSettings.gameModeType?.name ?: GameModeType.entries[0].name
            gameState = when {
                network.chatOnlyMode -> "chat"
                network.gameHasBeenStarted -> "ingame"
                network.roomSettings.roomLock -> "locked"
                else -> "battleroom"
            }
            currentPlayers = network.getPlayerCount()
            maxPlayers = PlayerTeam.TEAM_NEUTRAL
            val modTitles = activeModTitles(engine)
            hasMods = network.requireActiveMods && modTitles.isNotEmpty()
            modsRequired = if (hasMods) truncateModTitles(modTitles.joinToString(", ")) else ""
            webrtcSignaling = "dht-udp"
            webrtcIceServers = config.webrtcIceServers.toMutableList()
            transfer = transfer?.copy(signalingEndpoints = discovery!!.signalingEndpoints())
            activeEndpoints = transfer?.signalingEndpoints.orEmpty()
            seq++
            lastSeenTimeMs = System.currentTimeMillis()
            expiresAtMs = lastSeenTimeMs + config.discovery.dht.roomTtlMs
            isLanRoom = discovery!!.hasLanRoutes()
        }
    }
}
