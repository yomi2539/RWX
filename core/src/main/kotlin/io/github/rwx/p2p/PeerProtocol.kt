package io.github.rwx.p2p

import kotlinx.serialization.Serializable
import lbms.plugins.mldht.kad.utils.AddressUtils
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.Base64
import java.util.UUID

@Serializable
data class PeerEndpoint(val host: String, val port: Int) {
    fun address(): InetSocketAddress {
        require(host.length in 2..64 && host.all { it in "0123456789abcdefABCDEF:." } && port in 1..65535)
        require(':' in host || host.split('.').let { parts ->
            parts.size == 4 && parts.all { part -> part.length in 1..3 && part.all(Char::isDigit) && part.toInt() in 0..255 }
        })
        return InetSocketAddress(InetAddress.getByName(host), port)
    }

    /** Local addresses are accepted only after the receiver checks its connected interfaces. */
    fun isUnicast(): Boolean = runCatching {
        val address = address().address
        val bytes = address.address
        !address.isAnyLocalAddress && !address.isLoopbackAddress && !address.isMulticastAddress &&
            !(bytes.size == 4 && (bytes[0].toInt() and 0xff >= 224 ||
                bytes[0].toInt() and 0xff == 100 && bytes[1].toInt() and 0xc0 == 0x40 ||
                bytes[0].toInt() and 0xff == 198 && bytes[1].toInt() and 0xfe == 18)) &&
            (isPublic() || address.isSiteLocalAddress || address.isLinkLocalAddress ||
                bytes.size == 16 && bytes[0].toInt() and 0xfe == 0xfc)
    }.getOrDefault(false)

    fun isSignalingEndpoint(): Boolean = isUnicast() && runCatching {
        val address = address().address
        address.address.size != 16 || !address.isLinkLocalAddress
    }.getOrDefault(false)

    fun isPublic(): Boolean = runCatching {
        val value = address()
        val bytes = value.address.address
        !AddressUtils.isBogon(value) && !(bytes.size == 4 && (bytes[0].toInt() and 0xff == 100 &&
            bytes[1].toInt() and 0xc0 == 0x40 || bytes[0].toInt() and 0xff >= 224 ||
            bytes[0].toInt() and 0xff == 198 && bytes[1].toInt() and 0xfe == 18))
    }.getOrDefault(false)
    fun signalingAddress(): String = "udp://${if (':' in host) "[$host]" else host}:$port"

    companion object {
        fun from(address: InetSocketAddress) = PeerEndpoint(address.address.hostAddress.substringBefore('%'), address.port)
    }
}

@Serializable
internal data class SignedPeerRoom(val key: String, val payload: String, val signature: String) {
    fun verify(now: Long): P2PRoomAdvertisement {
        require(payload.length <= 32 * 1024)
        val owner = DhtIdentity.verifyBytes(key, payload.toByteArray(Charsets.UTF_8), signature)
        val room = P2PJson.decodeFromString(P2PRoomAdvertisement.serializer(), payload)
        require(room.isValid() && room.hostClientId == owner && room.transfer?.hostKey == key &&
            room.roomId!!.startsWith("$owner-") && room.seq >= 1 && room.expiresAtMs in now..(now + 180_000))
        room.lastSeenTimeMs = now
        return room
    }
}

@Serializable
internal data class PeerMessage(
    val version: Int = 1,
    val id: String = UUID.randomUUID().toString(),
    val sender: String,
    val recipient: String? = null,
    val kind: String,
    val issuedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = issuedAt + 30_000,
    val request: String? = null,
    val endpoint: PeerEndpoint? = null,
    val room: SignedPeerRoom? = null,
    val signal: SignalEnvelope? = null,
)

@Serializable
private data class SignedPeerMessage(val key: String, val payload: String, val signature: String)

@Serializable
private data class PeerFragment(val magic: String = "peer-udp-v1", val id: String, val part: Int,
    val count: Int, val data: String)

/** Bounds apply before signature verification, including to incomplete, untrusted fragments. */
internal class PeerPacketCodec(private val identity: DhtIdentity) {
    private class Assembly(val count: Int, val created: Long) {
        val parts = arrayOfNulls<ByteArray>(count)
        var bytes = 0
    }
    private val assemblies = LinkedHashMap<Pair<InetSocketAddress, String>, Assembly>()

