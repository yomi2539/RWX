package io.github.rwx.ui.component

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import androidx.savedstate.read
import io.github.rwx.app.AppAction
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.NavigationEntry
import io.github.rwx.ui.isComposePage
import io.github.rwx.ui.viewmodel.LocalPageViewModel
import io.github.rwx.ui.viewmodel.LocalUiViewModelOwner
import io.github.rwx.ui.viewmodel.PageViewModel
import io.github.rwx.ui.viewmodel.UiViewModelOwner

private const val emptyRoute = "empty"
private const val entryIdArgument = "entryId"

private fun NavigationEntry.route(): String = "${screen.name}/$id"
private fun NavBackStackEntry.pageId(): Long? = arguments?.read {
    if (contains(entryIdArgument)) getLong(entryIdArgument) else null
}

internal class AppNavigationPresentation(
    val controller: NavHostController,
    val state: AppUiState,
    val pages: Map<Long, AppUiState>,
    val stateHolder: SaveableStateHolder,
    val visibilityProgress: State<Float>,
    val isVisible: Boolean,
    val direction: Float,
    val isPresent: Boolean,
    val isTransitioning: Boolean,
) {
    fun withState(state: AppUiState): AppNavigationPresentation =
        AppNavigationPresentation(controller, state, pages, stateHolder, visibilityProgress, isVisible, direction, isPresent, isTransitioning)
}

@Composable
internal fun rememberAppNavigationPresentation(state: AppUiState): AppNavigationPresentation {
    val controller = rememberNavController()
    val navigator = controller.navigatorProvider.getNavigator<ComposeNavigator>("composable")
    val renderedBackStack by controller.currentBackStack.collectAsStateWithLifecycle()
    val renderedEntries = renderedBackStack.filter { it.destination is ComposeNavigator.Destination }
    val visibleEntries by controller.visibleEntries.collectAsStateWithLifecycle()
    val visiblePages = visibleEntries.filter { it.destination is ComposeNavigator.Destination }
    val targetEntries = state.navigation.entries.filter { it.screen.isComposePage }
    val allowed = state.composeEnabled && !state.legacyOverlayVisible
    val visible = allowed && state.showComposeOverlay && state.screen.isComposePage
    val visibilityProgress = animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (allowed && state.enableAnimations) {
            tween(if (visible) 560 else 360, easing = LinearEasing)
        } else snap(),
        label = "page-visibility",
    )
    val present by remember(allowed, visible, state.enableAnimations, visibilityProgress) {
        derivedStateOf { allowed && (visible || (state.enableAnimations && visibilityProgress.value > 0f)) }
    }
    val revealing by remember(visible, visibilityProgress) {
        derivedStateOf { visibilityProgress.value != (if (visible) 1f else 0f) }
    }
    val transitioning = present && (
            revealing ||
                    renderedEntries.mapNotNull { it.pageId() } != targetEntries.map { it.id } ||
                    visiblePages.size > 1
            )
    val direction = remember(state.navigation) {
        val previousId = renderedEntries.lastOrNull()?.pageId()
        if (state.screen == AppScreen.MainMenu ||
            (previousId != null && state.navigation.current.id < previousId)
        ) -1f else 1f
    }
    val retained = remember { mutableStateMapOf<Long, AppUiState>() }
    val stateHolder = rememberSaveableStateHolder()
    val savedKeys = remember { mutableMapOf<Long, String>() }
    SideEffect {
        retained.putAll(state.pageSnapshots.filterValues { it.screen.isComposePage })
        if (state.screen.isComposePage) {
            retained[state.navigation.current.id] = state.copy(pageSnapshots = emptyMap())
        }
        val activeIds = state.navigation.entries.map { it.id }.toSet() + visibleEntries.mapNotNull { it.pageId() }
        retained.keys.retainAll(activeIds)
        savedKeys.keys.filter { it !in activeIds }.forEach { id ->
            savedKeys.remove(id)?.let(stateHolder::removeState)
        }
        retained.forEach { [id, page] ->
            val key = page.saveableKey(id)
            val previousKey = savedKeys.put(id, key)
            if (previousKey != null && previousKey != key) stateHolder.removeState(previousKey)
        }
    }
    LaunchedEffect(state.navigation) {
        // Compare IDs as well as destinations so replace/reset and repeated pages stay distinct.
        val rendered = navigator.backStack.value.mapNotNull { entry ->
            val id = entry.pageId() ?: return@mapNotNull null
            val route = entry.destination.route ?: return@mapNotNull null
            NavigationEntry(id, AppScreen.valueOf(route.substringBefore('/')))
        }
        val shared = rendered.zip(targetEntries).takeWhile { [old, next] -> old == next }.size
        if (shared < rendered.size) {
            controller.popBackStack(
                if (shared == 0) emptyRoute else targetEntries[shared - 1].route(),
                inclusive = false
            )
        }
        targetEntries.drop(shared).forEach { controller.navigate(it.route()) }
    }
    return AppNavigationPresentation(controller, state, retained, stateHolder, visibilityProgress, visible, direction, present, transitioning)
}

