package io.github.rwx.p2p.transfer

import io.github.rwx.p2p.DhtIdentity

import io.github.rwx.logger
import io.github.rwx.p2p.WebRtcTransferConnection
import io.github.rwx.session.GameSession
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.BasicFileAttributes
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal class TransferHostRepository(
    private val session: GameSession,
    private val identity: DhtIdentity,
    private val cache: ArtifactCache,
    private val onAdvertisement: (String, TransferAdvertisement) -> Unit,
) : AutoCloseable {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val connections = ConcurrentHashMap.newKeySet<Job>()
    private var buildJob: Job? = null
    private val buildMutex = Mutex()
    @Volatile private var room: String? = null
    @Volatile private var current: HostedSnapshot? = null
    private var server: TransferServer? = null
    @Volatile private var failure: TransferErrorCode? = null
    private var attemptedRevision = -1L
    private var restart: (() -> Unit)? = null
    private val processKey = UUID.randomUUID().toString()

    fun prepare(roomId: String, share: Boolean, endpoints: List<String>, password: () -> String?, available: () -> Boolean) {
        val closing = connections.toList()
        stopRoom()
        room = roomId
        attemptedRevision = TransferRevision.current
        restart = { prepare(roomId, share, endpoints, password, available) }
        failure = null
        server = TransferServer(roomId, identity.fingerprint, {
            failure?.let { throw TransferException(it) }
            current
        }, password, { room == roomId && available() })
        fun announce(state: String, snapshot: HostedSnapshot? = null) {
            if (room != roomId) return
            onAdvertisement(roomId, TransferAdvertisement(listOf(1), "webrtc-datachannel", identity.publicKey,
                endpoints, state, snapshot?.manifest?.manifestId, snapshot?.manifest?.artifacts?.size, snapshot?.manifest?.totalBytes))
        }
        announce(if (share) "preparing" else "disabled")
        buildJob = scope.launch {
            closing.joinAll()
            buildMutex.withLock {
            try {
                val engine = session.captureTransferState() ?: throw TransferException(TransferErrorCode.LOAD_FAILED)
                if (engine.usesMods && !share) {
                    failure = TransferErrorCode.UNSUPPORTED_MOD
                    return@launch
                }
                transferRequire(!engine.usesMods || (!engine.hasLoadErrors && !engine.hasJvmMods), TransferErrorCode.UNSUPPORTED_MOD)
                val artifacts = mutableListOf<TransferArtifact>()
                val files = mutableMapOf<String, Path>()
                val owners = mutableMapOf<Pair<String, Int>, String>()
                if (engine.usesMods) {
                    transferRequire(engine.sources.size <= TransferLimits.ARTIFACTS, TransferErrorCode.LIMIT_EXCEEDED)
                    val prepared = engine.sources.map { source ->
                        val key = sourceKey(source)
                        Triple(source, key, key?.let { cache.findSource(it, source.title) })
                    }
                    cache.reserve(TransferLimits.TOTAL_BYTES, prepared.mapNotNull { it.third?.second })
                    for ([source, key, cached] in prepared) {
                        ensureActive()
                        (val first, val second) = cached ?: run {
                            val path = cache.root.resolve("${UUID.randomUUID()}.rwmod")
                            try {
                                val sourcePath = java.io.File(source.path).toPath()
                                val check = {
                                    ensureActive()
                                    transferRequire(TransferRevision.current == engine.revision, TransferErrorCode.MANIFEST_CHANGED)
                                }
                                (val sha256, val size, val summary) = try {
                                    if (Files.isDirectory(sourcePath)) PackageBuilder.fromDirectory(
                                        sourcePath,
                                        path,
                                        check
                                    )
                                    else PackageBuilder.fromArchive(sourcePath, path, check)
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (fastError: Throwable) {
                                    if (fastError !is TransferException ||
                                        fastError.code != TransferErrorCode.UNSAFE_PACKAGE ||
                                        !ModSourceMaterializer.needsFallback(sourcePath)
                                    ) throw fastError
                                    ensureActive()
                                    check()
                                    val raw = source.abstractPath.ifBlank { source.path }
                                    ModSourceMaterializer.packageFallback(
                                        EngineModSourceReader,
                                        raw,
                                        path,
                                        cache.root,
                                        check
                                    )
                                }
                                val artifact = TransferArtifact(UUID.randomUUID().toString(), source.title, null, "legacy-data", "rwmod",
                                    sha256,
                                    size, summary.unpackedBytes, summary.fileCount)
                                val canonical = cache.root.resolve("$sha256.rwmod")
                                if (canonical != path) {
                                    try {
                                        Files.move(path, canonical, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                                    } catch (_: AtomicMoveNotSupportedException) {
                                        Files.move(path, canonical, StandardCopyOption.REPLACE_EXISTING)
                                    }
                                }
                                cache.remember(canonical, artifact, key)
                                artifact to canonical
                            } catch (error: Throwable) {
                                Files.deleteIfExists(path)
                                throw error
                            }
                        }
                        artifacts += first
                        files[first.artifactId] = second
                        source.units.forEach { owners[it.name to it.configHash] = first.artifactId }
                        transferRequire(artifacts.sumOf { it.size } <= TransferLimits.TOTAL_BYTES, TransferErrorCode.LIMIT_EXCEEDED)
                    }
                }
                val manifest = TransferManifest(1, roomId, identity.fingerprint, UUID.randomUUID().toString(), engine.gameVersion, 1,
                    artifacts, if (engine.usesMods) engine.activeUnits.map { it.copy(artifactId = owners[it.name to it.configHash]) } else emptyList(),
                    artifacts.sumOf { it.size })
                manifest.validate(roomId, identity.fingerprint, engine.gameVersion)
                TransferFrameCodec.encode(TransferFrame(TransferHeader.Manifest(1, manifest)))
                transferRequire(engine.revision == TransferRevision.current && room == roomId, TransferErrorCode.MANIFEST_CHANGED)
                val snapshot = HostedSnapshot(manifest, files, engine.revision)
                current = snapshot
                announce("ready", snapshot)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (room == roomId) {
                    current = null
                    failure = (error as? TransferException)?.code ?: TransferErrorCode.UNSUPPORTED_MOD
                    logger.warn(error) { "Transfer manifest build failed for room $roomId: ${failure?.name}" }
                }
                announce("unsupported")
            }
            }
        }
    }

    fun accept(connection: WebRtcTransferConnection, peerIdentity: String) {
        val handler = server ?: run { connection.close(); return }
        val job = scope.launch(start = CoroutineStart.LAZY) {
            try { handler.serve(connection, peerIdentity) }
            finally { connection.close() }
        }
        connections += job
        job.invokeOnCompletion { connections.remove(job) }
        job.start()
    }

    fun refresh() {
        if (room != null && buildJob?.isActive != true && attemptedRevision != TransferRevision.current) restart?.invoke()
    }

    fun stopRoom() {
        room = null
        restart = null
        current = null
        buildJob?.cancel()
        buildJob = null
        connections.toList().forEach(Job::cancel)
        server = null
    }

    override fun close() {
        stopRoom()
        scope.cancel()
    }

    private fun sourceKey(source: LoadedModSource): String? {
        val digest = MessageDigest.getInstance("SHA-256")
        fun update(value: String) {
            digest.update(value.utf8())
            digest.update(0)
        }
        update(source.uuid)
        update(source.path)
        update(source.abstractPath)
        update(source.units.joinToString("\n") { "${it.name}\u0000${it.configHash}" })
        try {
            val path = java.io.File(source.path).toPath()
            when {
                Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) -> {
                    update("file")
                    update(Files.size(path).toString())
                    update(Files.getLastModifiedTime(path).toMillis().toString())
                }
                Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS) -> {
                    update("dir")
                    val entries = Files.walk(path).use { walk ->
                        walk.filter { it != path }.map { item ->
                            val attrs = Files.readAttributes(item, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                            val relative = path.relativize(item).joinToString("/")
                            "$relative\u0000${attrs.isDirectory}\u0000${attrs.size()}\u0000${attrs.lastModifiedTime().toMillis()}"
                        }.iterator().asSequence().toList().sorted()
                    }
                    update(entries.size.toString())
                    entries.forEach(::update)
                }
                else -> {
                    update("virtual")
                    update(processKey)
                    update(TransferRevision.current.toString())
                }
            }
        } catch (_: Exception) {
            return null
        }
        return digest.digest().hex()
    }
}
