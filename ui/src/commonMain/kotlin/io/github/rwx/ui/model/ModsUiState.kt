package io.github.rwx.ui.model

import io.github.rwx.mod.ModCatalogEntry

data class ModsUiState(
    val revision: Long = 0,
    val mods: List<ModCatalogEntry> = emptyList(),
    val noticeText: String = "",
    val noticeRevision: Long = 0,
) {
    internal fun resolveAction(requestRevision: Long, action: ModsAction): ModsAction? {
        if (action == ModsAction.Back) return action
        if (action is ModsAction.ConsumeNotice) return action
        if (requestRevision != revision) return null
        val modId = when (action) {
            is ModsAction.ToggleEnable -> action.modId
            is ModsAction.Delete -> action.modId
            is ModsAction.ShowDescription -> action.modId
            is ModsAction.ShowError -> action.modId
            is ModsAction.OpenSettings -> action.modId
            else -> return action
        }
        val mod = mods.singleOrNull { it.id == modId && modId.isNotBlank() } ?: return null
        return action.takeUnless {
            (it is ModsAction.ShowDescription && mod.description.isBlank()) ||
                (it is ModsAction.ShowError && mod.errorMessage.isNullOrBlank())
        }
    }
}
