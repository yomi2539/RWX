package io.github.rwx.app

import androidx.lifecycle.viewModelScope
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.InGameOverlayState
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.*
import io.github.rwx.ui.viewmodel.StateViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

/** The frontend owns all mutable game/UI state; other UI threads only receive snapshots. */
internal class AppViewModel(
    private val bootstrap: AppBootstrap,
    private val navigator: AppNavigator,
    private val canResumeMainMenu: () -> Boolean,
    private val menuBackgroundVisible: () -> Boolean,
    private val onBack: () -> Unit,
    private val closeModWindow: () -> Unit,
    /** Synchronizes the native owner for HUD, notifications, modals and legacy fallback. */
    private val refreshInGameOverlay: (InGameOverlayState?) -> Unit,
) : StateViewModel<AppUiState>(AppUiState()) {
    private fun currentScreen(): AppScreen = navigator.current
    private val pageSnapshots = mutableMapOf<Long, AppUiState>()
    private var composeEnabled = false
    private val dialogOwnership = DialogUiOwnership()
    private var inGameOverlay: InGameOverlayState? = null
    fun dispatch(appAction: AppAction) = when (appAction) {
        is AppAction.Menu -> submit {
            if (canDispatchPageAction(AppScreen.MainMenu) &&
                MainMenuItems.items(canResumeMainMenu()).any { it.action == appAction.action }
            ) {
                bootstrap.mainMenuViewModel.dispatch(appAction.action)
            }
        }

        is AppAction.MenuReplay -> viewModelScope.launch {
            if (canDispatchPageAction(AppScreen.MainMenu)) {
                val selected = bootstrap.mainMenuViewModel.resolveReplay(appAction.revision, appAction.replayName)
                if (selected != null) {
                    val replay = bootstrap.replaySelectViewModel.resolveReplay(selected.replayName)
                    if (replay != null && canDispatchPageAction(AppScreen.MainMenu) &&
                        bootstrap.mainMenuViewModel.resolveReplay(appAction.revision, replay.replayName) != null
                    ) {
                        bootstrap.actions.menuReplay(replay)
                    }
                }
            }
            refresh(force = true)
        }

        AppAction.DiscardGame -> submit {
            if (canDispatchPageAction(AppScreen.MainMenu) && canResumeMainMenu()) {
                bootstrap.actions.discardGame()
            }
        }

        is AppAction.LevelSelect -> submit {
            if (canDispatchPageAction(AppScreen.LevelSelect)) {
                bootstrap.levelSelectViewModel.dispatch(appAction.action, appAction.revision)
            }
        }

        is AppAction.Multiplayer -> submit {
            if (canDispatchPageAction(AppScreen.Multiplayer)) {
                bootstrap.multiplayerViewModel.dispatch(appAction.action, appAction.lobbyKind, appAction.revision)
            }
        }

        is AppAction.BattleRoom -> submit {
            if (canDispatchPageAction(AppScreen.BattleRoom)) {
                bootstrap.battleRoomViewModel.dispatch(appAction.action, appAction.revision)
            }
        }

        is AppAction.Mods -> submit {
            if (canDispatchPageAction(AppScreen.Mods)) {
                bootstrap.modsViewModel.dispatch(appAction.action, appAction.revision)
            }
        }

        is AppAction.ResourceBrowser -> submit {
            if (canDispatchPageAction(AppScreen.ResourceBrowser)) {
                bootstrap.resourceBrowserViewModel.dispatch(appAction.action, appAction.revision)
            }
        }

        is AppAction.ReplaySelect -> submit {
            if (canDispatchPageAction(AppScreen.ReplaySelect)) {
                bootstrap.replaySelectViewModel.dispatch(appAction.action, appAction.revision)
            }
        }

        AppAction.Back -> submit {
            if (currentScreen() != AppScreen.Loading && canDispatchPageAction(mutableState.value.screen)) {
                // Escape first ends a mod's world-position pick, exactly like the legacy key listener.
                if (!bootstrap.settingsViewModel.keyBindingEditor.cancelCapture() && !UiRegistry.cancelWorldPositionSelection()) onBack()
            }
        }

        is AppAction.ModWindow -> submit {
            if (canDispatchPageAction(AppScreen.ModWindow) && UiRegistry.windowSnapshot().revision == appAction.revision) {
                closeModWindow()
            }
        }

        is AppAction.GameInput -> viewModelScope.launch {
            val published = mutableState.value
            val forwarding = composeEnabled && published.forwardsInputToGame && currentScreen() == AppScreen.InGame &&
                    !bootstrap.dialogViewModel.isVisible && !bootstrap.loadingDialogViewModel.isVisible
            bootstrap.gameOverlayViewModel.dispatch(if (forwarding) appAction.event else GameInputEvent.ReleaseAll)
        }

        is AppAction.LoadingCancel -> submit {
            val published = mutableState.value
            if (composeEnabled && published.showComposeOverlay && published.loadingDialog?.revision == appAction.revision) {
                bootstrap.loadingDialogViewModel.cancel(appAction.revision)
            }
        }

        is AppAction.Settings -> dispatchSettingsAction(appAction.action)
        is AppAction.Dialog -> dispatchDialogAction(appAction.revision, appAction.action)
    }

    private fun dialogOwner(): DialogUiOwner {
        val screen = currentScreen()
        val inRoom = screen == AppScreen.BattleRoom
        return DialogUiOwner(
            screen,
            if (inRoom) bootstrap.battleRoomViewModel.state.value.revision else null,
            if (inRoom) bootstrap.gameSession.currentBattleRoom(refreshNetworkStatus = false)?.isHost else null,
        )
    }

    private fun canDispatchPageAction(screen: AppScreen): Boolean =
        composeEnabled && mutableState.value.canInteractWithScreen && currentScreen() == screen &&
                !bootstrap.dialogViewModel.isVisible && !bootstrap.loadingDialogViewModel.isVisible

    fun observeModels() {
        bootstrap.settingsViewModel.configure(bootstrap.settingsRepository, bootstrap.platformBridge) {
            canDispatchPageAction(AppScreen.Settings)
        }
        val models = listOf(
            bootstrap.mainMenuViewModel.state, bootstrap.levelSelectViewModel.state,
            bootstrap.replaySelectViewModel.state, bootstrap.settingsViewModel.state,
            bootstrap.multiplayerViewModel.state, bootstrap.modsViewModel.state,
            bootstrap.resourceBrowserViewModel.state, bootstrap.battleRoomViewModel.state,
            bootstrap.dialogViewModel.state, bootstrap.loadingDialogViewModel.state,
            bootstrap.loadingViewModel.state, bootstrap.gameOverlayViewModel.state, navigator.state,
            bootstrap.settingsModel.selectedColorSchemeId, bootstrap.settingsModel.selectedUiStyleId,
            bootstrap.settingsModel.enableAnimations, bootstrap.settingsModel.overlayOpacity,
        )
        viewModelScope.launch {
            merge(*models.map { flow -> flow.map { Unit } }.toTypedArray()).collect { refresh(force = true) }
        }
    }

    override fun dispose() {
        pageSnapshots.clear()
    }

    fun navigateBack() {
        if (!cleared) onBack()
    }

    fun setComposeEnabled(enabled: Boolean) = submit {
        if (composeEnabled != enabled) bootstrap.settingsViewModel.keyBindingEditor.cancelCapture()
        composeEnabled = enabled
    }


    fun dispatchSettingsAction(action: SettingsUiAction) = submit {
        if (action is SettingsUiAction.CancelKeyCapture || canDispatchPageAction(AppScreen.Settings)) {
            bootstrap.settingsViewModel.dispatchUi(action)
        }
    }

    fun dispatchDialogAction(revision: Long, action: DialogUiAction) = submit {
        val published = mutableState.value
        if (published.dialog?.revision != revision || !dialogOwnership.canDispatch(
                revision,
                dialogOwner()
            )
        ) return@submit
        // Let already queued edits finish during a renderer handoff; never submit behind a legacy modal.
        val isEdit = action is DialogUiAction.EditInput || action is DialogUiAction.EditField
        if (!isEdit && (!published.showComposeOverlay || !composeEnabled ||
                    bootstrap.loadingDialogViewModel.isVisible)
        ) return@submit
        bootstrap.dialogViewModel.dispatch(revision, action)
    }


    private fun submit(action: () -> Unit) {
        viewModelScope.launch {
            runCatching {
                action()
            }.also {
                refresh(force = true)
            }
        }
    }

    /** Called after the frame driver, including changes originating in legacy screens or the engine. */
    fun refresh(force: Boolean = false) {
        if (cleared) return
        val dialogHost = bootstrap.dialogViewModel
        val loadingHost = bootstrap.loadingDialogViewModel
        dialogHost.refreshValidity()
        // Timer callbacks may have opened a modal or navigated; read live state afterwards.
        val screen = currentScreen()
        // Notifications are non-modal and must not interrupt key capture or page editing.
        bootstrap.settingsViewModel.setActive(screen == AppScreen.Settings && !dialogHost.isVisible && !loadingHost.isVisible)
        if (!composeEnabled && !force) return
        var dialog = dialogHost.state.value
        val owner = dialogOwner()
        if (dialog != null && dialogOwnership.shouldDismiss(dialog.revision, owner)) {
            dialogHost.hide(dialog.revision)
            dialog = null
        }
        val loadingDialog = loadingHost.state.value
        val legacyOverlayVisible = dialogHost.isVisible && dialog == null
        bootstrap.gameOverlayViewModel.refresh(
            screen,
            composeEnabled && !legacyOverlayVisible && dialog == null && loadingDialog == null
        )
        val gameOverlay = bootstrap.gameOverlayViewModel.state.value
        val canResume = canResumeMainMenu()
        bootstrap.mainMenuViewModel.refresh(screen, canResume, System.currentTimeMillis())
        val mainMenu = bootstrap.mainMenuViewModel.state.value
        val navigation = navigator.snapshot
        val previousPage = mutableState.value
        if (previousPage.navigation.current.id in navigation.entries.map { it.id }) {
            pageSnapshots[previousPage.navigation.current.id] = previousPage.copy(pageSnapshots = emptyMap())
        }
        pageSnapshots.keys.retainAll(navigation.entries.map { it.id }.toSet())
        val snapshot = AppUiState(
            screen = screen,
            navigation = navigation,
            pageSnapshots = pageSnapshots.filterKeys { it != navigation.current.id },
            composeEnabled = composeEnabled,
            mainMenuItems = mainMenu.items,
            mainMenuOverview = mainMenu.overview,
            colorSchemeId = bootstrap.settingsModel.selectedColorSchemeId.value,
            uiStyle = UiRegistry.styleFor(bootstrap.settingsModel.selectedUiStyleId.value),
            uiCatalogRevision = UiRegistry.catalogRevision(),
            enableAnimations = bootstrap.settingsModel.enableAnimations.value,
            overlayOpacity = bootstrap.settingsModel.overlayOpacity.value,
            menuBackgroundVisible = menuBackgroundVisible(),
            legacyOverlayVisible = legacyOverlayVisible,
            dialog = dialog,
            loadingDialog = loadingDialog,
            settings = if (screen == AppScreen.Settings) bootstrap.settingsViewModel.state.value else null,
            settingsPages = visibleSettingsPages(),
            levelSelect = if (screen == AppScreen.LevelSelect) bootstrap.levelSelectViewModel.state.value else null,
            multiplayer = if (screen == AppScreen.Multiplayer) bootstrap.multiplayerViewModel.state.value else null,
            battleRoom = if (screen == AppScreen.BattleRoom) bootstrap.battleRoomViewModel.state.value else null,
            mods = if (screen == AppScreen.Mods) bootstrap.modsViewModel.state.value else null,
            resourceBrowser = if (screen == AppScreen.ResourceBrowser) bootstrap.resourceBrowserViewModel.state.value else null,
            replaySelect = if (screen == AppScreen.ReplaySelect) bootstrap.replaySelectViewModel.state.value else null,
            loading = if (screen == AppScreen.Loading) bootstrap.loadingViewModel.state.value else null,
            modWindow = gameOverlay.window,
            modHud = gameOverlay.hud,
        )
        // A modal callback may restore the game and immediately open another modal. Re-apply
        // on identity changes too, even if both overlays have the same visibility/pause flags.
        val previous = mutableState.value
        if (inGameOverlay != snapshot.inGameOverlay ||
            (screen == AppScreen.InGame &&
                    (dialog?.revision != previous.dialog?.revision || loadingDialog?.revision != previous.loadingDialog?.revision))
        ) {
            inGameOverlay = snapshot.inGameOverlay
            refreshInGameOverlay(inGameOverlay)
        }
        dialogOwnership.publish(dialog?.revision, owner, snapshot.showComposeOverlay && loadingDialog == null)
        dialogHost.setComposeOwned(snapshot.showComposeOverlay && snapshot.dialog != null)
        loadingHost.setComposeOwned(snapshot.showComposeOverlay && loadingDialog != null)
        // Keep the native canvases alive. Only suppress the legacy UI scenes actually replaced by Compose.
        publish(snapshot)
    }
}
