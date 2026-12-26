package io.github.rwx.ui

/** Only destinations rendered by Compose belong to the page stack. */
enum class PageRoute {
    MainMenu, LevelSelect, ReplaySelect, Settings, Loading, Multiplayer, Mods, ResourceBrowser, BattleRoom,
}

data class NavigationEntry(val id: Long, val screen: PageRoute)

data class NavigationSnapshot(val entries: List<NavigationEntry>) {
    init {
        require(entries.isNotEmpty()) { "The navigation stack must have a root" }
        require(entries.map { it.id }.distinct().size == entries.size) { "Navigation entry IDs must be unique" }
    }
    val current: NavigationEntry get() = entries.last()
}
