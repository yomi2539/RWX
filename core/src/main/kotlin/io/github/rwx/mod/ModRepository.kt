package io.github.rwx.mod

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.mod.ModInfo
import com.corrodinggames.rts.gameFramework.mod.ModManager
import io.github.rwx.PlatformStorage
import io.github.rwx.PreferenceStorage
import io.github.rwx.mod.registry.ModFrontendBridge
import io.github.rwx.mod.ModCatalogEntry
import java.io.File
import java.util.*

data class ModImportResult(
    val imported: Boolean,
    val message: String,
)

class ModRepository(
    private val storage: PlatformStorage,
    private val preferenceStorage: PreferenceStorage,
) {

    fun hasEnabledMods(): Boolean = liveModManager()?.mods?.any { !it.disabled } == true

    fun listMods(): List<ModCatalogEntry> {
        val manager = liveModManager() ?: return emptyList()
        if (manager.mods.isEmpty()) {
            this.runCatching {
                manager.loadAndApply()
            }
        }
        val jvmModManifests = manager.jvmMods.mapNotNull {
            it.manifest
        }
        val legacyModEntries = manager.mods.mapNotNull { modInfo ->
            val manifest = (jvmModManifests.firstOrNull { it.id == modInfo.id }
                ?: modInfo).apply {
                if (this is JvmModManifest)
                    this.description = modInfo.fullDescription
            }
            ModCatalogEntry(
                manifest,
                !modInfo.disabled,
                modInfo.statusMessage(),
                modInfo.path,
                hasSettingsPanel = ModFrontendBridge.hasSettingsPanel(manifest.id),
            )
        }
        return legacyModEntries
    }

    fun importMod(path: String): ModImportResult {
        val source = File(path.trim().trim('"', '\'')).absoluteFile
        if (!source.exists()) {
            return ModImportResult(false, "Import failed: file does not exist")
        }
        if (!source.isModFileCandidate()) {
            return ModImportResult(false, "Import failed: unsupported mod file")
        }

        val targetRoot = storage.unitsDir.file.also { it.mkdirs() }
        val target = uniqueDestination(targetRoot, source.name)
        return runCatching {
            source.copyTo(target, overwrite = false)
            liveModManager()?.let { manager ->
                manager.loadAllMods()
                manager.loadModSelection()
            }
            ModImportResult(true, "Imported ${source.name}")
        }.getOrElse { error ->
            ModImportResult(false, "Import failed: ${error.message ?: error.javaClass.simpleName}")
        }
    }

    fun toggleEnabled(modId: String) {
        val manager = liveModManager() ?: return
        val mod = manager.mods.firstOrNull { it.uuid == modId } ?: return
        val enabling = mod.disabled
        mod.disabled = !mod.disabled
        if (!enabling) {
            manager.disposeJvmMod(modId)
        }
    }

    fun disableAll() {
        liveModManager()?.disableAllMods()
    }

    fun applyChanges() {
        val manager = liveModManager() ?: return
        manager.saveModSelection()
        GameEngine.getInstance()?.settingsEngine?.save()
        preferenceStorage.flush()
    }

    fun reloadAvailableMods() {
        liveModManager()?.loadAndApply()
    }

    fun reloadAppliedMods() {
        val manager = liveModManager() ?: return
        manager.saveModSelection()
        manager.applyAndSaveMods()
    }

    fun delete(modId: String): Boolean {
        val manager = liveModManager() ?: return false
        val mod = manager.mods.firstOrNull { it.uuid == modId } ?: return false
        val deleted = mod.delete()
        if (deleted) {
            manager.removeMod(mod)
            manager.saveModSelection()
            GameEngine.getInstance()?.settingsEngine?.save()
        }
        return deleted
    }

    private fun liveModManager(): ModManager? =
        GameEngine.getInstance()?.modManager

    private fun ModInfo.statusMessage(): String? {
        val messages = buildList {
            firstError?.let(::add)
            errors.forEach { if (it != firstError) add(it) }
        }
        if (messages.isEmpty()) return errorsAndWarnings
        val shown = messages.take(3)
        val hidden = messages.size - shown.size
        return buildString {
            append(shown.joinToString("\n"))
            if (hidden > 0) append("\n$hidden more errors...")
        }
    }

    private fun File.isModFileCandidate(): Boolean =
        isFile && extension.lowercase(Locale.ROOT) in SUPPORTED_MOD_FILE_EXTENSIONS

    private fun uniqueDestination(root: File, sourceName: String): File {
        val first = File(root, sourceName)
        if (!first.exists()) {
            return first
        }
        val base = first.nameWithoutExtension.ifBlank { first.name }
        val extension = first.extension.takeIf { it.isNotBlank() }?.let { ".$it" }.orEmpty()
        for (index in 1..999) {
            val candidate = File(root, "$base-$index$extension")
            if (!candidate.exists()) {
                return candidate
            }
        }
        return File(root, "$base-${System.currentTimeMillis()}$extension")
    }

    companion object {
        private val SUPPORTED_MOD_FILE_EXTENSIONS = setOf("rwmod", "zip", "jar", "ini")
    }
}

