package io.github.rwx.ui.model

data class MainMenuUiState(
    val items: List<MainMenuItem> = emptyList(),
    val overview: MainMenuOverview? = null,
)
