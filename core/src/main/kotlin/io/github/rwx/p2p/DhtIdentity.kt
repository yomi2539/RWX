package io.github.rwx.p2p

import io.github.rwx.p2p.WebRtcTransferPipe.Companion.TRANSFER_PURPOSE_LABEL
import io.github.rwx.p2p.transfer.*
import kotlinx.serialization.Serializable
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFileAttributeView
import java.nio.file.attribute.PosixFilePermissions
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

@Serializable
private data class StoredDhtIdentity(val privateKey: String, val publicKey: String)

class DhtIdentity private constructor(private val keys: KeyPair) {
    val publicKey: String = Base64.getEncoder().encodeToString(keys.public.encoded)
    val fingerprint: String = keys.public.encoded.sha256()
    val mainlineNodeId: String = java.security.MessageDigest.getInstance("SHA-1")
        .digest(keys.public.encoded).joinToString("") { "%02x".format(it) }

    fun signBytes(bytes: ByteArray): String = Base64.getEncoder().encodeToString(
        Signature.getInstance("SHA256withECDSA").run { initSign(keys.private); update(bytes); sign() }
    )

    fun sign(signal: WebRtcTunnelProxy.Signal, recipientIdentity: String, nonce: String, sequence: Long,
        nowMs: Long = System.currentTimeMillis()): SignalEnvelope {
        transferRequire(signal.purpose == TRANSFER_PURPOSE_LABEL && recipientIdentity.isContentHash() && nonce.isTransferId() && sequence >= 0)
        val payload = TransferSignalPayload(signal, fingerprint, recipientIdentity, nonce, sequence, nowMs, nowMs + 120_000)
        val bytes = transferJson.encodeToString(TransferSignalPayload.serializer(), payload).utf8()
        return SignalEnvelope.fromProxySignal(signal, nowMs).copy(
            sdpType = null, sdp = null, candidateSdpMid = null, candidateSdpMLineIndex = 0, candidateSdp = null,
            signerKey = publicKey, signedPayload = Base64.getEncoder().encodeToString(bytes),
            signature = signBytes(bytes),
        )
    }

    fun verify(envelope: SignalEnvelope, roomId: String, localClientId: String, expectedKey: String? = null,
        nowMs: Long = System.currentTimeMillis()): VerifiedTransferSignal {
        transferRequire(envelope.isValid() && envelope.purpose == TRANSFER_PURPOSE_LABEL)
        val keyText = envelope.signerKey!!
        transferRequire(expectedKey == null || keyText == expectedKey, TransferErrorCode.IDENTITY_MISMATCH)
        val rawKey = decode(keyText, maximum = MAX_KEY_BYTES)
        val bytes = decode(envelope.signedPayload!!, maximum = TransferLimits.MAX_SIGNED_PAYLOAD_BYTES)
        verifyBytes(keyText, bytes, envelope.signature!!)
        val payload = try {
            transferJson.decodeFromString(TransferSignalPayload.serializer(), bytes.toString(Charsets.UTF_8))
        } catch (error: Exception) {
            throw TransferException(TransferErrorCode.PROTOCOL_ERROR, cause = error)
        }
        val signal = payload.signal
        transferRequire(payload.senderIdentity == rawKey.sha256() && payload.recipientIdentity == fingerprint,
            TransferErrorCode.IDENTITY_MISMATCH)
        transferRequire(signal.isValid() && signal.purpose == TRANSFER_PURPOSE_LABEL && signal.roomId == roomId &&
            signal.roomId == envelope.roomId && signal.toPeerId == localClientId && signal.toPeerId == envelope.toClientId &&
            signal.fromPeerId == envelope.fromClientId && signal.sessionId == envelope.sessionId && signal.type == envelope.type)
        transferRequire(payload.nonce.isTransferId() && payload.sequence in 0..TransferLimits.MAX_SIGNALS_PER_SESSION)
        transferRequire(when (signal.type) {
            "offer", "answer" -> signal.sdpType.equals(signal.type, ignoreCase = true) && !signal.sdp.isNullOrBlank()
            "ice" -> !signal.candidateSdp.isNullOrBlank() && signal.candidateSdpMLineIndex in 0..65535
            else -> false
        })
        transferRequire(payload.issuedAtMs >= 0 && payload.issuedAtMs <= nowMs + 30_000 &&
            payload.expiresAtMs >= nowMs - 30_000 && payload.expiresAtMs > payload.issuedAtMs &&
            payload.expiresAtMs - payload.issuedAtMs <= 120_000, TransferErrorCode.IDENTITY_MISMATCH)
        return VerifiedTransferSignal(payload, keyText)
    }

