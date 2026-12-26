package io.github.rwx.p2p

import io.github.rwx.logger
import java.net.DatagramPacket
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.MulticastSocket
import java.net.NetworkInterface
import java.net.SocketException
import java.util.concurrent.atomic.AtomicBoolean

/** Beacons supply candidates only. Room and signal delivery uses the signed unicast handshake. */
internal class LanPeerDiscovery(
    private val config: P2PConfig.LanConfig,
    private val identity: DhtIdentity,
    private val peerPort: Int,
    private val onPeer: (InetSocketAddress, String) -> Unit,
) : AutoCloseable {
    private data class Binding(val network: NetworkInterface, val address: InetAddress,
        val prefix: Int, val broadcast: InetAddress?)
    private data class Sender(val binding: Binding, val socket: MulticastSocket)
    private data class Listener(val group: InetAddress, val socket: MulticastSocket,
        val memberships: MutableMap<Int, NetworkInterface> = HashMap())
    private val active = AtomicBoolean(config.enable)
    private val refreshRequested = AtomicBoolean(true)
    private val codec = PeerPacketCodec(identity)
    private val listeners = ArrayList<Listener>()
    private val senders = ArrayList<Sender>()
    @Volatile private var bindings: List<Binding> = emptyList()
    @Volatile private var routeAvailable = false
    private var lastInterfaces = 0L
    private var lastAnnounce = 0L

    init {
        if (config.enable) {
            for ([group, wildcard] in listOf("239.255.42.99" to "0.0.0.0", "ff12::7070:1" to "::")) {
                val socket = runCatching { MulticastSocket(null) }.getOrNull() ?: continue
                try {
                    socket.reuseAddress = true
                    socket.bind(InetSocketAddress(InetAddress.getByName(wildcard), config.discoveryPort))
                    val listener = Listener(InetAddress.getByName(group), socket)
                    listeners.add(listener)
                    Thread({ receive(listener) }, "lan-peer-discovery").apply { isDaemon = true; start() }
                } catch (error: Exception) {
                    socket.close()
                    logger.warn(error) { "Local peer discovery socket unavailable" }
                }
            }
            refreshInterfaces()
        }
    }

    fun requestRefresh() { refreshRequested.set(true) }

    fun hasRoutes(): Boolean = routeAvailable

    fun endpoints(): List<PeerEndpoint> =
        bindings.asSequence().map { PeerEndpoint.from(InetSocketAddress(it.address, peerPort)) }
            .filter { it.isSignalingEndpoint() }.distinct().sortedBy { ':' in it.host }.take(4).toList()

    fun isOnLink(address: InetAddress): Boolean {
        if (!active.get() || !PeerEndpoint.from(InetSocketAddress(address, peerPort)).isUnicast()) return false
        val remote = address.address
        return bindings.any { binding ->
            val local = binding.address.address
            if (local.size != remote.size || binding.prefix !in 1..(local.size * 8)) return@any false
            if (address is Inet6Address && address.isLinkLocalAddress && address.scopeId != 0 &&
                address.scopeId != binding.network.index) return@any false
            val fullBytes = binding.prefix / 8
            val remaining = binding.prefix % 8
            val subnetHost = if (remote.size == 4 && binding.prefix <= 30) {
                val value = remote.fold(0L) { accumulated, byte -> (accumulated shl 8) or (byte.toInt() and 0xff).toLong() }
                val mask = (1L shl (32 - binding.prefix)) - 1
                value and mask != 0L && value and mask != mask
            } else true
            (0 until fullBytes).all { local[it] == remote[it] } &&
                (remaining == 0 || (local[fullBytes].toInt() xor remote[fullBytes].toInt()) and
                    (0xff shl (8 - remaining)) == 0) &&
                subnetHost && (remote.size != 4 || binding.broadcast?.address?.contentEquals(remote) != true)
        }
    }

    @Synchronized
    fun tick(now: Long) {
        if (!active.get()) return
        if (now - lastInterfaces >= 5000) { lastInterfaces = now; refreshInterfaces() }
        if (!refreshRequested.getAndSet(false) && now - lastAnnounce < config.announceIntervalMs) return
        lastAnnounce = now
        for ((val binding, val socket) in senders) {
            val endpoint = PeerEndpoint.from(InetSocketAddress(binding.address, peerPort))
            val beacon = codec.encode(PeerMessage(sender = identity.fingerprint, kind = "lan_hello", endpoint = endpoint))
            val group = if (binding.address is Inet4Address) InetAddress.getByName("239.255.42.99")
                else Inet6Address.getByAddress(null, InetAddress.getByName("ff12::7070:1").address, binding.network.index)
            val targets = listOfNotNull(group.takeIf { binding.network.supportsMulticast() }, binding.broadcast).distinct()
            val fragments = codec.fragments(beacon)
            for (target in targets) for (bytes in fragments) runCatching {
                socket.send(DatagramPacket(bytes, bytes.size, InetSocketAddress(target, config.discoveryPort)))
            }
        }
    }

    private fun refreshInterfaces() {
        val available = runCatching {
            NetworkInterface.getNetworkInterfaces().toList().filter { network ->
                network.isUp && !network.isLoopback && !network.isPointToPoint &&
                    network.inetAddresses.toList().none { address ->
                        val bytes = address.address
                        bytes.size == 4 && (bytes[0].toInt() and 0xff == 198 && bytes[1].toInt() and 0xfe == 18 ||
                            bytes[0].toInt() and 0xff == 100 && bytes[1].toInt() and 0xc0 == 0x40)
                    }
            }.flatMap { network -> network.interfaceAddresses.mapNotNull { binding ->
                val rawAddress = binding.address ?: return@mapNotNull null
                val address = if (rawAddress is Inet6Address && rawAddress.isLinkLocalAddress)
                    Inet6Address.getByAddress(null, rawAddress.address, network.index) else rawAddress
                if (!PeerEndpoint.from(InetSocketAddress(address, peerPort)).isUnicast() ||
                    binding.networkPrefixLength.toInt() !in 1..(address.address.size * 8)) return@mapNotNull null
                val prefix = binding.networkPrefixLength.toInt()
                val broadcast = binding.broadcast?.takeUnless { it.isAnyLocalAddress } ?: if (address is Inet4Address && prefix <= 30) {
                    val bytes = address.address
                    InetAddress.getByAddress(ByteArray(4) { index ->
                        (bytes[index].toInt() or (0xff ushr (prefix - index * 8).coerceIn(0, 8))).toByte()
                    })
                } else null
                Binding(network, address, prefix, broadcast)
            } }
        }.getOrElse { return }
        bindings = available
        for ((val group, val socket, val memberships) in listeners) {
            val networks = available.asSequence().filter { (it.address is Inet4Address) == (group is Inet4Address) }
                .map { it.network }.filter { it.supportsMulticast() }.distinctBy { it.index }.associateBy { it.index }
            memberships.entries.removeIf { [index, network] ->
                if (index in networks) false else {
                    runCatching { socket.leaveGroup(InetSocketAddress(group, config.discoveryPort), network) }
                    true
                }
            }
            for ([index, network] in networks) if (index !in memberships) runCatching {
                socket.joinGroup(InetSocketAddress(group, config.discoveryPort), network)
                memberships[index] = network
            }
        }
        val groups = available.groupBy { it.network.index to (it.address is Inet4Address) }
        fun key(binding: Binding) = Triple(binding.network.index, binding.address, binding.prefix)
        senders.removeIf { (val binding, val socket) ->
            if (available.any { key(it) == key(binding) } && !socket.isClosed) false
            else { socket.close(); true }
        }
        for ([group, addresses] in groups) if (senders.none {
                it.binding.network.index == group.first && (it.binding.address is Inet4Address) == group.second }) {
            for (binding in addresses.sortedBy { !it.address.isLinkLocalAddress }) {
                val socket = runCatching { MulticastSocket(null) }.getOrNull() ?: continue
                try {
                    socket.bind(InetSocketAddress(binding.address, 0))
                    if (binding.network.supportsMulticast()) socket.networkInterface = binding.network
                    socket.timeToLive = 1
                    socket.broadcast = true
                    senders.add(Sender(binding, socket))
                    refreshRequested.set(true)
                    break
                } catch (_: Exception) { socket.close() }
            }
        }
        routeAvailable = senders.any { sender -> listeners.any {
            (it.group is Inet4Address) == (sender.binding.address is Inet4Address) && !it.socket.isClosed
        } && (sender.binding.broadcast != null || sender.binding.network.supportsMulticast()) }
    }

    private fun receive(listener: Listener) {
        val buffer = ByteArray(PeerPacketCodec.MAX_DATAGRAM_BYTES + 1)
        var second = 0L
        var packets = 0
        val rates = HashMap<InetAddress, Int>()
        while (active.get()) {
            val packet = DatagramPacket(buffer, buffer.size)
            try { listener.socket.receive(packet) } catch (_: SocketException) { return }
            catch (_: java.io.IOException) { continue }
            val source = packet.socketAddress as InetSocketAddress
            if (!isOnLink(source.address) || packet.length > PeerPacketCodec.MAX_DATAGRAM_BYTES) continue
            val now = System.currentTimeMillis()
            if (second != now / 1000) { second = now / 1000; packets = 0; rates.clear() }
            if (++packets > 128 || rates.size >= 64 && source.address !in rates) continue
            val count = (rates[source.address] ?: 0) + 1
            rates[source.address] = count
            if (count > 32) continue
            runCatching {
                val encoded = codec.accept(source, buffer.copyOf(packet.length), now) ?: return@runCatching
                val value = codec.verify(encoded, now)
                if (value.kind != "lan_hello" || value.sender == identity.fingerprint || value.recipient != null) return@runCatching
                val endpoint = value.endpoint ?: return@runCatching
                if (!endpoint.isUnicast() || endpoint.address().address != source.address) return@runCatching
                onPeer(InetSocketAddress(source.address, endpoint.port), value.sender)
            }
        }
    }

    @Synchronized
    override fun close() {
        if (!active.getAndSet(false)) return
        listeners.forEach { it.socket.close() }
        senders.forEach { it.socket.close() }; senders.clear()
        bindings = emptyList()
        routeAvailable = false
    }
}
