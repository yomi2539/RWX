package io.github.rwx.p2p.transfer

import io.github.rwx.p2p.DhtIdentity
import io.github.rwx.p2p.PeerEndpoint
import kotlinx.serialization.Serializable
import java.net.URI

@Serializable
data class TransferAdvertisement(
    val versions: List<Int> = emptyList(),
    val transport: String? = null,
    val hostKey: String? = null,
    val signalingEndpoints: List<String> = emptyList(),
    val state: String? = null,
    val manifestId: String? = null,
    val artifactCount: Int? = null,
    val totalBytes: Long? = null,
) {
    fun isValid(): Boolean = runCatching {
        transferRequire(versions == listOf(1) && transport == "webrtc-datachannel")
        transferRequire(hostKey != null)
        DhtIdentity.decode(hostKey!!, maximum = DhtIdentity.MAX_KEY_BYTES)
        transferRequire(signalingEndpoints.size in 0..8 && signalingEndpoints.distinct().size == signalingEndpoints.size)
        signalingEndpoints.forEach { value ->
            val uri = URI(value)
            transferRequire(uri.scheme == "udp" && uri.host != null && uri.userInfo == null && uri.fragment == null &&
                uri.path.isNullOrEmpty() && uri.query == null &&
                PeerEndpoint(uri.host.removePrefix("[").removeSuffix("]"), uri.port).isSignalingEndpoint())
        }
        transferRequire(state in setOf("disabled", "preparing", "ready", "unsupported"))
        transferRequire(state != "ready" || manifestId?.isTransferId() == true)
        transferRequire(artifactCount == null || artifactCount in 0..TransferLimits.ARTIFACTS)
        transferRequire(totalBytes == null || totalBytes in 0..TransferLimits.TOTAL_BYTES)
        true
    }.getOrDefault(false)
}
