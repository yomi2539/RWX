package io.github.rwx.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppNavigator(
    initialPage: PageRoute = PageRoute.Loading,
    private val onStateChanged: (AppFlowState) -> Unit = {},
) {
    private var nextId = 1L
    private fun stack(page: PageRoute) = NavigationSnapshot(listOf(NavigationEntry(nextId++, page)))
    private val mutableState = MutableStateFlow<AppFlowState>(
        if (initialPage == PageRoute.Loading) {
            AppFlowState.Loading(stack(initialPage), LaunchTarget.Page(PageRoute.MainMenu), StartupPhase.EngineDeferred)
        } else AppFlowState.Pages(stack(initialPage))
    )
    val state: StateFlow<AppFlowState> = mutableState.asStateFlow()
    val snapshot: AppFlowState get() = mutableState.value
    val navigation: NavigationSnapshot get() = snapshot.navigation
    val current: PageRoute? get() = snapshot.page
    val previous: PageRoute get() = navigation.entries.dropLast(1).lastOrNull()?.screen ?: PageRoute.MainMenu

    fun push(page: PageRoute) {
        val current = snapshot
        if (current is AppFlowState.Loading || current.page == page) return
        val pages = current as? AppFlowState.Pages
        val entries = pages?.navigation?.entries.orEmpty()
        publish(AppFlowState.Pages(NavigationSnapshot(entries + NavigationEntry(nextId++, page)), current.game))
    }

    fun replace(page: PageRoute) {
        val current = snapshot as? AppFlowState.Pages ?: return
        if (current.page == page) return
        publish(current.copy(navigation = NavigationSnapshot(current.navigation.entries.dropLast(1) + NavigationEntry(nextId++, page))))
    }

    fun resetTo(page: PageRoute) {
        val current = snapshot
        if (current is AppFlowState.Pages && current.returnToGame == null &&
            current.navigation.entries.size == 1 && current.page == page) return
        publish(AppFlowState.Pages(stack(page)))
    }

    fun pop(): Boolean {
        val pages = snapshot as? AppFlowState.Pages ?: return false
        if (pages.navigation.entries.size > 1) {
            publish(pages.copy(navigation = NavigationSnapshot(pages.navigation.entries.dropLast(1))))
        } else {
            publish(pages.returnToGame ?: return false)
        }
        return true
    }

    fun popTo(page: PageRoute, inclusive: Boolean = false): Boolean {
        val current = snapshot
        if (current is AppFlowState.Loading) return false
        val entries = current.navigation.entries
        val index = entries.indexOfLast { it.screen == page }
        if (index < 0 || (inclusive && index == 0)) return false
        val retained = NavigationSnapshot(entries.take(index + if (inclusive) 0 else 1))
        publish(AppFlowState.Pages(retained, (current as? AppFlowState.Pages)?.returnToGame))
        return true
    }

    fun beginStartup(target: LaunchTarget, phase: StartupPhase) {
        publish(AppFlowState.Loading(stack(PageRoute.Loading), target, phase))
    }

    fun advanceStartup(phase: StartupPhase) {
        val loading = snapshot as? AppFlowState.Loading ?: return
        val allowed = when (loading.phase) {
            StartupPhase.EngineDeferred -> phase == StartupPhase.EngineRequested
            StartupPhase.EngineRequested -> phase == StartupPhase.EngineAwaiting
            StartupPhase.EngineAwaiting -> false
            StartupPhase.BackgroundDeferred -> phase == StartupPhase.BackgroundRequested
            StartupPhase.BackgroundRequested -> phase == StartupPhase.BackgroundAwaiting
            StartupPhase.BackgroundAwaiting -> phase == StartupPhase.BackgroundReadyFrame
            StartupPhase.BackgroundReadyFrame -> phase == StartupPhase.BackgroundAwaiting
        }
        if (!allowed) return
        publish(loading.copy(phase = phase))
    }

    fun completeStartup() {
        val loading = snapshot as? AppFlowState.Loading ?: return
        if (loading.phase != StartupPhase.EngineAwaiting && loading.phase != StartupPhase.BackgroundReadyFrame) return
        when (val target = loading.target) {
            is LaunchTarget.Page -> resetTo(target.route)
            LaunchTarget.Game -> publish(AppFlowState.Playing(stack(PageRoute.MainMenu)))
        }
    }

    fun enterGame() {
        val current = snapshot
        publish(current.game ?: AppFlowState.Playing(gameNavigation(current)))
    }

    fun startGame(mapPath: String, failureReturn: PageRoute) {
        val current = snapshot
        val returnPage = failureReturn.takeUnless { it == PageRoute.Loading } ?: PageRoute.MainMenu
        publish(AppFlowState.Playing(gameNavigation(current), GamePhase.Starting(mapPath, returnPage)))
    }

    private fun gameNavigation(state: AppFlowState): NavigationSnapshot = when (state) {
        is AppFlowState.Loading -> stack(PageRoute.MainMenu)
        else -> state.game?.navigation ?: state.navigation
    }

    fun markGameReady() = updateGamePhase(GamePhase.Running)

    fun clearGameStart() {
        if (snapshot.game?.phase is GamePhase.Starting) updateGamePhase(GamePhase.Awaiting)
    }

    fun failGameStart() {
        val game = snapshot.game ?: return
        val start = game.phase as? GamePhase.Starting ?: return
        val entries = game.navigation.entries
        val index = entries.indexOfLast { it.screen == start.failureReturn }
        if (index < 0) resetTo(start.failureReturn)
        else publish(AppFlowState.Pages(NavigationSnapshot(entries.take(index + 1))))
    }

    fun openModWindow() {
        val game = snapshot as? AppFlowState.Playing ?: return
        publish(AppFlowState.ModWindow(game))
    }

    fun closeModWindow() {
        val window = snapshot as? AppFlowState.ModWindow ?: return
        publish(window.playing)
    }

    private fun updateGamePhase(phase: GamePhase) {
        when (val current = snapshot) {
            is AppFlowState.Playing -> publish(current.copy(phase = phase))
            is AppFlowState.ModWindow -> publish(current.copy(playing = current.playing.copy(phase = phase)))
            is AppFlowState.Pages -> current.returnToGame?.let { publish(current.copy(returnToGame = it.copy(phase = phase))) }
            is AppFlowState.Loading -> Unit
        }
    }

    private fun publish(next: AppFlowState) {
        val previous = snapshot
        if (next == previous) return
        mutableState.value = next
        if (next.page != previous.page || next.navigation.current.id != previous.navigation.current.id ||
            next::class != previous::class) onStateChanged(next)
    }
}
