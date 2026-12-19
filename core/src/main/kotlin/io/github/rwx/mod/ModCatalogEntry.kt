package io.github.rwx.mod

data class ModCatalogEntry(
    val info: ModManifest,
    val isEnabled: Boolean,
    val errorMessage: String? = null,
    val path: String = "",
    val hasSettingsPanel: Boolean = false,
) {
    val id: String get() = info.id
    val name: String get() = info.name
    val author: String? get() = (info as? JvmModManifest)?.author
    val description: String get() = info.description
    val version: String? get() = (info as? JvmModManifest)?.version
    val thumbnail: String? = (info as? JvmModManifest)?.thumbnail

}


