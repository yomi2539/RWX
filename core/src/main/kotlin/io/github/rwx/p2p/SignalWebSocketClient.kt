package io.github.rwx.p2p

import io.github.rwx.logger
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

internal class SignalWebSocketClient(
    private val onEnvelope: (WebRtcSignalExchange, String, SignalEnvelope) -> Unit,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client = HttpClient(CIO) {
        install(WebSockets)
    }
    private val connections = ConcurrentHashMap<Pair<WebRtcSignalExchange, String>, Job>()
    private val lock = Any()

    fun update(exchange: WebRtcSignalExchange?, services: List<String>) {
        synchronized(lock) {
            val wanted = if (exchange == null || !exchange.isActive()) {
                emptySet()
            } else {
                services.distinct().map { exchange to it }.toSet()
            }
            connections.keys.filter { it !in wanted }.forEach { key ->
                connections.remove(key)?.cancel()
            }
            wanted.forEach { key ->
                if (!connections.containsKey(key)) {
                    connections[key] = scope.launch {
                        runConnection(key.first, key.second)
                    }
                }
            }
        }
    }

    private suspend fun runConnection(exchange: WebRtcSignalExchange, serviceUrl: String) {
        var attempt = 0
        var connected = false
        while (currentCoroutineContext().isActive && exchange.isActive()) {
            try {
                val cursor = exchange.cursor(serviceUrl) ?: break
                val url = buildSignalWebSocketUrl(serviceUrl, exchange.roomId, exchange.localClientId, cursor)
                client.webSocket(urlString = url) {
                    attempt = 0
                    if (!connected) {
                        connected = true
                        logger.info { "P2P signaling WebSocket connected: $serviceUrl" }
                    }
                    for (frame in incoming) {
                        if (!exchange.isActive()) break
                        if (frame !is Frame.Text) continue
                        val envelope = runCatching {
                            P2PJson.decodeFromString(SignalEnvelope.serializer(), frame.readText())
                        }.onFailure { error ->
                            logger.warn(error) { "Invalid P2P signaling WebSocket message" }
                        }.getOrNull() ?: continue
                        onEnvelope(exchange, serviceUrl, envelope)
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (exchange.isActive()) {
                    logger.warn(error) { "P2P signaling WebSocket disconnected: $serviceUrl" }
                }
            }
            if (!exchange.isActive()) break
            attempt = (attempt + 1).coerceAtMost(5)
            delay((250L shl attempt).coerceAtMost(8000L))
        }
    }
}
