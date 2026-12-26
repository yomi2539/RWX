package io.github.rwx.p2p

import io.github.rwx.p2p.WebRtcTransferPipe.Companion.TRANSFER_PURPOSE_LABEL
import io.github.rwx.p2p.WebRtcTunnelProxy.Companion.GAME_PURPOSE_LABEL
import kotlinx.serialization.Serializable
import java.util.UUID

private fun hasValidTransferSignature(envelope: SignalEnvelope): Boolean {
    if (envelope.signerKey.isNullOrBlank() || envelope.signature.isNullOrBlank()) return false
    return runCatching {
        DhtIdentity.decode(envelope.signerKey!!, maximum = DhtIdentity.MAX_KEY_BYTES)
        DhtIdentity.decode(envelope.signature!!, maximum = DhtIdentity.MAX_SIGNATURE_BYTES)
    }.isSuccess
}

@Serializable
data class SignalEnvelope(
    var protocolVersion: Int? = null,
    var purpose: String? = null,
    var signerKey: String? = null,
    var signedPayload: String? = null,
    var signature: String? = null,
    var roomId: String? = null,
    var fromClientId: String? = null,
    var toClientId: String? = null,
    var type: String? = null,
    var sessionId: String? = null,
    var sdpType: String? = null,
    var sdp: String? = null,
    var candidateSdpMid: String? = null,
    var candidateSdpMLineIndex: Int = 0,
    var candidateSdp: String? = null,
    var messageId: String? = null,
    var createdAtMs: Long = 0,
) {
    fun isValid(): Boolean =
        protocolVersion == 2 && listOf(roomId, fromClientId, toClientId, sessionId, messageId).all {
            !it.isNullOrBlank() && it.length <= 128
        } && type in setOf("offer", "answer", "ice") && when (purpose) {
            GAME_PURPOSE_LABEL -> when (type) {
                "offer", "answer" -> sdpType.equals(type, ignoreCase = true) && !sdp.isNullOrBlank() && sdp!!.length <= 48 * 1024
                "ice" -> !candidateSdp.isNullOrBlank() && candidateSdp!!.length <= 4096 && candidateSdpMLineIndex in 0..65535
                else -> false
            }
            TRANSFER_PURPOSE_LABEL -> !signedPayload.isNullOrBlank() &&
                signedPayload!!.length <= 64 * 1024 && hasValidTransferSignature(this)
            else -> false
        }

    companion object {
        fun fromProxySignal(signal: WebRtcTunnelProxy.Signal, nowMs: Long): SignalEnvelope =
            SignalEnvelope(
                protocolVersion = 2,
                purpose = signal.purpose,
                roomId = signal.roomId,
                fromClientId = signal.fromPeerId,
                toClientId = signal.toPeerId,
                type = signal.type,
                sessionId = signal.sessionId,
                sdpType = signal.sdpType,
                sdp = signal.sdp,
                candidateSdpMid = signal.candidateSdpMid,
                candidateSdpMLineIndex = signal.candidateSdpMLineIndex,
                candidateSdp = signal.candidateSdp,
                messageId = UUID.randomUUID().toString(),
                createdAtMs = nowMs,
            )
    }

    fun toProxySignal(): WebRtcTunnelProxy.Signal {
        require(purpose == GAME_PURPOSE_LABEL) { "Transfer signals require identity verification" }
        return WebRtcTunnelProxy.Signal(
            roomId = roomId,
            sessionId = sessionId,
            fromPeerId = fromClientId,
            toPeerId = toClientId,
            type = type,
            sdpType = sdpType,
            sdp = sdp,
            candidateSdpMid = candidateSdpMid,
            candidateSdpMLineIndex = candidateSdpMLineIndex,
            candidateSdp = candidateSdp,
        )
    }
}

class WebRtcSignalExchange(val roomId: String, val localClientId: String) {
    private var active = true
    private val receivedMessages = LinkedHashMap<String, Long>()
    private val dispatchLock = Any()

    @Synchronized
    fun isActive(): Boolean = active

    @Synchronized
    fun close() {
        active = false
        receivedMessages.clear()
    }

    @Synchronized
    fun prepareOutgoing(signal: WebRtcTunnelProxy.Signal, nowMs: Long): SignalEnvelope? {
        if (!active || signal.roomId != roomId || signal.fromPeerId != localClientId) return null
        return SignalEnvelope.fromProxySignal(signal, nowMs).takeIf { it.isValid() }
    }

    /** UDP delivery is unordered. Deduplicate by sender and message ID, never by a global cursor. */
    fun receivePeer(envelope: SignalEnvelope, nowMs: Long, handle: (SignalEnvelope) -> Unit,
        onError: (Exception) -> Unit): Unit = synchronized(dispatchLock) {
        val accepted = synchronized(this) {
            receivedMessages.entries.removeIf { nowMs - it.value >= 300_000L }
            if (!active || !envelope.isValid() || envelope.roomId != roomId ||
                envelope.toClientId != localClientId || envelope.fromClientId == localClientId) false
            else {
                val fresh = receivedMessages.putIfAbsent("${envelope.fromClientId}:${envelope.messageId}", nowMs) == null
                while (receivedMessages.size > 10_000) receivedMessages.remove(receivedMessages.keys.first())
                fresh
            }
        }
        if (accepted && isActive()) try { handle(envelope) } catch (error: Exception) { onError(error) }
    }

}
