package io.github.rwx.p2p

import io.github.rwx.mod.registry.FeatureRegistry
import kotlinx.serialization.Serializable

object FeatureIds {
    fun currentClientFeatures(): List<String> = FeatureRegistry.declared().toList()
}

@Serializable
data class FeatureMessage(
    var magic: String = "rwx-feature-channel",
    var schema: Int = 1,
    var roomId: String? = null,
    var fromPeerId: String? = null,
    var toPeerId: String? = null,
    var type: String = "hello",
    var gameVersionCode: Int = 0,
    var gameVersionString: String? = null,
    var features: List<String> = emptyList(),
    var mapPath: String? = null,
    var requiredFeatures: List<String> = emptyList(),
) {
    fun isValid(): Boolean =
        magic == "rwx-feature-channel" &&
                schema == 1 &&
                !roomId.isNullOrBlank() &&
                !fromPeerId.isNullOrBlank() &&
                type.isNotBlank()
}
