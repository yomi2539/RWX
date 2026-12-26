package io.github.rwx.p2p

import io.github.rwx.logger
import io.github.rwx.p2p.WebRtcTransferPipe.Companion.TRANSFER_PURPOSE_LABEL
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.SocketException
import java.nio.file.Path
import java.security.MessageDigest
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

internal class PeerRoomNetwork(
    private val config: P2PConfig.DhtConfig,
    private val identity: DhtIdentity,
    storage: Path,
    private val onRoom: (P2PRoomAdvertisement) -> Unit,
    private val onSignal: (SignalEnvelope) -> Unit,
    lanConfig: P2PConfig.LanConfig = P2PConfig.LanConfig(),
    stunServers: List<String> = WebRtcTunnelProxy.DEFAULT_ICE_SERVERS,
    private val gameVersion: Int = 0,
    private val onRoomRemoved: (String) -> Unit = {},
) : AutoCloseable {
    private data class Peer(val id: String, val address: InetSocketAddress, var lastSeen: Long,
        val validated: Boolean = false, val local: Boolean = false)
    private data class CachedRoom(val signed: SignedPeerRoom, val room: P2PRoomAdvertisement,
        val routes: MutableSet<InetSocketAddress> = ConcurrentHashMap.newKeySet())
    private data class Request(val peer: String?, val address: InetSocketAddress, val created: Long, val kind: String = "hello")
    private class Delivery(val encoded: String, val target: String, val roomId: String, val expires: Long) {
        var lastSent = 0L
    }
    private data class ClosingRoom(val signed: SignedPeerRoom, val until: Long)
    private val running = AtomicBoolean(true)
    private val codec = PeerPacketCodec(identity)
    private val socket = DatagramSocket(config.peerPort)
    private val peers = ConcurrentHashMap<String, Peer>()
    private val rooms = ConcurrentHashMap<String, CachedRoom>()
    private val requests = ConcurrentHashMap<String, Request>()
    private val deliveries = ConcurrentHashMap<String, Delivery>()
    private val seen = ConcurrentHashMap<String, Long>()
    private val candidates = PeerCandidateQueue((config.maxRooms * 4).coerceIn(1024, 32768))
    private val topics = RendezvousTopics(config)
    private val refreshRequested = AtomicBoolean(true)
    private var lastRefreshRequest = 0L
    private var lastCandidateProbe = 0L
    private var roomQueryCursor = 0
    private var roomTruncations = 0L
    private var peerEvictions = 0L
    private var lastCapacityWarning = 0L
    private val scheduler = Executors.newSingleThreadScheduledExecutor {
        Thread(it, "peer-room-refresh").apply { isDaemon = true }
    }
    private val handlers = ThreadPoolExecutor(1, 1, 0, TimeUnit.MILLISECONDS, ArrayBlockingQueue(128)) { work ->
        Thread(work, "peer-room-messages").apply { isDaemon = true }
    }
    private val stun = StunMappingDiscovery(stunServers, ::sendBytes, ::updatePublicEndpoint)
    private val lan = LanPeerDiscovery(lanConfig, identity, socket.localPort, ::discoverLanCandidate)
    private val mainline: MainlineRoomDiscovery
    private val publicEndpoints = ConcurrentHashMap<Int, PeerEndpoint>().apply {
        localPublicEndpoints().forEach { put(it.address().address.address.size, it) }
    }
    @Volatile private var hosted: SignedPeerRoom? = null
    @Volatile private var closing: ClosingRoom? = null
    private var lastCloseBroadcast = 0L
    private var lastHello = 0L
    private var lastPublish = 0L
    private var rateSecond = 0L
    private val sourceRates = HashMap<InetAddress, Int>()
    private var packets = 0

    init {
        try {
            mainline = MainlineRoomDiscovery(config, storage, identity, ::discoverCandidate, gameVersion)
            mainline.advertise(publicEndpoints.values.toList())
            Thread(::receive, "peer-room-udp").apply { isDaemon = true; start() }
            scheduler.scheduleWithFixedDelay({ runCatching { tick() }.onFailure {
                logger.warn(it) { "Peer discovery refresh failed" }
            } }, 0, 500, TimeUnit.MILLISECONDS)
        } catch (error: Exception) {
            socket.close(); stun.close(); lan.close(); scheduler.shutdownNow(); handlers.shutdownNow()
            throw error
        }
    }

    fun requestRefresh() {
        refreshRequested.set(true)
        lan.requestRefresh()
    }

    fun findRoom(id: String, timeoutMs: Long): P2PRoomAdvertisement? {
        requestRefresh()
        val deadline = System.currentTimeMillis() + timeoutMs
        do {
            rooms[id]?.room?.takeIf { it.type != "room_close" && !it.isExpired(System.currentTimeMillis()) }?.let { return it.copy() }
            if (!running.get()) return null
            Thread.sleep(100)
        } while (System.currentTimeMillis() < deadline)
        return null
    }

    fun signalingEndpoints(): List<String> = (lan.endpoints() + publicEndpoints.values)
        .distinct().take(8).map { it.signalingAddress() }

    fun hasLanRoutes(): Boolean = lan.hasRoutes()

    fun publish(room: P2PRoomAdvertisement) {
        val payload = P2PJson.encodeToString(P2PRoomAdvertisement.serializer(), room)
        val signed = SignedPeerRoom(identity.publicKey, payload, identity.signBytes(payload.toByteArray(Charsets.UTF_8)))
        signed.verify(System.currentTimeMillis())
        hosted = signed
        mainline.publish(room)
        cacheRoom(signed, null)
        broadcastRoom(signed)
    }

    fun closeRoom(room: P2PRoomAdvertisement) {
        val closed = room.copy(type = "room_close", seq = room.seq + 1, expiresAtMs = System.currentTimeMillis() + config.roomTtlMs)
        val payload = P2PJson.encodeToString(P2PRoomAdvertisement.serializer(), closed)
        val signed = SignedPeerRoom(identity.publicKey, payload, identity.signBytes(payload.toByteArray(Charsets.UTF_8)))
        hosted = null
        mainline.publish(null)
        closing = ClosingRoom(signed, System.currentTimeMillis() + 5000)
        cacheRoom(signed, null)
        broadcastRoom(signed)
    }

    fun sendSignal(envelope: SignalEnvelope) {
        require(envelope.isValid() && envelope.fromClientId == identity.fingerprint)
        val target = envelope.toClientId!!
        if (!running.get()) throw IOException("Peer discovery has been closed")
        if (deliveries.size >= 128) throw IOException("Peer signaling send queue is full")
        val signal = message("signal", target).copy(signal = envelope)
        val delivery = Delivery(codec.encode(signal), target, envelope.roomId!!, signal.expiresAt)
        deliveries[signal.id] = delivery
        deliver(delivery)
        if (signalRoutes(target, envelope.roomId!!).isEmpty()) requestRefresh()
    }

    fun cancelSignals() { deliveries.clear() }

    private fun signalRoutes(target: String, roomId: String): List<InetSocketAddress> {
        val direct = peers[target]?.takeIf { it.validated && accepts(it.address) }
        if (direct?.local == true) return listOf(direct.address)
        val cached = rooms[roomId]?.takeIf { it.room.hostClientId == target }?.routes.orEmpty().filter { route ->
            peers[target]?.let { it.validated && it.address == route } == true
        }
        return (listOfNotNull(direct?.address) + cached)
            .filter(::accepts).distinct().take(4)
    }

    private fun message(kind: String, recipient: String? = null) = PeerMessage(sender = identity.fingerprint,
        recipient = recipient, kind = kind)

    private fun discoverCandidate(address: InetSocketAddress) {
        if (!running.get() || !PeerEndpoint.from(address).isPublic() ||
            publicEndpoints.values.any { address == it.address() }) return
        candidates.offer(address, peers.values.firstOrNull { it.address == address }?.id, false, System.currentTimeMillis())
    }

    private fun discoverLanCandidate(address: InetSocketAddress, id: String) {
        if (!running.get() || !lan.isOnLink(address.address) || id == identity.fingerprint) return
        candidates.offer(address, id, true, System.currentTimeMillis())
    }

    private fun accepts(address: InetSocketAddress) = PeerEndpoint.from(address).isPublic() || lan.isOnLink(address.address)

    @Synchronized
    private fun admitPeer(id: String): Boolean {
        if (peers.containsKey(id) || peers.size < config.maxRooms + 64) return true
        val pinned = rooms.values.filter { it.room.type != "room_close" }.map { it.room.hostClientId }.toSet() +
            deliveries.values.map { it.target }
        val victim = peers.values.filter { it.id !in pinned }.minWithOrNull(
            compareBy<Peer> { it.validated }.thenBy { it.lastSeen }) ?: return false
        peers.remove(victim.id, victim)
        peerEvictions++
        return true
    }

    private fun rememberPeer(peer: Peer) {
        peers.compute(peer.id) { _, existing ->
            if (existing?.validated == true && accepts(existing.address) &&
                (!peer.validated || existing.local && !peer.local)) existing
            else peer
        }
        if (peer.validated) candidates.connected(peer.address, System.currentTimeMillis())
    }

    private fun requestRooms(peer: Peer) {
        if (requests.size >= 256 || requests.values.any { it.kind == "rooms" && it.peer == peer.id }) return
        val query = message("rooms", peer.id)
        requests[query.id] = Request(peer.id, peer.address, System.currentTimeMillis(), "rooms")
        sendMessage(query, peer.address)
    }

    private fun hello(address: InetSocketAddress, peer: String?) {
        if (requests.size >= 256 || requests.values.any { it.kind == "hello" && it.address == address }) return
        val hello = message("hello", peer)
        requests[hello.id] = Request(peer, address, System.currentTimeMillis())
        sendMessage(hello, address)
    }

    private fun localPublicEndpoints(): List<PeerEndpoint> = runCatching {
        NetworkInterface.getNetworkInterfaces().toList().filter { it.isUp }.flatMap { it.inetAddresses.toList() }
            .map { PeerEndpoint(it.hostAddress.substringBefore('%'), socket.localPort) }
            .filter { it.isPublic() }.distinctBy { it.address().address.address.size }
    }.getOrDefault(emptyList())

    private fun updatePublicEndpoint(family: Int, endpoint: PeerEndpoint?) {
        val value = endpoint ?: localPublicEndpoints().firstOrNull { it.address().address.address.size == family }
        val previous = if (value == null) publicEndpoints.remove(family) else publicEndpoints.put(family, value)
        if (previous != value) {
            mainline.advertise(publicEndpoints.values.toList())
        }
    }

    private fun receive() {
        val buffer = ByteArray(65507)
        while (running.get()) {
            val packet = DatagramPacket(buffer, buffer.size)
            try { socket.receive(packet) } catch (error: SocketException) {
                if (running.get()) logger.warn(error) { "Peer UDP receive failed" }
                break
            }
            val source = packet.socketAddress as InetSocketAddress
            if (!accepts(source)) continue
            val now = System.currentTimeMillis()
            if (rateSecond != now / 1000) { rateSecond = now / 1000; sourceRates.clear(); packets = 0 }
            if (++packets > 4000 || sourceRates.size >= 256 && source.address !in sourceRates) continue
            val count = (sourceRates[source.address] ?: 0) + 1
            sourceRates[source.address] = count
            if (count > 1000) continue
            val bytes = buffer.copyOf(packet.length)
            if (stun.accept(bytes, source, now)) continue
            val encoded = runCatching { codec.accept(source, bytes, now) }.getOrNull() ?: continue
            runCatching { handlers.execute { runCatching { handle(codec.verify(encoded), source) } } }
        }
    }

    private fun handle(value: PeerMessage, source: InetSocketAddress) {
        if (value.sender == identity.fingerprint || value.recipient != null && value.recipient != identity.fingerprint) return
        val now = System.currentTimeMillis()
        if (value.kind == "signal") {
            val signal = value.signal ?: return
            require(signal.isValid() && signal.fromClientId == value.sender && signal.toClientId == identity.fingerprint)
            if (signal.purpose == TRANSFER_PURPOSE_LABEL) {
                val key = DhtIdentity.decode(signal.signerKey!!, maximum = DhtIdentity.MAX_KEY_BYTES)
                val fingerprint = MessageDigest.getInstance("SHA-256").digest(key).joinToString("") { "%02x".format(it) }
                require(fingerprint == value.sender)
            }
            // Every retry is acknowledged; application delivery has a separate replay guard.
            sendMessage(message("ack", value.sender).copy(request = value.id), source)
            if (peers[value.sender]?.let { it.validated && it.address == source } != true &&
                requests.values.none { it.peer == value.sender && it.address == source }) hello(source, value.sender)
            onSignal(signal)
            return
        }
        if (value.kind == "ack") {
            val request = value.request ?: return
            deliveries[request]?.takeIf { it.target == value.sender }?.let { deliveries.remove(request, it) }
            return
        }
        val replayKey = "${value.sender}:${value.id}"
        if (seen.size >= 4096 && !seen.containsKey(replayKey)) return
        if (seen.putIfAbsent(replayKey, value.expiresAt) != null) return
        when (value.kind) {
            "hello" -> {
                if (!admitPeer(value.sender)) return
                val validated = peers[value.sender]?.let { it.validated && it.address == source } == true
                rememberPeer(Peer(value.sender, source, now, validated, lan.isOnLink(source.address)))
                sendMessage(message("hello_ack", value.sender).copy(request = value.id), source)
                if (validated) sendRooms(value.sender, source)
                if (!validated && requests.values.none { it.peer == value.sender && it.address == source }) hello(source, value.sender)
            }
            "hello_ack" -> {
                val request = requests.remove(value.request) ?: return
                if (request.kind != "hello" || request.address != source || request.peer != null && request.peer != value.sender ||
                    !admitPeer(value.sender)) return
                rememberPeer(Peer(value.sender, source, now, true, lan.isOnLink(source.address)))
                requestRooms(peers[value.sender]!!)
                hosted?.let { sendMessage(message("room", value.sender).copy(room = it), source) }
            }
            "rooms" -> if (peers[value.sender]?.let { it.validated && it.address == source } == true)
                sendRooms(value.sender, source, value.id)
            "rooms_empty" -> {
                val request = value.request?.let(requests::get) ?: return
                if (request.kind != "rooms" || request.peer != value.sender || request.address != source) return
                requests.remove(value.request)
                candidates.empty(source, now)
            }
            "room" -> {
                val ad = value.room ?: return
                if (peers[value.sender]?.let { it.validated && it.address == source } != true) return
                require(ad.verify(now).hostClientId == value.sender)
                requests.entries.removeIf { it.value.kind == "rooms" && it.value.peer == value.sender && it.value.address == source }
                cacheRoom(ad, source)
            }
        }
    }

    @Synchronized
    private fun cacheRoom(signed: SignedPeerRoom, source: InetSocketAddress?): P2PRoomAdvertisement? {
        val now = System.currentTimeMillis()
        val room = signed.verify(now)
        val id = room.roomId!!
        if (source != null && room.type != "room_close" && !topics.accepts(room, gameVersion)) {
            candidates.empty(source, now)
            rooms[id]?.takeIf { it.room.seq < room.seq }?.let {
                if (rooms.remove(id, it)) onRoomRemoved(id)
            }
            return null
        }
        val previous = rooms[id]
        if (previous != null && previous.room.seq > room.seq) return null
        if (previous != null && previous.room.seq == room.seq) {
            if (previous.signed != signed) return null
            source?.takeIf { previous.routes.size < 8 }?.let { previous.routes.add(it) }
            if (!previous.room.isLanRoom && source != null && isLanRoom(room, source)) {
                previous.room.isLanRoom = true
                onRoom(previous.room.copy())
            }
            return null
        }
        if (previous == null && rooms.size >= config.maxRooms) {
            val victim = rooms.entries.filter { it.value.room.hostClientId != identity.fingerprint &&
                deliveries.values.none { delivery -> delivery.roomId == it.key } }
                .maxWithOrNull(compareBy<Map.Entry<String, CachedRoom>> {
                    it.value.room.type == "room_close" || it.value.room.isExpired(now)
                }.thenBy { it.key })
            roomTruncations++
            if (now - lastCapacityWarning >= 60000) {
                lastCapacityWarning = now
                logger.warn { "Peer room cache capacity reached (${config.maxRooms}); retaining a stable bounded room list" }
            }
            if (victim == null || room.hostClientId != identity.fingerprint && victim.value.room.type != "room_close" &&
                !victim.value.room.isExpired(now) && id >= victim.key) return null
            rooms.remove(victim.key, victim.value)
            onRoomRemoved(victim.key)
        }
        val cached = CachedRoom(signed, room)
        room.isLanRoom = room.hostClientId == identity.fingerprint && lan.hasRoutes() ||
            source?.let { isLanRoom(room, it) } == true || previous?.routes?.any { isLanRoom(room, it) } == true
        source?.let { cached.routes.add(it) }
        cached.routes.addAll(previous?.routes.orEmpty().filter { route -> peers.values.any { it.address == route } })
        rooms[id] = cached
        if (source != null) {
            if (room.type == "room_close" && rooms.values.none {
                    it.room.hostClientId == room.hostClientId && it.room.type != "room_close" && !it.room.isExpired(now)
                }) candidates.closed(source, now) else candidates.connected(source, now)
        }
        if (room.type != "room_close") room.transfer!!.signalingEndpoints.forEach { value ->
            runCatching {
                val uri = java.net.URI(value)
                val endpoint = PeerEndpoint(uri.host.removePrefix("[").removeSuffix("]"), uri.port)
                if (endpoint.isPublic()) discoverCandidate(endpoint.address())
                else if (endpoint.isSignalingEndpoint() && lan.isOnLink(endpoint.address().address))
                    discoverLanCandidate(endpoint.address(), room.hostClientId!!)
            }
        }
        onRoom(room.copy())
        return room
    }

    private fun sendRooms(recipient: String, address: InetSocketAddress, request: String? = null) {
        val room = rooms.values.firstOrNull { it.signed == hosted && !it.room.isExpired(System.currentTimeMillis()) }
        if (room != null) sendMessage(message("room", recipient).copy(room = room.signed), address)
        else if (request != null) sendMessage(message("rooms_empty", recipient).copy(request = request), address)
    }

    private fun broadcastRoom(room: SignedPeerRoom) {
        peers.values.filter { it.validated }.forEach {
            sendMessage(message("room", it.id).copy(room = room), it.address)
        }
    }

    private fun tick() {
        if (!running.get()) return
        val now = System.currentTimeMillis()
        lan.tick(now)
        stun.tick(now)
        peers.entries.removeIf { now - it.value.lastSeen > 60_000 || !accepts(it.value.address) }
        rooms.entries.removeIf { it.value.room.isExpired(now) }
        rooms.values.forEach { cached ->
            cached.routes.removeIf { route -> !accepts(route) || peers.values.none { it.validated && it.address == route } }
            val local = cached.room.hostClientId == identity.fingerprint && lan.hasRoutes() ||
                cached.routes.any { isLanRoom(cached.room, it) }
            if (local != cached.room.isLanRoom) { cached.room.isLanRoom = local; onRoom(cached.room.copy()) }
        }
        requests.entries.filter { now - it.value.created > 10000 }.forEach { (id, request) ->
            if (requests.remove(id, request)) candidates.failed(request.address, now)
        }
        candidates.expire(now)
        if (now - lastCandidateProbe >= 1000) {
            lastCandidateProbe = now
            candidates.take(now, 4).forEach { candidate ->
                if (accepts(candidate.address)) hello(candidate.address, candidate.peer)
            }
        }
        if (now - lastRefreshRequest >= 5000 && refreshRequested.getAndSet(false)) {
            lastRefreshRequest = now
            val current = peers.values.filter { it.validated }.sortedBy { it.id }
            repeat(minOf(32, current.size)) {
                requestRooms(current[Math.floorMod(roomQueryCursor++, current.size)])
            }
        }
        seen.entries.removeIf { it.value < now }
        mainline.refresh()
        if (now - lastHello >= 15_000) {
            lastHello = now
            val needed = rooms.values.filter { it.room.type != "room_close" }.map { it.room.hostClientId }.toSet() +
                deliveries.values.map { it.target }
            peers.values.filter { it.id in needed }.forEach { hello(it.address, it.id) }
        }
        if (now - lastPublish >= 15_000) { lastPublish = now; hosted?.let { broadcastRoom(it) } }
        closing?.let {
            if (now >= it.until) closing = null
            else if (now - lastCloseBroadcast >= 1000) { lastCloseBroadcast = now; broadcastRoom(it.signed) }
        }
        deliveries.entries.removeIf { it.value.expires < now }
        deliveries.values.filter { now - it.lastSent >= 750 }.forEach(::deliver)
    }

    private fun deliver(value: Delivery) {
        value.lastSent = System.currentTimeMillis()
        signalRoutes(value.target, value.roomId).forEach { sendEncoded(value.encoded, it) }
    }

    private fun sendMessage(message: PeerMessage, address: InetSocketAddress) = sendEncoded(codec.encode(message), address)
    private fun sendEncoded(encoded: String, address: InetSocketAddress) {
        if (!running.get() || !accepts(address)) return
        codec.fragments(encoded).forEach { sendBytes(it, address) }
    }
    private fun sendBytes(bytes: ByteArray, address: InetSocketAddress) {
        if (running.get()) runCatching { socket.send(DatagramPacket(bytes, bytes.size, address)) }
    }

    fun discoveryStatistics(): Map<String, Long> = mainline.statistics() + mapOf(
        "candidateEvictions" to candidates.evictions, "peerEvictions" to peerEvictions, "roomTruncations" to roomTruncations)

    override fun close() {
        if (!running.getAndSet(false)) return
        hosted = null
        closing = null
        socket.close(); stun.close(); lan.close(); mainline.close()
        scheduler.shutdownNow(); handlers.shutdownNow()
        deliveries.clear(); peers.clear(); rooms.clear(); requests.clear(); seen.clear(); candidates.clear()
    }

    private fun isLanRoom(room: P2PRoomAdvertisement, route: InetSocketAddress) =
        peers[room.hostClientId]?.let { it.validated && it.address == route && lan.isOnLink(route.address) } == true
}
