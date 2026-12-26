package io.github.rwx.p2p

import io.github.rwx.logger
import lbms.plugins.mldht.DHTConfiguration
import lbms.plugins.mldht.kad.DHT
import lbms.plugins.mldht.kad.Key
import lbms.plugins.mldht.kad.messages.AbstractLookupRequest
import lbms.plugins.mldht.kad.messages.FindNodeResponse
import lbms.plugins.mldht.kad.tasks.PeerLookupTask
import lbms.plugins.mldht.kad.tasks.Task
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.Predicate

/** Only BEP-5 endpoints enter the public DHT; application messages stay between peers. */
internal class MainlineRoomDiscovery(
    private val config: P2PConfig.DhtConfig,
    storage: Path,
    identity: DhtIdentity,
    private val onPeer: (InetSocketAddress) -> Unit,
    gameVersion: Int = 0,
) : AutoCloseable {
    private val scheduler = Executors.newScheduledThreadPool(2) {
        Thread(it, "mainline-discovery").apply { isDaemon = true }
    }
    private val nodes = listOf(DHT(DHT.DHTtype.IPV4_DHT), DHT(DHT.DHTtype.IPV6_DHT))
    private val starters = Executors.newFixedThreadPool(2) {
        Thread(it, "mainline-bootstrap").apply { isDaemon = true }
    }
    private val active = AtomicBoolean(true)
    private class Flight(var task: Task? = null, var started: Long = System.currentTimeMillis())
    private val flights = ConcurrentHashMap<RendezvousSlot, Flight>()
    private val topics = RendezvousTopics(config)
    private val scanTopics = topics.scan(gameVersion)
    private val schedule = RendezvousSchedule(config, identity.fingerprint.take(8).toLong(16).toInt())
    @Volatile private var publishedTopics: Set<RendezvousTopic> = emptySet()
    private var lastUnavailable = 0L
    private var confirmedAnnouncements = 0L
    private var failedAnnouncements = 0L
    private var lookupFailures = 0L
    @Volatile private var advertisedEndpoints: List<PeerEndpoint> = emptyList()

    init {
        try {
            Files.createDirectories(storage)
            val baseId = storage.resolve("baseID.config")
            require(!Files.isSymbolicLink(baseId))
            Files.write(baseId, (identity.mainlineNodeId + "\n").toByteArray(Charsets.US_ASCII))
            nodes.forEach { node ->
                node.scheduler = scheduler
                node.addSiblings(nodes.filter { it !== node })
                val bootstrapCandidates = ConcurrentHashMap<InetSocketAddress, Long>()
                node.addIncomingMessageListener { _, response ->
                    // This library revision drops the first bootstrap response's candidates.
                    // Verify a bounded sample through normal RPC pings to seed its routing table.
                    if (active.get() && response is FindNodeResponse && node.node.numEntriesInRoutingTable < 8) {
                        val now = System.currentTimeMillis()
                        bootstrapCandidates.entries.removeIf { now - it.value > 60_000 }
                        response.getNodes(node.type)?.entries()?.limit(32)?.forEach { entry ->
                            val address = entry.address
                            if (bootstrapCandidates.size < 64 && PeerEndpoint.from(address).isPublic() &&
                                bootstrapCandidates.putIfAbsent(address, now) == null) {
                                scheduler.execute {
                                    if (active.get() && node.isRunning) node.addDHTNode(address.address.hostAddress, address.port)
                                }
                            }
                        }
                    }
                }
                starters.execute {
                    try {
                        if (active.get()) node.start(object : DHTConfiguration {
                            override fun isPersistingID() = true
                            override fun getStoragePath() = storage
                            override fun getListeningPort() = config.listeningPort
                            override fun noRouterBootstrap() = false
                            override fun allowMultiHoming() = false
                            override fun filterBindAddress(): Predicate<InetAddress> = Predicate { address ->
                                val raw = address.address
                                val fakeIp = raw.size == 4 && (raw[0].toInt() and 0xff) == 198 &&
                                    (raw[1].toInt() and 0xfe) == 18
                                val ula = raw.size == 16 && (raw[0].toInt() and 0xfe) == 0xfc
                                val carrierOverlay = raw.size == 4 && (raw[0].toInt() and 0xff) == 100 &&
                                    (raw[1].toInt() and 0xc0) == 0x40 && isOverlayInterface(address)
                                // Allow LAN/carrier NAT binds, but skip fake-IP, ULA and VPN/proxy overlay interfaces.
                                !address.isAnyLocalAddress && !address.isLoopbackAddress && !address.isLinkLocalAddress &&
                                    !address.isMulticastAddress && !fakeIp && !ula && !carrierOverlay
                            }
                        })
                        if (active.get() && node.isRunning) {
                            val deadline = System.currentTimeMillis() + 5000
                            while (active.get() && node.serverManager.allServers.isEmpty() &&
                                System.currentTimeMillis() < deadline) Thread.sleep(25)
                            node.serverManager.allServers.forEach { server ->
                                server.onEnqueue { call ->
                                    (call.request as? AbstractLookupRequest)?.let { request ->
                                        // An empty BEP-32 want list produces replies without nodes on public routers.
                                        request.setWant4(node.type == DHT.DHTtype.IPV4_DHT)
                                        request.setWant6(node.type == DHT.DHTtype.IPV6_DHT)
                                    }
                                }
                            }
                        }
                        if (!active.get()) node.stop()
                    } catch (error: Exception) {
                        if (active.get()) logger.warn(error) { "Mainline bootstrap could not start" }
                    } finally { if (!active.get()) runCatching { node.stop() } }
                }
            }
        } catch (error: Exception) {
            close()
            throw error
        }
    }

    @Synchronized
    fun advertise(endpoints: List<PeerEndpoint>) {
        val valid = endpoints.filter { it.isPublic() }.distinct()
        if (valid != advertisedEndpoints) {
            advertisedEndpoints = valid
            schedule.invalidatePublications()
        }
    }

    @Synchronized
    fun publish(room: P2PRoomAdvertisement?) {
        val next = room?.let(topics::publish)?.toSet().orEmpty()
        val removed = publishedTopics - next
        publishedTopics = next
        flights.entries.filter { it.key.topic in removed }.forEach { (slot, flight) ->
            if (flights.remove(slot, flight)) flight.task?.kill()
        }
        schedule.retain((scanTopics + next).flatMap { topic -> listOf(4, 16).map { RendezvousSlot(it, topic) } }.toSet())
    }

    internal fun runningNodes(): List<DHT> = nodes.filter { it.isRunning }

    @Synchronized
    fun refresh() {
        if (!active.get()) return
        val now = System.currentTimeMillis()
        flights.entries.filter { now - it.value.started >= 45000 }.forEach { (slot, flight) ->
            if (flights.remove(slot, flight)) {
                flight.task?.kill()
                if (flight.task is PeerLookupTask) {
                    schedule.lookupFinished(slot, now, false)
                    lookupFailures++
                } else {
                    schedule.announced(slot, now, false)
                    failedAnnouncements++
                }
                logger.warn { "Mainline operation timed out for ${slot.topic.id}" }
            }
        }
        val available = nodes.filter { it.isRunning }.mapNotNull { node ->
            node.serverManager.getRandomActiveServer(false)?.let { node to it }
        }
        val canPublish = available.any { [node, _] -> advertisedEndpoints.any { node.type.canUseAddress(it.address().address) } }
        if (now - lastUnavailable >= 60000 && (available.isEmpty() || publishedTopics.isNotEmpty() && !canPublish)) {
            lastUnavailable = now
            logger.info { if (available.isEmpty()) "Mainline discovery is waiting for an active UDP server"
                else "Mainline publication is waiting for a public UDP mapping; local discovery remains active" }
        }
        val scans = scanTopics.flatMap { topic -> available.map { [node, _] ->
            RendezvousSlot(if (node.type == DHT.DHTtype.IPV4_DHT) 4 else 16, topic)
        } }
        val publications = publishedTopics.flatMap { topic -> available.filter { [node, _] ->
            advertisedEndpoints.any { node.type.canUseAddress(it.address().address) }
        }.map { [node, _] -> RendezvousSlot(if (node.type == DHT.DHTtype.IPV4_DHT) 4 else 16, topic) } }.toSet()
        val slot = schedule.select(now, scans, publications, flights.keys.toSet()) ?: return
        val [node, server] = available.first { [node, _] ->
            (if (node.type == DHT.DHTtype.IPV4_DHT) 4 else 16) == slot.family
        }
        val flight = Flight()
        flights[slot] = flight
        try {
            val lookup = PeerLookupTask(server, node.node, Key(slot.topic.hash))
            flight.task = lookup
            lookup.setLowPriority(true)
            lookup.useCache(false)
            lookup.setNoSeeds(false)
            lookup.isNoAnnounce = false
            lookup.setResultHandler { _, item ->
                if (active.get()) onPeer(InetSocketAddress(item.inetAddress, item.port))
            }
            lookup.addListener { finishLookup(slot, flight, node, lookup) }
            node.taskManager.addTask(lookup)
        } catch (error: Exception) {
            flights.remove(slot, flight)
            schedule.lookupFinished(slot, now, false)
            lookupFailures++
            logger.warn(error) { "Mainline lookup could not start for ${slot.topic.id}" }
        }
    }

    @Synchronized
    private fun finishLookup(slot: RendezvousSlot, flight: Flight, node: DHT, lookup: PeerLookupTask) {
        if (!active.get() || flights[slot] !== flight) return
        val now = System.currentTimeMillis()
        val success = lookup.recvResponses > 0
        schedule.lookupFinished(slot, now, success)
        val endpoint = advertisedEndpoints.firstOrNull { node.type.canUseAddress(it.address().address) }
        if (!success || slot.topic !in publishedTopics || endpoint == null || !schedule.announcementDue(slot, now)) {
            flights.remove(slot, flight)
            if (!success) {
                lookupFailures++
                logger.warn { "Mainline lookup returned no responses for ${slot.topic.id}; retry has been scheduled" }
            }
            return
        }
        try {
            val observed = lookup.rpc.combinedPublicAddress.orElse(null)
            check(observed == null || observed == endpoint.address().address) { "DHT and signaling sockets report different public addresses" }
            check(lookup.announceCanidates.isNotEmpty()) { "Lookup returned no announcement tokens" }
            val announcement = node.announce(lookup, false, endpoint.port) ?: error("DHT could not enqueue the announcement")
            flight.task = announcement
            flight.started = now
            announcement.addListener {
                finishAnnouncement(slot, flight, endpoint, announcement.recvResponses)
            }
        } catch (error: Exception) {
            flights.remove(slot, flight)
            schedule.announced(slot, now, false)
            failedAnnouncements++
            logger.warn(error) { "Mainline announcement failed for ${slot.topic.id}; retry and other replicas remain enabled" }
        }
    }

    @Synchronized
    private fun finishAnnouncement(slot: RendezvousSlot, flight: Flight, endpoint: PeerEndpoint, responses: Int) {
        if (!active.get() || !flights.remove(slot, flight) || slot.topic !in publishedTopics) return
        if (endpoint !in advertisedEndpoints) { schedule.invalidatePublications(); return }
        val confirmed = responses > 0
        schedule.announced(slot, System.currentTimeMillis(), confirmed)
        if (confirmed) {
            confirmedAnnouncements++
            logger.debug { "Mainline announcement confirmed for ${slot.topic.id} by $responses nodes" }
        } else {
            failedAnnouncements++
            logger.warn { "Mainline announcement received no acknowledgements for ${slot.topic.id}; retry has been scheduled" }
        }
    }

    @Synchronized
    fun statistics(): Map<String, Long> = mapOf("activeOperations" to flights.size.toLong(),
        "confirmedAnnouncements" to confirmedAnnouncements, "failedAnnouncements" to failedAnnouncements,
        "lookupFailures" to lookupFailures)

    @Synchronized
    override fun close() {
        if (!active.getAndSet(false)) return
        flights.values.mapNotNull { it.task }.forEach { it.kill() }
        flights.clear()
        publishedTopics = emptySet()
        nodes.forEach { runCatching { it.stop() } }
        starters.shutdownNow()
        scheduler.shutdownNow()
    }

    private fun isOverlayInterface(address: InetAddress): Boolean {
        val name = runCatching { NetworkInterface.getByInetAddress(address)?.name }.getOrNull() ?: return false
        return OVERLAY_INTERFACE_PREFIXES.any { name.startsWith(it, ignoreCase = true) }
    }

    companion object {
        private val OVERLAY_INTERFACE_PREFIXES = listOf(
            "tailscale", "tun", "utun", "tap", "wg", "clash", "mihomo", "sing-box", "singbox"
        )
    }
}
