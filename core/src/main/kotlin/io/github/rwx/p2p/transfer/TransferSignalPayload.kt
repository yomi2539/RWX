package io.github.rwx.p2p.transfer

import io.github.rwx.p2p.WebRtcTunnelProxy
import kotlinx.serialization.Serializable

@Serializable
data class TransferSignalPayload(
    val signal: WebRtcTunnelProxy.Signal,
    val senderIdentity: String,
    val recipientIdentity: String,
    val nonce: String,
    val sequence: Long,
    val issuedAtMs: Long,
    val expiresAtMs: Long,
)

data class VerifiedTransferSignal(val payload: TransferSignalPayload, val senderKey: String)

class TransferSignalReplayGuard {
    private data class Session(val key: String, val nonce: String, val expiresAt: Long, val seen: MutableSet<Long> = mutableSetOf())
    private val sessions = mutableMapOf<String, Session>()
    private val nonces = mutableMapOf<String, Long>()

    @Synchronized
    fun accept(signal: VerifiedTransferSignal, nowMs: Long = System.currentTimeMillis()): Boolean {
        nonces.entries.removeIf { it.value < nowMs - 30_000 }
        sessions.entries.removeIf { it.value.expiresAt < nowMs - 30_000 }
        val payload = signal.payload
        val id = payload.signal.sessionId!!
        val current = sessions[id]
        if (current == null) {
            if (payload.nonce in nonces || sessions.size >= 32) return false
            nonces[payload.nonce] = payload.expiresAtMs
            sessions[id] = Session(signal.senderKey, payload.nonce, payload.expiresAtMs, mutableSetOf(payload.sequence))
            return true
        }
        return current.key == signal.senderKey && current.nonce == payload.nonce && current.seen.add(payload.sequence)
    }

    @Synchronized fun close(sessionId: String) { sessions.remove(sessionId) }
    @Synchronized fun clear() { sessions.clear(); nonces.clear() }
}
