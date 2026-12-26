package io.github.rwx.p2p

import java.net.InetSocketAddress

internal class PeerCandidateQueue(private val capacity: Int) {
    data class Candidate(val address: InetSocketAddress, var peer: String? = null, var local: Boolean = false,
        var seen: Long = 0, var attempted: Long = 0, var after: Long = 0, var failures: Int = 0)
    private val entries = LinkedHashMap<InetSocketAddress, Candidate>()
    private val blocked = LinkedHashMap<InetSocketAddress, Long>()
    var evictions: Long = 0
        private set

    @Synchronized
    fun offer(address: InetSocketAddress, peer: String?, local: Boolean, now: Long) {
        if ((blocked[address] ?: 0) > now) { entries[address]?.seen = now; return }
        entries[address]?.let {
            it.seen = now
            if (peer != null) it.peer = peer
            it.local = it.local || local
            if (local && it.failures > 0 && now - it.attempted >= 5000) it.after = now
            return
        }
        if (entries.size >= capacity) {
            val victim = entries.values.minWithOrNull(compareBy<Candidate> { it.seen }.thenBy { it.attempted }) ?: return
            entries.remove(victim.address)
            evictions++
        }
        entries[address] = Candidate(address, peer, local, now)
    }

    @Synchronized
    fun take(now: Long, limit: Int): List<Candidate> = entries.values.filter { now >= it.after }
        .sortedWith(compareBy<Candidate> { it.attempted }.thenBy { it.seen }.thenBy { it.address.toString() })
        .take(limit).onEach { it.attempted = now; it.after = now + 10000 }.map { it.copy() }

    @Synchronized
    fun connected(address: InetSocketAddress, now: Long) {
        blocked.remove(address)
        entries[address]?.let { it.failures = 0; it.after = now + 60000 }
    }

    @Synchronized
    fun failed(address: InetSocketAddress, now: Long) {
        entries[address]?.let {
            it.failures = (it.failures + 1).coerceAtMost(6)
            it.after = now + (30000L shl (it.failures - 1)).coerceAtMost(900000)
        }
    }

    @Synchronized
    fun empty(address: InetSocketAddress, now: Long) { block(address, now, 300000) }

    @Synchronized
    fun closed(address: InetSocketAddress, now: Long) { block(address, now, 300000) }

    private fun block(address: InetSocketAddress, now: Long, delay: Long) {
        val after = now + if (entries[address]?.local == true) 5000 else delay
        if (blocked.size >= capacity && address !in blocked) blocked.remove(blocked.entries.minBy { it.value }.key)
        blocked[address] = after
        entries[address]?.after = after
    }

    @Synchronized
    fun expire(now: Long) {
        entries.entries.removeIf { now - it.value.seen > 1800000 && now >= it.value.after }
        blocked.entries.removeIf { it.value <= now }
    }

    @Synchronized
    fun clear() { entries.clear(); blocked.clear() }
}
