package io.github.rwx.p2p.transfer

import io.github.rwx.p2p.DhtIdentity

import io.github.rwx.PlatformStorage
import io.github.rwx.p2p.P2PRoomService
import io.github.rwx.p2p.PreparedP2PPeer
import io.github.rwx.session.GameLoadingStatus
import io.github.rwx.session.GameSession
import io.github.rwx.session.launchOnIO
import kotlinx.coroutines.*
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

sealed interface ModTransferPreparationProgress {
    data object Checking : ModTransferPreparationProgress
    data object Waiting : ModTransferPreparationProgress
    data class Downloading(val completedBytes: Long, val totalBytes: Long) : ModTransferPreparationProgress
    data class Loading(val status: GameLoadingStatus? = null) : ModTransferPreparationProgress
}

interface ModTransferPreparationCallbacks {
    fun checkActive()
    suspend fun confirmManualJoin(): Boolean
    suspend fun confirmHost(fingerprint: String): Boolean
    suspend fun requestPassword(): String?
    fun updateProgress(progress: ModTransferPreparationProgress)
}

/** Owns transfer storage and engine transactions; the frontend supplies user decisions. */
class RoomModTransfer(
    private val game: GameSession,
    private val storage: () -> PlatformStorage,
    private val lobby: P2PRoomService,
) : AutoCloseable {
    private val cache by lazy { ArtifactCache(storage().cacheDir.file.toPath().resolve("transfer")) }
    private val host by lazy {
        TransferHostRepository(game, lobby.identity, cache, lobby::updateTransferAdvertisement)
    }

    fun beginJoin(roomId: String): Join = Join(roomId)

    fun startHost(roomId: String, share: Boolean) {
        lobby.setTransferHandler(host::accept)
        host.prepare(roomId, share, lobby.signalingEndpoints(), lobby::hostPassword, lobby::hostIsJoinable)
    }

    fun refreshHost() = host.refresh()
    fun stopHost() = host.stopRoom()
    override fun close() = host.close()

    inner class Join internal constructor(private val roomId: String) {
        @Volatile private var transaction: InstallTransaction? = null
        private var password: String? = null
        private var manifestId: String? = null
        private val downloads = mutableMapOf<String, Long>()
        private val received = ConcurrentHashMap<String, Long>()

        suspend fun prepare(peer: PreparedP2PPeer, callbacks: ModTransferPreparationCallbacks) {
            val summary = peer.room.transfer!!
            if (summary.state == "disabled" || summary.state == "unsupported") {
                if (!callbacks.confirmManualJoin()) throw CancellationException()
                return
            }
            val fingerprint = DhtIdentity.decode(summary.hostKey!!, maximum = DhtIdentity.MAX_KEY_BYTES).sha256()
            val trustFile = storage().localDir.file.toPath().resolve("trusted-transfer-hosts.json")
            val trusted = if (Files.isRegularFile(trustFile) && Files.size(trustFile) <= 128 * 1024) {
                runCatching {
                    transferJson.decodeFromString<List<String>>(Files.readAllBytes(trustFile).toString(Charsets.UTF_8))
                }.getOrDefault(emptyList())
            } else emptyList()
            var confirmedHost = fingerprint in trusted
            var reconnects = 0
            while (true) {
                callbacks.checkActive()
                val connection = lobby.openTransfer(peer)
                try {
                    val local = game.captureTransferState() ?: throw TransferException(TransferErrorCode.LOAD_FAILED)
                    transferRequire(!local.hasJvmMods, TransferErrorCode.UNSUPPORTED_MOD)
                    TransferClient(connection, roomId, fingerprint, local.gameVersion).use { client ->
                        if (client.hello()) {
                            if (!confirmedHost) {
                                if (!callbacks.confirmHost(fingerprint)) throw CancellationException()
                                TransferFiles.atomicWrite(trustFile, transferJson.encodeToString((trusted + fingerprint).distinct()).utf8())
                                confirmedHost = true
                            }
                            var tries = 0
                            while (true) {
                                val suppliedPassword = password ?: callbacks.requestPassword() ?: throw CancellationException()
                                try {
                                    client.authorize(suppliedPassword)
                                    password = suppliedPassword
                                    break
                                } catch (error: TransferException) {
                                    password = null
                                    if (error.code != TransferErrorCode.AUTH_FAILED || ++tries >= 3) throw error
                                }
                            }
                        }
                        val manifest = awaitManifest(client, callbacks)
                        transferRequire(manifestId == null || manifestId == manifest.manifestId, TransferErrorCode.MANIFEST_CHANGED)
                        manifestId = manifest.manifestId
                        callbacks.updateProgress(ModTransferPreparationProgress.Checking)
                        val loaded = local.units.map { it.name to it.configHash }.toSet()
                        if (manifest.requiredUnits.all { (it.name to it.configHash) in loaded }) {
                            client.validate(manifest)
                            return
                        }
                        val sources = local.sources.associateWith { source -> source.units.map { it.name to it.configHash }.toSet() }
                        val reused = mutableSetOf<String>()
                        val missing = manifest.artifacts.filter { artifact ->
                            val requirements = manifest.requiredUnits.filter { it.artifactId == artifact.artifactId }
                            val source = if (requirements.isEmpty()) null else sources.entries.firstOrNull { (_, units) ->
                                requirements.all { (it.name to it.configHash) in units }
                            }?.key
                            if (source != null) reused += source.uuid
                            source == null
                        }
                        val files = mutableMapOf<TransferArtifact, Path>()
                        missing.forEach { artifact -> cache.find(artifact)?.let { files[artifact] = it } }
                        val needed = missing.filter { it !in files }
                        needed.forEach { downloads.putIfAbsent(it.artifactSha256, it.size) }
                        cache.reserve(needed.sumOf { it.size }, files.values)
                        for (artifact in needed) {
                            callbacks.checkActive()
                            val path = client.download(manifest, artifact, cache.root) { completed ->
                                callbacks.checkActive()
                                received[artifact.artifactSha256] = completed
                                callbacks.updateProgress(ModTransferPreparationProgress.Downloading(
                                    completedBytes = received.values.sum(),
                                    totalBytes = downloads.values.sum(),
                                ))
                            }
                            cache.remember(path, artifact)
                            files[artifact] = path
                        }
                        client.validate(manifest)
                        val installing = InstallTransaction(storage(), game, cache, local.selection)
                        transaction = installing
                        files.forEach { (artifact, path) -> installing.install(artifact, path) }
                        callbacks.updateProgress(ModTransferPreparationProgress.Loading())
                        val reloadWatcher = launchOnIO("transfer-reload-status") {
                            while (isActive) {
                                callbacks.updateProgress(ModTransferPreparationProgress.Loading(game.loadingStatus()))
                                delay(100.milliseconds)
                            }
                        }
                        try {
                            installing.apply(reused, manifest)
                        } finally {
                            reloadWatcher.cancel()
                        }
                        currentCoroutineContext().ensureActive()
                        client.validate(manifest)
                        return
                    }
                } catch (error: Exception) {
                    val reconnectable = (error is IOException && error !is TransferException) || error is TimeoutCancellationException
                    if (!reconnectable || transaction != null || reconnects++ >= 2) throw error
                    delay(1.seconds)
                } finally {
                    connection.close()
                }
            }
        }

        private suspend fun awaitManifest(client: TransferClient, callbacks: ModTransferPreparationCallbacks): TransferManifest {
            while (true) {
                callbacks.checkActive()
                try {
                    return client.manifest()
                } catch (error: TransferException) {
                    if (error.code != TransferErrorCode.NOT_READY && error.code != TransferErrorCode.BUSY) throw error
                    callbacks.updateProgress(ModTransferPreparationProgress.Waiting)
                    delay(2.seconds)
                }
            }
        }

        suspend fun restore() {
            try {
                transaction?.restore()
            } finally {
                password = null
            }
        }
    }
}
