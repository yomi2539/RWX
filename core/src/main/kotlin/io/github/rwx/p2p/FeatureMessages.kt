package io.github.rwx.p2p

import io.github.rwx.mod.registry.FeatureRegistry
import kotlinx.serialization.Serializable

object FeatureIds {
    fun currentClientFeatures(): List<String> = FeatureRegistry.declared().toList()
}

@Serializable
data class FeatureMessage(
    var magic: String = "peer-features-v2",
    var schema: Int = 2,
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
        magic == "peer-features-v2" &&
                schema == 2 &&
                !roomId.isNullOrBlank() &&
                !fromPeerId.isNullOrBlank() &&
                type.isNotBlank()
}
