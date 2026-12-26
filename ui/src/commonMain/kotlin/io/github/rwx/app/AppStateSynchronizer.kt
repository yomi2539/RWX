package io.github.rwx.app

import io.github.rwx.ui.*
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.visibleSettingsPages

internal class AppStateSynchronizer(
    private val models: AppModels,
    private val navigator: AppNavigator,
    private val game: AppGame,
    private val currentUiState: () -> AppUiState,
) {
    private val pageSnapshots = mutableMapOf<Long, AppUiState>()
    private val dialogOwnership = DialogUiOwnership()
    private var inGameOverlay: InGameOverlayState? = null

    fun canDispatchDialog(revision: Long): Boolean = dialogOwnership.canDispatch(revision, dialogOwner())

    fun clear() = pageSnapshots.clear()

    private fun dialogOwner(): DialogUiOwner {
        val screen = navigator.current
        val inRoom = screen == PageRoute.BattleRoom
        return DialogUiOwner.from(
            navigator.snapshot,
            if (inRoom) models.battleRoom.state.value.revision else null,
            if (inRoom) game.gameSession.currentBattleRoom(refreshNetworkStatus = false)?.isHost else null,
        )
    }

    fun synchronize(composeEnabled: Boolean, force: Boolean): AppUiState? {
        val dialogHost = models.dialog
        val loadingHost = models.loadingDialog
        dialogHost.refreshValidity()
        // Timer callbacks may have opened a modal or navigated; read live state afterwards.
        val screen = navigator.current
        // Notifications are non-modal and must not interrupt key capture or page editing.
        models.settings.setActive(screen == PageRoute.Settings && !dialogHost.isVisible && !loadingHost.isVisible)
        if (!composeEnabled && !force) return null
        var dialog = dialogHost.state.value
        val owner = dialogOwner()
        if (dialog != null && dialogOwnership.shouldDismiss(dialog.revision, owner)) {
            dialogHost.hide(dialog.revision)
            dialog = null
        }
        val loadingDialog = loadingHost.state.value
        val legacyOverlayVisible = dialogHost.isVisible && dialog == null
        models.gameOverlay.refresh(
            navigator.snapshot,
            composeEnabled && !legacyOverlayVisible && dialog == null && loadingDialog == null
        )
        val gameOverlay = models.gameOverlay.state.value
        val canResume = game.gameSession.canResume()
        models.mainMenu.refresh(screen, canResume, System.currentTimeMillis())
        val mainMenu = models.mainMenu.state.value
        val flow = navigator.snapshot
        val navigation = flow.navigation
        val previousPage = currentUiState()
        val entryIds = navigation.entries.mapTo(mutableSetOf()) { it.id }
        if (previousPage.screen != null && previousPage.navigation.current.id in entryIds) {
            pageSnapshots[previousPage.navigation.current.id] = previousPage.copy(pageSnapshots = emptyMap())
        }
        pageSnapshots.keys.retainAll(entryIds)
        val snapshot = AppUiState(
            flow = flow,
            pageSnapshots = pageSnapshots.filterKeys { it != navigation.current.id },
            composeEnabled = composeEnabled,
            mainMenuItems = mainMenu.items,
            mainMenuOverview = mainMenu.overview,
            uiCatalogRevision = UiRegistry.catalogRevision(),
            menuBackgroundVisible = game.surface.presentation.menuBackgroundVisible,
            legacyOverlayVisible = legacyOverlayVisible,
            dialog = dialog,
            loadingDialog = loadingDialog,
            settings = if (screen == PageRoute.Settings) models.settings.state.value else null,
            settingsPages = visibleSettingsPages(),
            levelSelect = if (screen == PageRoute.LevelSelect) models.levelSelect.state.value else null,
            multiplayer = if (screen == PageRoute.Multiplayer) models.multiplayer.state.value else null,
            battleRoom = if (screen == PageRoute.BattleRoom) models.battleRoom.state.value else null,
            mods = if (screen == PageRoute.Mods) models.mods.state.value else null,
            resourceBrowser = if (screen == PageRoute.ResourceBrowser) models.resourceBrowser.state.value else null,
            replaySelect = if (screen == PageRoute.ReplaySelect) models.replaySelect.state.value else null,
            loading = if (screen == PageRoute.Loading) models.loading.state.value else null,
            modWindow = gameOverlay.window,
            modHud = gameOverlay.hud,
        )
        // A modal callback may restore the game and immediately open another modal. Re-apply
        // on identity changes too, even if both overlays have the same visibility/pause flags.
        val previous = currentUiState()
        if (inGameOverlay != snapshot.inGameOverlay ||
            (flow is AppFlowState.Playing &&
                    (dialog?.revision != previous.dialog?.revision || loadingDialog?.revision != previous.loadingDialog?.revision))
        ) {
            inGameOverlay = snapshot.inGameOverlay
            game.surface.updateInGameOverlay(inGameOverlay, navigator.snapshot)
        }
        dialogOwnership.publish(dialog?.revision, owner, snapshot.showComposeOverlay && loadingDialog == null)
        dialogHost.setComposeOwned(snapshot.showComposeOverlay && snapshot.dialog != null)
        loadingHost.setComposeOwned(snapshot.showComposeOverlay && loadingDialog != null)
        // Keep the native canvases alive. Only suppress the legacy UI scenes actually replaced by Compose.
        return snapshot
    }
}
