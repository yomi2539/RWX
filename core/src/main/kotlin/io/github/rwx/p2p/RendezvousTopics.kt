package io.github.rwx.p2p

import java.security.MessageDigest

internal data class RendezvousTopic(val id: String) {
    val hash: ByteArray get() = MessageDigest.getInstance("SHA-1").digest(id.toByteArray(Charsets.UTF_8))
}

/** Versioned, independently replicated buckets. Discovery clients scan every shard of their selected scope. */
internal class RendezvousTopics(private val config: P2PConfig.DhtConfig) {
    fun scan(gameVersion: Int): List<RendezvousTopic> = config.namespaces.flatMap { namespace ->
        (0 until SHARDS).flatMap { shard -> topics(namespace, gameVersion, shard) }
    }

    fun publish(room: P2PRoomAdvertisement): List<RendezvousTopic> {
        val shard = room.hostClientId!!.take(8).toLong(16).rem(SHARDS).toInt()
        return config.namespaces.flatMap { namespace ->
            topics(namespace, room.gameVersionCode, shard)
        }.distinct()
    }

    fun accepts(room: P2PRoomAdvertisement, gameVersion: Int): Boolean =
        room.gameVersionCode == gameVersion

    private fun topics(namespace: String, version: Int, shard: Int) =
        (0 until REPLICAS).map { replica ->
            RendezvousTopic("$namespace|game=$version|shard=$shard|replica=$replica")
        }

    companion object {
        const val SHARDS = 8
        const val REPLICAS = 2
    }
}

internal data class RendezvousSlot(val family: Int, val topic: RendezvousTopic)

/** All refresh requests share this budget; failures delay only their own bucket. */
internal class RendezvousSchedule(private val config: P2PConfig.DhtConfig, private val seed: Int) {
    private class State(var lookupAfter: Long = 0, var announceAfter: Long = 0, var failures: Int = 0)
    private val states = HashMap<RendezvousSlot, State>()
    private var nextStart = 0L
    private var cursor = seed and Int.MAX_VALUE
    private var lastWasPublication = false

    @Synchronized
    fun select(now: Long, scans: List<RendezvousSlot>, publications: Set<RendezvousSlot>,
        inFlight: Set<RendezvousSlot>): RendezvousSlot? {
        if (now < nextStart || inFlight.size >= config.maxConcurrentLookups) return null
        val due = publications.filter { it !in inFlight && state(it).let { s ->
            now >= s.lookupAfter && now >= s.announceAfter
        } }.minWithOrNull(compareBy<RendezvousSlot> { state(it).announceAfter }.thenBy { it.topic.id }.thenBy { it.family })
        fun nextScan(): RendezvousSlot? {
            if (scans.isEmpty()) return null
            var found: RendezvousSlot? = null
            for (index in scans.indices) {
                val candidate = scans[Math.floorMod(cursor++, scans.size)]
                if (candidate !in inFlight && now >= state(candidate).lookupAfter) { found = candidate; break }
            }
            return found
        }
        val selected = if (due != null && !lastWasPublication) due else nextScan() ?: due
        if (selected == null) return null
        lastWasPublication = selected == due
        nextStart = now + config.lookupIntervalMs + jitter(selected, config.lookupIntervalMs / 5)
        return selected
    }

    @Synchronized
    fun lookupFinished(slot: RendezvousSlot, now: Long, success: Boolean) {
        val state = state(slot)
        if (success) state.lookupAfter = now + config.refreshIntervalMs
        else fail(slot, now)
    }

    @Synchronized
    fun announcementDue(slot: RendezvousSlot, now: Long): Boolean = now >= state(slot).announceAfter

    @Synchronized
    fun announced(slot: RendezvousSlot, now: Long, confirmed: Boolean) {
        val state = state(slot)
        if (confirmed) {
            state.failures = 0
            state.announceAfter = now + config.announceIntervalMs + jitter(slot, config.announceIntervalMs / 10)
        } else fail(slot, now)
    }

    @Synchronized
    fun invalidatePublications() { states.values.forEach { it.announceAfter = 0; it.lookupAfter = 0; it.failures = 0 } }

    @Synchronized
    fun retain(slots: Set<RendezvousSlot>) { states.keys.retainAll(slots) }

    private fun fail(slot: RendezvousSlot, now: Long) {
        val state = state(slot)
        state.failures = (state.failures + 1).coerceAtMost(6)
        val delay = (5000L shl (state.failures - 1)).coerceAtMost(120000)
        state.lookupAfter = now + delay + jitter(slot, 1000)
        state.announceAfter = state.lookupAfter
    }

    private fun state(slot: RendezvousSlot) = states.getOrPut(slot) { State() }
    private fun jitter(slot: RendezvousSlot, maximum: Long): Long =
        Math.floorMod(slot.hashCode().toLong() xor seed.toLong(), maximum.coerceAtLeast(1))
}