private fun AppUiState.saveableKey(id: Long): String = "$id:${battleRoom?.revision ?: 0L}"

internal fun Modifier.blockInputWhile(blocked: Boolean): Modifier =
    if (!blocked) this else onPreviewKeyEvent { true }.pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
        }
    }

private class NavigationStoreOwner : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()
}

@Composable
internal fun AppNavHost(presentation: AppNavigationPresentation, dispatch: (AppAction) -> Unit) {
    val owner = remember { NavigationStoreOwner() }
    val initialEntryId = remember { presentation.state.navigation.current.id }
    val fallbackLifecycleOwner = remember { UiViewModelOwner() }
    val lifecycleOwner = LocalUiViewModelOwner.current ?: fallbackLifecycleOwner
    // Native Back/Escape continues through AppAction and its room/settings/mod side effects.
    // This isolated, disabled dispatcher prevents NavHost from popping its rendering stack itself.
    val backOwner = rememberNavigationEventDispatcherOwner(enabled = false, parent = null)
    DisposableEffect(owner) {
        onDispose {
            fallbackLifecycleOwner.close()
            owner.viewModelStore.clear()
        }
    }
    val current by rememberUpdatedState(presentation)
    val currentDispatch by rememberUpdatedState(dispatch)
    CompositionLocalProvider(
        LocalLifecycleOwner provides lifecycleOwner,
        LocalViewModelStoreOwner provides owner,
        LocalNavigationEventDispatcherOwner provides backOwner,
    ) {
        NavHost(
            navController = presentation.controller,
            startDestination = emptyRoute,
            modifier = Modifier.fillMaxSize().testTag("screen-transition")
                .screenPanelReveal(
                    progress = {
                        if (presentation.isVisible) presentation.visibilityProgress.value
                        else 1f - presentation.visibilityProgress.value
                    },
                    direction = if (presentation.isVisible) 1f else -1f,
                    entering = presentation.isVisible,
                )
                .blockInputWhile(presentation.isTransitioning),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) {
            composable(emptyRoute) {}
            AppScreen.entries.filter { it.isComposePage }.forEach { screen ->
                composable(
                    "${screen.name}/{$entryIdArgument}",
                    arguments = listOf(navArgument(entryIdArgument) { type = NavType.LongType })
                ) { entry ->
                    val id = entry.pageId()
                    // Keep the mask on NavHost's transition so it retains the outgoing entry.
                    val animationsEnabled = current.state.enableAnimations
                    val fraction = key(animationsEnabled) {
                        transition.animateFloat(
                            transitionSpec = {
                                when {
                                    !animationsEnabled -> snap()
                                    screen == AppScreen.Loading && id == initialEntryId &&
                                        initialState == EnterExitState.PreEnter -> snap()
                                    else -> tween(if (current.direction < 0f) 460 else 560, easing = LinearEasing)
                                }
                            },
                            label = "screen-panel-reveal",
                        ) { if (it == EnterExitState.Visible) 1f else 0f }
                    }
                    val entering = transition.targetState == EnterExitState.Visible
                    val live = current.state
                    val page = if (id == live.navigation.current.id) live else current.pages[id]
                    if (current.isPresent && page != null) {
                        // A room revision retires all remembered controls from the previous room.
                        key(id, page.battleRoom?.revision) {
                            val pageViewModel = viewModel<PageViewModel>(
                                viewModelStoreOwner = entry,
                                key = "page:$id:${page.battleRoom?.revision ?: 0L}",
                            ) { PageViewModel(createSavedStateHandle()) }
                            CompositionLocalProvider(LocalPageViewModel provides pageViewModel) {
                                current.stateHolder.SaveableStateProvider(page.saveableKey(requireNotNull(id))) {
                                    Box(Modifier.fillMaxSize().testTag("screen-${screen.name}:$id")
                                        .screenPanelReveal(
                                            progress = { if (entering) fraction.value else 1f - fraction.value },
                                            direction = current.direction,
                                            entering = entering,
                                        )) {
                                        AppScreenContent(page) { action ->
                                            if (id == live.navigation.current.id && !current.isTransitioning) currentDispatch(
                                                action
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