    companion object {
        internal const val MAX_KEY_BYTES = 256
        internal const val MAX_SIGNATURE_BYTES = 256

        fun verifyBytes(publicKey: String, bytes: ByteArray, signature: String): String {
            val rawKey = decode(publicKey, maximum = MAX_KEY_BYTES)
            val key = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(rawKey))
            transferRequire(key is java.security.interfaces.ECPublicKey && key.params.order == java.math.BigInteger(
                "ffffffff00000000ffffffffffffffffbce6faada7179e84f3b9cac2fc632551", 16),
                TransferErrorCode.IDENTITY_MISMATCH)
            transferRequire(Signature.getInstance("SHA256withECDSA").run {
                initVerify(key); update(bytes); verify(decode(signature, maximum = MAX_SIGNATURE_BYTES))
            }, TransferErrorCode.IDENTITY_MISMATCH)
            return rawKey.sha256()
        }

        fun create(): DhtIdentity {
            val generator = KeyPairGenerator.getInstance("EC")
            generator.initialize(ECGenParameterSpec("secp256r1"))
            return DhtIdentity(generator.generateKeyPair())
        }

        fun loadOrCreate(localDirectory: Path): DhtIdentity {
            val root = localDirectory.resolve("dht-identity")
            transferRequire(!Files.isSymbolicLink(root), TransferErrorCode.IDENTITY_MISMATCH)
            Files.createDirectories(root)
            Files.getFileAttributeView(root, PosixFileAttributeView::class.java)?.setPermissions(PosixFilePermissions.fromString("rwx------"))
            val file = root.resolve("identity.json")
            transferRequire(!Files.isSymbolicLink(file), TransferErrorCode.IDENTITY_MISMATCH)
            if (Files.exists(file)) {
                transferRequire(Files.size(file) <= 4096, TransferErrorCode.IDENTITY_MISMATCH)
                val stored = transferJson.decodeFromString(StoredDhtIdentity.serializer(), Files.readAllBytes(file).toString(Charsets.UTF_8))
                val factory = KeyFactory.getInstance("EC")
                val identity = DhtIdentity(KeyPair(
                    factory.generatePublic(X509EncodedKeySpec(decode(stored.publicKey, maximum = MAX_KEY_BYTES))),
                    factory.generatePrivate(PKCS8EncodedKeySpec(decode(stored.privateKey, maximum = 512))),
                ))
                val challenge = "identity-key-pair".utf8()
                val proof = Signature.getInstance("SHA256withECDSA").run { initSign(identity.keys.private); update(challenge); sign() }
                transferRequire(Signature.getInstance("SHA256withECDSA").run { initVerify(identity.keys.public); update(challenge); verify(proof) },
                    TransferErrorCode.IDENTITY_MISMATCH)
                verifyBytes(identity.publicKey, challenge, Base64.getEncoder().encodeToString(proof))
                return identity
            }
            val identity = create()
            val stored = StoredDhtIdentity(Base64.getEncoder().encodeToString(identity.keys.private.encoded),
                Base64.getEncoder().encodeToString(identity.keys.public.encoded))
            TransferFiles.atomicWrite(file, transferJson.encodeToString(StoredDhtIdentity.serializer(), stored).utf8())
            Files.getFileAttributeView(file, PosixFileAttributeView::class.java)?.setPermissions(PosixFilePermissions.fromString("rw-------"))
            return identity
        }

        internal fun decode(value: String, exact: Int? = null, maximum: Int = 64 * 1024): ByteArray {
            transferRequire(value.length <= ((maximum + 2) / 3) * 4)
            val bytes = try { Base64.getDecoder().decode(value) } catch (error: IllegalArgumentException) {
                throw TransferException(TransferErrorCode.PROTOCOL_ERROR, cause = error)
            }
            transferRequire(bytes.size <= maximum && (exact == null || bytes.size == exact) &&
                Base64.getEncoder().encodeToString(bytes) == value)
            return bytes
        }
    }
}
