package io.github.rwx.ui.model

data class LevelSelectUiState(
    val revision: Long = 0,
    val currentMode: LevelSelectMode = LevelSelectMode.Skirmish,
    val title: String = currentMode.label,
    val availableModes: List<LevelSelectMode> = LevelSelectMode.entries,
    val maps: List<MapEntry> = emptyList(),
    val isLoading: Boolean = false,
    val loadError: String? = null,
) {
    internal fun resolveAction(requestRevision: Long, action: LevelSelectAction): LevelSelectAction? = when (action) {
        is LevelSelectAction.SelectMap -> if (requestRevision == revision && !isLoading && loadError == null) {
            maps.firstOrNull { it == action.map }?.let { LevelSelectAction.SelectMap(it) }
        } else null

        is LevelSelectAction.SelectMode -> action.takeIf { it.mode in availableModes }
        LevelSelectAction.Back -> action
    }
}
