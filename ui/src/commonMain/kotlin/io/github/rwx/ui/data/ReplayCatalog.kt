package io.github.rwx.ui.data

import com.corrodinggames.rts.gameFramework.Utility
import com.corrodinggames.rts.gameFramework.file.FileHelper
import io.github.rwx.i18n.I18n
import io.github.rwx.ui.model.ReplayEntry
import java.text.SimpleDateFormat
import java.util.*

class ReplayCatalog : ReplayCatalogSource {
    override fun items(): List<ReplayEntry> {
        return FileHelper.listFiles(REPLAY_DIRECTORY)
            ?.asSequence()
            ?.filter { it.substringAfterLast('/').endsWith(".replay", ignoreCase = true) }
            ?.map { entry ->
                val replayPath = Utility.joinPath(REPLAY_DIRECTORY, entry)
                Triple(entry, replayPath, FileHelper.getLastModified(replayPath))
            }
            ?.sortedByDescending { [_, _, lastModified] -> lastModified }
            ?.mapIndexed { index, [entry, replayPath, lastModified] ->
                val fileName = entry.substringAfterLast('/')
                ReplayEntry(
                    id = index,
                    fileName = fileName,
                    displayName = displayName(fileName),
                    replayName = entry,
                    modifiedAt = modifiedAt(lastModified),
                    sizeLabel = sizeLabel(FileHelper.getFileLength(replayPath)),
                )
            }
            ?.toList()
            ?: emptyList()
    }

    companion object {
        private const val REPLAY_DIRECTORY = "/SD/rustedWarfare/replays"
        private val whitespaceRegex = Regex("""\s+""")
        private val replayExtensionRegex = Regex("""\.replay$""", RegexOption.IGNORE_CASE)
        private val dateFormat = ThreadLocal.withInitial {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        }

        fun displayName(fileName: String): String =
            fileName
                .replace(replayExtensionRegex, "")
                .replace('_', ' ')
                .replace(whitespaceRegex, " ")
                .trim()

        fun modifiedAt(lastModifiedMillis: Long): String {
            if (lastModifiedMillis <= 0L) return I18n.replay.unknownTime()
            return dateFormat.get().format(Date(lastModifiedMillis))
        }

        fun sizeLabel(bytes: Long): String {
            if (bytes <= 0L) return I18n.replay.unknownSize()
            val kib = bytes / 1024.0
            if (kib < 1024.0) return "%.1f KiB".format(Locale.US, kib)
            return "%.1f MiB".format(Locale.US, kib / 1024.0)
        }
    }
}

fun interface ReplayCatalogSource { fun items(): List<ReplayEntry> }

fun interface ReplayCatalogFactory {
    fun create(): ReplayCatalogSource
}
