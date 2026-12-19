package io.github.rwx.ui.host

import io.github.rwx.mod.ModCatalogEntry
import io.github.rwx.ui.model.ModsAction
import io.github.rwx.ui.model.ModsUiState


class ModsSceneHost(
    private val onAction: (ModsAction) -> Unit = {},
) {
    private var uiState = ModsUiState()
    fun updateMods(mods: List<ModCatalogEntry>, statusText: String = "") {
        val revision = uiState.revision + 1
        val entries = mods.toList()
        uiState = if (statusText.isNotBlank()) {
            ModsUiState(revision, entries, statusText, uiState.noticeRevision + 1)
        } else {
            ModsUiState(revision, entries, uiState.noticeText, uiState.noticeRevision)
        }
    }

    fun dispatch(action: ModsAction) = onAction(action)

    fun consumeNotice(noticeRevision: Long) {
        if (uiState.noticeRevision == noticeRevision) {
            uiState = uiState.copy(noticeText = "")
        }
    }

    fun snapshot(): ModsUiState = uiState
}
