package io.github.rwx.p2p

import io.github.rwx.logger
import io.github.rwx.PlatformStorage
import kotlinx.serialization.Serializable
import net.peanuuutz.tomlkt.Toml
import net.peanuuutz.tomlkt.TomlComment
import net.peanuuutz.tomlkt.decodeFromString
import org.koin.mp.KoinPlatform.getKoin
import java.io.File
import java.nio.file.Files
import java.nio.file.attribute.BasicFileAttributes

@Serializable
data class P2PConfig(
    val webrtc: WebRtcConfig = WebRtcConfig(),
    val discovery: DiscoveryConfig = DiscoveryConfig()
) {
    val webrtcIceServers: List<String>
        get() = webrtc.iceServers

    val webRtcProxy: WebRtcTunnelProxy.ProxyConfig
        get() = WebRtcTunnelProxy.ProxyConfig(
            bufferSize = webrtc.proxy.bufferSize,
            openTimeoutMs = webrtc.proxy.openTimeoutMs,
            socketConnectTimeoutMs = webrtc.proxy.socketConnectTimeoutMs,
            socketReadTimeoutMs = webrtc.proxy.socketReadTimeoutMs,
            executorThreads = webrtc.proxy.executorThreads
        )

    @Serializable
    data class WebRtcConfig(
        @TomlComment("WebRTC DataChannel ICE servers. Defaults use public STUN and free Open Relay TURN; replace TURN entries with your own turn:user:pass@host:port if needed.")
        val iceServers: List<String> = WebRtcTunnelProxy.DEFAULT_ICE_SERVERS,
        val proxy: WebRtcProxyConfig = WebRtcProxyConfig()
    )

    @Serializable
    data class WebRtcProxyConfig(
        val bufferSize: Int = 65536,
        val openTimeoutMs: Long = 60000L,
        val socketConnectTimeoutMs: Int = 5000,
        val socketReadTimeoutMs: Int = 30000,
        val executorThreads: Int = 4
    )

    @Serializable
    data class DiscoveryConfig(
        val roomAnnounceIntervalMs: Long = 3000L,
        val dht: DhtConfig = DhtConfig(),
        val lan: LanConfig = LanConfig(),
    )

    @Serializable
    data class LanConfig(
        val enable: Boolean = true,
        @TomlComment("Shared local discovery port; peers use signed UDP handshakes after discovery.")
        val discoveryPort: Int = 39483,
        val announceIntervalMs: Long = 3000L,
    )

    @Serializable
    data class DhtConfig(
        @TomlComment("Mainline DHT and signed peer UDP ports; zero selects an available port.")
        val listeningPort: Int = 0,
        val peerPort: Int = 0,
        val refreshIntervalMs: Long = 30000L,
        val announceIntervalMs: Long = 120000L,
        val roomTtlMs: Long = 90000L,
        val maxRooms: Int = 1024,
        @TomlComment("Discovery namespaces; use two during a coordinated namespace transition.")
        val namespaces: List<String> = listOf("p2p-room-discovery:v4"),
        val lookupIntervalMs: Long = 2000L,
        val maxConcurrentLookups: Int = 4,
    )

    fun normalized(): P2PConfig = copy(
        webrtc = webrtc.copy(
            iceServers = webrtc.iceServers.filter { isIceServer(it) }.distinct()
                .ifEmpty { WebRtcTunnelProxy.DEFAULT_ICE_SERVERS }
        ),
        discovery = discovery.copy(
            roomAnnounceIntervalMs = discovery.roomAnnounceIntervalMs.coerceIn(1000, 30000),
            lan = discovery.lan.copy(
                discoveryPort = discovery.lan.discoveryPort.coerceIn(1, 65535),
                announceIntervalMs = discovery.lan.announceIntervalMs.coerceIn(1000, 15000),
            ),
            dht = discovery.dht.copy(
                listeningPort = discovery.dht.listeningPort.coerceIn(0, 65535),
                peerPort = discovery.dht.peerPort.coerceIn(0, 65535),
                refreshIntervalMs = discovery.dht.refreshIntervalMs.coerceIn(10000, 120000),
                announceIntervalMs = discovery.dht.announceIntervalMs.coerceIn(60000, 600000),
                roomTtlMs = discovery.dht.roomTtlMs.coerceIn(30000, 180000),
                maxRooms = discovery.dht.maxRooms.coerceIn(16, 8192),
                namespaces = discovery.dht.namespaces.filter {
                    it.length in 1..64 && it.all { ch -> ch.isLetterOrDigit() || ch in "-_:" }
                }.distinct().take(2).ifEmpty { listOf("p2p-room-discovery:v4") },
                lookupIntervalMs = discovery.dht.lookupIntervalMs.coerceIn(1000, 10000),
                maxConcurrentLookups = discovery.dht.maxConcurrentLookups.coerceIn(1, 8),
            ),
        ),
    )

    companion object {
        private fun isIceServer(value: String): Boolean {
            return value.startsWith("stun:") || value.startsWith("turn:") || value.startsWith("turns:")
        }
    }
}

object P2PConfigLoader {
    private const val CONFIG_FILE_NAME = "p2p.toml"
    private const val DEFAULTS_RELEASE_AT_MS = 1798174984372L
    private val toml = Toml { ignoreUnknownKeys = false }

    fun load(): P2PConfig {
        val file = File(getKoin().get<PlatformStorage>().rootDir.file, CONFIG_FILE_NAME)
        if (file.exists() && wasCreatedBefore(file, DEFAULTS_RELEASE_AT_MS)) {
            runCatching {
                file.delete()
                file.writeText(defaultConfigText(), Charsets.UTF_8)
            }.onFailure { error ->
                logger.warn(error) { "Failed to regenerate $CONFIG_FILE_NAME: ${error.message}" }
            }
            return P2PConfig().normalized()
        }
        if (!file.exists()) {
            runCatching { file.writeText(defaultConfigText(), Charsets.UTF_8) }
                .onFailure { logger.warn(it) { "Failed to create $CONFIG_FILE_NAME: ${it.message}" } }
        }

        return runCatching { toml.decodeFromString<P2PConfig>(file.readText(Charsets.UTF_8)).normalized() }
            .onFailure { logger.warn(it) { "Failed to parse $CONFIG_FILE_NAME: ${it.message}" } }
            .getOrElse {
                runCatching { file.writeText(defaultConfigText(), Charsets.UTF_8) }
                    .onFailure { error -> logger.warn(error) { "Failed to reset peer discovery configuration" } }
                P2PConfig().normalized()
            }
    }

    private fun wasCreatedBefore(file: File, timestampMs: Long): Boolean {
        val created = runCatching {
            Files.readAttributes(file.toPath(), BasicFileAttributes::class.java).creationTime().toMillis()
        }.getOrNull()?.takeIf { it > 0L }
        val effectiveTime = created ?: file.lastModified()
        return effectiveTime in 1..<timestampMs
    }

    private fun defaultConfigText(): String {
        return "# P2P configuration\n# Edit this file locally.\n\n" +
                toml.encodeToString(P2PConfig.serializer(), P2PConfig())
    }
}
