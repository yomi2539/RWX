package io.github.rwx.mod.registry

import io.github.rwx.mod.impl.ApiImpl

/**
 * Multiplayer feature ids declared by mods. The host advertises the union of all
 * declared features during the P2P handshake; map `requiredFeatures` are matched
 * against them by exact string.
 */
object FeatureRegistry : OwnedRegistry {
    private val features = linkedMapOf<ApiImpl?, MutableSet<String>>()

    /** A null [owner] marks a host-declared feature that outlives every mod. */
    @Synchronized
    fun declare(owner: ApiImpl?, id: String) {
        val key = id.trim()
        require(key.isNotEmpty()) { "Feature id must not be blank" }
        features.getOrPut(owner) { linkedSetOf() } += key
    }

    @Synchronized
    fun declared(): Set<String> = features.values.flatMapTo(linkedSetOf()) { it }

    @Synchronized
    override fun unregister(owner: ApiImpl) {
        features.remove(owner)
    }
}
