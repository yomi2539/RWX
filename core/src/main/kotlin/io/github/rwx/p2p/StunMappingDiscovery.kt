package io.github.rwx.p2p

import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI
import java.nio.ByteBuffer
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.CRC32

/** Queries public STUN servers on the signaling socket without delaying peer discovery or ICE. */
internal class StunMappingDiscovery(
    private val servers: List<String>,
    private val send: (ByteArray, InetSocketAddress) -> Unit,
    private val onMapping: (Int, PeerEndpoint?) -> Unit,
) : AutoCloseable {
    private class Binding(val server: InetSocketAddress, val rank: Int, val transaction: ByteArray, val created: Long) {
        val bytes = StunBinding.request(transaction)
        var attempts = 0
        var nextSend = created
    }
    private data class Mapping(val endpoint: PeerEndpoint, val rank: Int, val observed: Long)
    private val active = AtomicBoolean(true)
    private val resolving = AtomicBoolean(false)
    private val resolver = Executors.newSingleThreadExecutor {
        Thread(it, "peer-stun-resolution").apply { isDaemon = true }
    }
    private val random = SecureRandom()
    private val pending = ConcurrentHashMap<String, Binding>()
    private val mappings = HashMap<Int, Mapping>()
    private var lastRefresh = 0L

    @Synchronized
    fun tick(now: Long) {
        if (!active.get()) return
        pending.entries.removeIf { now - it.value.created >= 40_000 }
        mappings.entries.filter { now - it.value.observed >= 90_000 }.map { it.key }.forEach {
            mappings.remove(it)
            onMapping(it, null)
        }
        pending.values.filter { it.attempts < 7 && now >= it.nextSend }.forEach {
            send(it.bytes, it.server)
            it.nextSend = now + (500L shl it.attempts)
            it.attempts++
        }
        if (now - lastRefresh >= 30_000 && resolving.compareAndSet(false, true)) {
            lastRefresh = now
            runCatching {
                resolver.execute {
                    try {
                        val addresses = servers.asSequence().filter { it.startsWith("stun:") }.distinct().take(4)
                            .flatMap { server -> runCatching {
                                val uri = URI("stun://" + server.removePrefix("stun:"))
                                require(uri.host != null && uri.userInfo == null && uri.path.isNullOrEmpty() &&
                                    uri.fragment == null && (uri.query == null || uri.query == "transport=udp"))
                                val port = if (uri.port == -1) 3478 else uri.port
                                require(port in 1..65535)
                                InetAddress.getAllByName(uri.host.removePrefix("[").removeSuffix("]"))
                                    .map { InetSocketAddress(it, port) }.filter { PeerEndpoint.from(it).isPublic() }
                                    .distinctBy { it.address.address.size }
                            }.getOrDefault(emptyList()).asSequence() }.distinct().take(8).toList()
                        startBindings(addresses)
                    } finally { resolving.set(false) }
                }
            }.onFailure { resolving.set(false) }
        }
    }

    @Synchronized
    private fun startBindings(addresses: List<InetSocketAddress>) {
        if (!active.get()) return
        val now = System.currentTimeMillis()
        addresses.forEachIndexed { rank, address ->
            if (pending.size >= 16 || pending.values.any { it.server == address }) return@forEachIndexed
            val transaction = ByteArray(12).also(random::nextBytes)
            val binding = Binding(address, rank, transaction, now)
            pending[key(transaction)] = binding
            send(binding.bytes, binding.server)
            binding.attempts = 1
            binding.nextSend = now + 500
        }
    }

    @Synchronized
    fun accept(bytes: ByteArray, source: InetSocketAddress, now: Long): Boolean {
        if (!StunBinding.isPacket(bytes)) return false
        if (!active.get() || bytes.size < 20) return true
        val id = key(bytes.copyOfRange(8, 20))
        val binding = pending[id] ?: return true
        if (binding.server != source || now - binding.created >= 40_000) return true
        val endpoint = runCatching { StunBinding.mappedAddress(bytes, binding.transaction) }.getOrNull() ?: return true
        val family = endpoint.address().address.address.size
        if (family != source.address.address.size || !endpoint.isPublic()) return true
        pending.remove(id)
        val previous = mappings[family]
        if (previous == null || binding.rank <= previous.rank || now - previous.observed >= 60_000) {
            mappings[family] = Mapping(endpoint, binding.rank, now)
            onMapping(family, endpoint)
        }
        return true
    }

    private fun key(transaction: ByteArray): String = Base64.getEncoder().encodeToString(transaction)

    @Synchronized
    override fun close() {
        active.set(false)
        resolver.shutdownNow()
        pending.clear()
        mappings.clear()
    }
}

internal object StunBinding {
    private const val COOKIE = 0x2112a442

    fun request(transaction: ByteArray): ByteArray {
        require(transaction.size == 12)
        return ByteBuffer.allocate(20).putShort(1).putShort(0).putInt(COOKIE).put(transaction).array()
    }

    fun isPacket(bytes: ByteArray): Boolean = bytes.size >= 8 && bytes[0].toInt() and 0xc0 == 0 &&
        ByteBuffer.wrap(bytes, 4, 4).int == COOKIE

    fun mappedAddress(bytes: ByteArray, transaction: ByteArray): PeerEndpoint {
        require(transaction.size == 12 && bytes.size in 20..2048 && isPacket(bytes))
        val buffer = ByteBuffer.wrap(bytes)
        require(buffer.short.toInt() and 0xffff == 0x0101)
        val length = buffer.short.toInt() and 0xffff
        require(length % 4 == 0 && length + 20 == bytes.size)
        buffer.position(8)
        require(ByteArray(12).also(buffer::get).contentEquals(transaction))
        var mapped: PeerEndpoint? = null
        while (buffer.hasRemaining()) {
            require(buffer.remaining() >= 4)
            val offset = buffer.position()
            val type = buffer.short.toInt() and 0xffff
            val size = buffer.short.toInt() and 0xffff
            val padded = (size + 3) and -4
            require(padded <= buffer.remaining())
            val start = buffer.position()
            if (type == 0x0020) {
                require(size == 8 || size == 20)
                buffer.get() // Reserved byte.
                val family = buffer.get().toInt() and 0xff
                require(family == 1 && size == 8 || family == 2 && size == 20)
                val port = (buffer.short.toInt() and 0xffff) xor (COOKIE ushr 16)
                require(port in 1..65535)
                val address = ByteArray(size - 4).also(buffer::get)
                val mask = ByteBuffer.allocate(16).putInt(COOKIE).put(transaction).array()
                address.indices.forEach { address[it] = (address[it].toInt() xor mask[it].toInt()).toByte() }
                val endpoint = PeerEndpoint(InetAddress.getByAddress(address).hostAddress, port)
                if (mapped == null) mapped = endpoint
            } else if (type == 0x8028) {
                require(size == 4 && start + padded == bytes.size)
                val fingerprint = CRC32().apply { update(bytes, 0, offset) }.value.toInt() xor 0x5354554e
                require(buffer.int == fingerprint)
            }
            buffer.position(start + padded)
        }
        return requireNotNull(mapped)
    }
}
