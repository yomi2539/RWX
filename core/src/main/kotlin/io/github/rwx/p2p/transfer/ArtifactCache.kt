package io.github.rwx.p2p.transfer

import kotlinx.serialization.Serializable
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import java.util.UUID

@Serializable
private data class CachedArtifact(val fileName: String, val sha256: String, val size: Long, val modified: Long,
                                  val unpackedBytes: Long, val fileCount: Int,
                                  val sourceKeys: List<String> = emptyList())

internal class ArtifactCache(val root: Path) {
    private val index = root.resolve("verified.json")
    private val entries = mutableMapOf<String, CachedArtifact>()

    init {
        transferRequire(!Files.isSymbolicLink(root), TransferErrorCode.UNSAFE_PACKAGE)
        Files.createDirectories(root)
        if (Files.isRegularFile(index, LinkOption.NOFOLLOW_LINKS) && Files.size(index) <= 4 * 1024 * 1024) {
            runCatching { transferJson.decodeFromString<List<CachedArtifact>>(Files.readAllBytes(index).toString(Charsets.UTF_8)) }
                .getOrNull()
                ?.filter { (val fileName, val sha256) -> sha256.isContentHash() && safeName(fileName) }
                ?.forEach {
                    entries[it.sha256] = it.copy(sourceKeys = it.sourceKeys.filter(String::isContentHash).distinct())
                }
        }
    }

    @Synchronized
    fun find(artifact: TransferArtifact): Path? {
        val entry = entries[artifact.artifactSha256] ?: return null
        val path = validPath(entry)
        if (path == null) {
            entries.remove(entry.sha256)
            persist()
            return null
        }
        transferRequire(entry.size == artifact.size && entry.unpackedBytes == artifact.unpackedBytes && entry.fileCount == artifact.fileCount,
            TransferErrorCode.UNSAFE_PACKAGE)
        return path
    }

    @Synchronized
    fun findSource(sourceKey: String, displayName: String): Pair<TransferArtifact, Path>? {
        val entry = entries.values.firstOrNull { sourceKey in it.sourceKeys } ?: return null
        val path = validPath(entry)
        if (path == null) {
            entries.remove(entry.sha256)
            persist()
            return null
        }
        val artifact = TransferArtifact(UUID.randomUUID().toString(), displayName, null, "legacy-data", "rwmod",
            entry.sha256, entry.size, entry.unpackedBytes, entry.fileCount)
        return artifact to path
    }

    @Synchronized
    fun remember(path: Path, artifact: TransferArtifact, sourceKey: String? = null) {
        transferRequire(path.parent == root && safeName(path.fileName.toString()) && Files.size(path) == artifact.size)
        val sourceKeys = buildList {
            addAll(entries[artifact.artifactSha256]?.sourceKeys.orEmpty())
            if (sourceKey != null) add(sourceKey)
        }.distinct()
        entries[artifact.artifactSha256] = CachedArtifact(path.fileName.toString(), artifact.artifactSha256, artifact.size,
            Files.getLastModifiedTime(path).toMillis(), artifact.unpackedBytes, artifact.fileCount, sourceKeys)
        persist()
    }

    @Synchronized
    fun reserve(bytes: Long, protected: Collection<Path> = emptyList()) {
        transferRequire(bytes in 0..TransferLimits.TOTAL_BYTES, TransferErrorCode.LIMIT_EXCEEDED)
        val keep = protected.toMutableSet().apply {
            add(index)
            protected.filter { it.fileName.toString().endsWith(".part") }.forEach {
                add(it.resolveSibling(it.fileName.toString().removeSuffix(".part") + ".json"))
            }
        }
        val referenced = entries.values.mapTo(mutableSetOf()) { root.resolve(it.fileName) }
        val candidates = Files.list(root).use { stream ->
            stream.filter { it != index && Files.isRegularFile(it, LinkOption.NOFOLLOW_LINKS) &&
                (safeName(it.fileName.toString()) || Regex("[0-9a-f]{64}\\.json").matches(it.fileName.toString())) }
                .iterator().asSequence().toList()
        }.sortedBy { Files.getLastModifiedTime(it).toMillis() }
        var used = candidates.sumOf { Files.size(it) }
        val now = System.currentTimeMillis()
        for (path in candidates) {
            if (path in keep) continue
            if (path.fileName.toString().endsWith(".rwmod") && path !in referenced) {
                val size = Files.size(path)
                Files.delete(path)
                used -= size
                continue
            }
            if (used + bytes <= TransferLimits.CACHE_BYTES && now - Files.getLastModifiedTime(path).toMillis() < TransferLimits.CACHE_TTL_MS) continue
            val size = Files.size(path)
            Files.delete(path)
            used -= size
        }
        transferRequire(used + bytes <= TransferLimits.CACHE_BYTES, TransferErrorCode.LIMIT_EXCEEDED)
        val usableSpace = runCatching { root.toFile().usableSpace }.getOrDefault(Long.MAX_VALUE)
        transferRequire(usableSpace >= bytes + 256L * 1024 * 1024, TransferErrorCode.DISK_FULL)
    }

    private fun validPath(entry: CachedArtifact): Path? {
        val path = root.resolve(entry.fileName)
        return path.takeIf {
            Files.isRegularFile(it, LinkOption.NOFOLLOW_LINKS) && Files.size(it) == entry.size &&
                Files.getLastModifiedTime(it).toMillis() == entry.modified
        }
    }

    private fun persist() {
        TransferFiles.atomicWrite(index, transferJson.encodeToString(entries.values.toList()).utf8())
    }

    private fun safeName(value: String): Boolean = Regex("[0-9a-f-]+\\.(part|rwmod|tmp)").matches(value)
}
