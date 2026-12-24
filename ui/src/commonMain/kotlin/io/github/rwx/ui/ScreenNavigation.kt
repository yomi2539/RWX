package io.github.rwx.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


enum class AppScreen {
    MainMenu,
    LevelSelect,
    ReplaySelect,
    Settings,
    Loading,
    InGame,
    Multiplayer,
    Mods,
    ResourceBrowser,
    BattleRoom,
    ModWindow,
}

data class NavigationEntry(val id: Long, val screen: AppScreen)

data class NavigationSnapshot(val entries: List<NavigationEntry>) {
    init {
        require(entries.isNotEmpty()) { "The navigation stack must have a root" }
        require(entries.map { it.id }.distinct().size == entries.size) { "Navigation entry IDs must be unique" }
    }

    val current: NavigationEntry get() = entries.last()
}

val AppScreen.isComposePage: Boolean
    get() = this != AppScreen.InGame && this != AppScreen.ModWindow

class AppNavigator(
    initialScreen: AppScreen = AppScreen.MainMenu,
    private val onScreenChanged: (AppScreen) -> Unit = {},
) {
    private var nextId = 1L
    var snapshot = NavigationSnapshot(listOf(NavigationEntry(nextId++, initialScreen)))
        private set

    private val mutableNavigation = MutableStateFlow(snapshot)
    val state: StateFlow<NavigationSnapshot> = mutableNavigation.asStateFlow()

    val current: AppScreen get() = snapshot.current.screen
    val previous: AppScreen get() = snapshot.entries.dropLast(1).lastOrNull()?.screen ?: AppScreen.MainMenu
    val canPop: Boolean get() = snapshot.entries.size > 1

    fun push(screen: AppScreen) {
        if (current == screen) return
        publish(snapshot.entries + NavigationEntry(nextId++, screen))
    }

    fun replace(screen: AppScreen) {
        if (current == screen) return
        publish(snapshot.entries.dropLast(1) + NavigationEntry(nextId++, screen))
    }

    fun resetTo(screen: AppScreen) {
        if (!canPop && current == screen) return
        publish(listOf(NavigationEntry(nextId++, screen)))
    }

    fun pop(): Boolean {
        if (!canPop) return false
        publish(snapshot.entries.dropLast(1))
        return true
    }

    fun popTo(screen: AppScreen, inclusive: Boolean = false): Boolean {
        val index = snapshot.entries.indexOfLast { it.screen == screen }
        if (index < 0 || (inclusive && index == 0)) return false
        val retained = snapshot.entries.take(index + if (inclusive) 0 else 1)
        if (retained.size != snapshot.entries.size) publish(retained)
        return true
    }

    private fun publish(entries: List<NavigationEntry>) {
        snapshot = NavigationSnapshot(entries)
        onScreenChanged(current)
        mutableNavigation.value = snapshot
    }
}