    fun encode(message: PeerMessage): String {
        require(message.sender == identity.fingerprint)
        val payload = P2PJson.encodeToString(PeerMessage.serializer(), message)
        return P2PJson.encodeToString(SignedPeerMessage.serializer(),
            SignedPeerMessage(identity.publicKey, payload, identity.signBytes(payload.toByteArray(Charsets.UTF_8))))
            .also { require(it.toByteArray(Charsets.UTF_8).size <= MAX_MESSAGE_BYTES) }
    }

    fun verify(encoded: String, now: Long = System.currentTimeMillis()): PeerMessage {
        require(encoded.length <= MAX_MESSAGE_BYTES)
        val signed = P2PJson.decodeFromString(SignedPeerMessage.serializer(), encoded)
        val owner = DhtIdentity.verifyBytes(signed.key, signed.payload.toByteArray(Charsets.UTF_8), signed.signature)
        val message = P2PJson.decodeFromString(PeerMessage.serializer(), signed.payload)
        require(message.version == 1 && message.sender == owner && message.id.length in 1..128 &&
            message.sender.matches(Regex("[0-9a-f]{64}")) &&
            (message.recipient == null || message.recipient.matches(Regex("[0-9a-f]{64}"))) &&
            message.issuedAt in (now - 60_000)..(now + 30_000) && message.expiresAt >= now &&
            message.expiresAt > message.issuedAt && message.expiresAt - message.issuedAt <= 30_000)
        return message
    }

    fun fragments(encoded: String): List<ByteArray> {
        val bytes = encoded.toByteArray(Charsets.UTF_8)
        require(bytes.size in 1..MAX_MESSAGE_BYTES)
        val count = (bytes.size + CHUNK_BYTES - 1) / CHUNK_BYTES
        val id = UUID.randomUUID().toString()
        return (0 until count).map { part ->
            byteArrayOf(0x80.toByte()) + P2PJson.encodeToString(PeerFragment.serializer(), PeerFragment(id = id, part = part, count = count,
                data = Base64.getEncoder().encodeToString(bytes.copyOfRange(part * CHUNK_BYTES,
                    minOf(bytes.size, (part + 1) * CHUNK_BYTES))))).toByteArray(Charsets.UTF_8)
        }
    }

    @Synchronized
    fun accept(source: InetSocketAddress, bytes: ByteArray, now: Long): String? {
        require(bytes.size in 2..MAX_DATAGRAM_BYTES && bytes[0] == 0x80.toByte())
        val part = P2PJson.decodeFromString(PeerFragment.serializer(), bytes.copyOfRange(1, bytes.size).toString(Charsets.UTF_8))
        require(part.magic == "peer-udp-v1" && part.id.length == 36 && part.count in 1..128 && part.part in 0 until part.count)
        val chunk = DhtIdentity.decode(part.data, maximum = CHUNK_BYTES)
        require(chunk.isNotEmpty() && (part.part == part.count - 1 || chunk.size == CHUNK_BYTES))
        assemblies.entries.removeIf { now - it.value.created > 5000 }
        val key = source to part.id
        val current = assemblies[key] ?: run {
            if (assemblies.size >= 16 || assemblies.keys.count { it.first == source } >= 2) return null
            Assembly(part.count, now).also { assemblies[key] = it }
        }
        require(current.count == part.count)
        if (current.parts[part.part] == null) {
            current.parts[part.part] = chunk
            current.bytes += chunk.size
        }
        if (current.bytes > MAX_MESSAGE_BYTES) { assemblies.remove(key); return null }
        if (current.parts.any { it == null }) return null
        assemblies.remove(key)
        val result = ByteArray(current.bytes)
        var offset = 0
        current.parts.forEach { it!!.copyInto(result, offset); offset += it.size }
        return result.toString(Charsets.UTF_8)
    }

    companion object {
        const val MAX_MESSAGE_BYTES = 96 * 1024
        const val MAX_DATAGRAM_BYTES = 1200
        private const val CHUNK_BYTES = 768
    }
}
