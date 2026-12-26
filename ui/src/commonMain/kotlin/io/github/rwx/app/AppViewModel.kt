package io.github.rwx.app

import androidx.lifecycle.viewModelScope
import io.github.rwx.logger
import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.*
import io.github.rwx.ui.viewmodel.StateViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

/** The frontend owns all mutable game/UI state; other UI threads only receive snapshots. */
internal class AppViewModel(
    private val models: AppModels,
    private val navigator: AppNavigator,
    private val game: AppGame,
    private val settings: AppSettings,
) : StateViewModel<AppUiState>(AppUiState()) {
    private fun currentScreen(): PageRoute? = navigator.current
    private val synchronizer = AppStateSynchronizer(models, navigator, game) { mutableState.value }
    private var composeEnabled = false
    private var observingModels = false
    fun dispatch(appAction: AppAction) {
        when (appAction) {
            is AppAction.Menu -> submit {
                if (canDispatchPageAction(PageRoute.MainMenu) &&
                    MainMenuItems.items(game.gameSession.canResume()).any { it.action == appAction.action }
                ) {
                    models.mainMenu.dispatch(appAction.action)
                }
            }

            is AppAction.MenuReplay -> submit {
                if (canDispatchPageAction(PageRoute.MainMenu)) {
                    val selected = models.mainMenu.resolveReplay(appAction.revision, appAction.replayName)
                    if (selected != null) {
                        val replay = models.replaySelect.resolveReplay(selected.replayName)
                        if (replay != null && canDispatchPageAction(PageRoute.MainMenu) &&
                            models.mainMenu.resolveReplay(appAction.revision, replay.replayName) != null
                        ) {
                            models.dispatch(AppCommand.MenuReplay(replay))
                        }
                    }
                }
            }

            AppAction.DiscardGame -> submit {
                if (canDispatchPageAction(PageRoute.MainMenu) && game.gameSession.canResume()) {
                    models.dispatch(AppCommand.DiscardGame)
                }
            }

            is AppAction.LevelSelect -> submitPageAction(PageRoute.LevelSelect) {
                models.levelSelect.dispatch(appAction.action, appAction.revision)
            }

            is AppAction.Multiplayer -> submitPageAction(PageRoute.Multiplayer) {
                models.multiplayer.dispatch(appAction.action, appAction.lobbyKind, appAction.revision)
            }

            is AppAction.BattleRoom -> submitPageAction(PageRoute.BattleRoom) {
                models.battleRoom.dispatch(appAction.action, appAction.revision)
            }

            is AppAction.Mods -> submitPageAction(PageRoute.Mods) {
                models.mods.dispatch(appAction.action, appAction.revision)
            }

            is AppAction.ResourceBrowser -> submitPageAction(PageRoute.ResourceBrowser) {
                models.resourceBrowser.dispatch(appAction.action, appAction.revision)
            }

            is AppAction.ReplaySelect -> submitPageAction(PageRoute.ReplaySelect) {
                models.replaySelect.dispatch(appAction.action, appAction.revision)
            }

            AppAction.Back -> submit {
                if (currentScreen() != PageRoute.Loading && canDispatchPageAction(mutableState.value.screen)) {
                    // Escape first ends a mod's world-position pick, exactly like the legacy key listener.
                    if (!models.settings.keyBindingEditor.cancelCapture() && !UiRegistry.cancelWorldPositionSelection()) game.navigateBack()
                }
            }

            is AppAction.ModWindow -> submit {
                if (canDispatchFlowAction() && navigator.snapshot is AppFlowState.ModWindow && UiRegistry.windowSnapshot().revision == appAction.revision) {
                    game.session.closeInGameModWindow()
                }
            }

            is AppAction.GameInput -> viewModelScope.launch {
                val published = mutableState.value
                val forwarding =
                    composeEnabled && published.forwardsInputToGame && navigator.snapshot is AppFlowState.Playing &&
                            !models.dialog.isVisible && !models.loadingDialog.isVisible
                models.gameOverlay.dispatch(if (forwarding) appAction.event else GameInputEvent.ReleaseAll)
            }

            is AppAction.LoadingCancel -> submit {
                val published = mutableState.value
                if (composeEnabled && published.showComposeOverlay && published.loadingDialog?.revision == appAction.revision) {
                    models.loadingDialog.cancel(appAction.revision)
                }
            }

            is AppAction.Settings -> dispatchSettingsAction(appAction.action)
            is AppAction.Dialog -> dispatchDialogAction(appAction.revision, appAction.action)
        }
    }

    private fun canDispatchPageAction(screen: PageRoute?): Boolean =
        composeEnabled && mutableState.value.canInteractWithScreen && currentScreen() == screen &&
                !models.dialog.isVisible && !models.loadingDialog.isVisible

    private fun canDispatchFlowAction(): Boolean = canDispatchPageAction(currentScreen())

    fun observeModels() {
        if (cleared || observingModels) return
        observingModels = true
        settings.configure(models.settings) {
            canDispatchPageAction(PageRoute.Settings)
        }
        val observedStates = listOf(
            models.mainMenu.state, models.levelSelect.state,
            models.replaySelect.state, models.settings.state,
            models.multiplayer.state, models.mods.state,
            models.resourceBrowser.state, models.battleRoom.state,
            models.dialog.state, models.loadingDialog.state,
            models.loading.state, models.gameOverlay.state, navigator.state,
            SettingsModel.selectedColorSchemeId, SettingsModel.selectedUiStyleId,
            SettingsModel.enableAnimations, SettingsModel.overlayOpacity,
        )
        viewModelScope.launch {
            merge(*observedStates.map { flow -> flow.map { } }.toTypedArray()).collect { refresh(force = true) }
        }
    }

    override fun dispose() {
        synchronizer.clear()
    }

    fun navigateBack() {
        if (!cleared) game.navigateBack()
    }

    fun setComposeEnabled(enabled: Boolean) = submit {
        if (composeEnabled != enabled) models.settings.keyBindingEditor.cancelCapture()
        composeEnabled = enabled
    }


    fun dispatchSettingsAction(action: SettingsUiAction) = submit {
        if (action is SettingsUiAction.CancelKeyCapture || canDispatchPageAction(PageRoute.Settings)) {
            models.settings.dispatchUi(action)
        }
    }

    fun dispatchDialogAction(revision: Long, action: DialogUiAction) = submit {
        val published = mutableState.value
        if (published.dialog?.revision != revision || !synchronizer.canDispatchDialog(revision)
        ) return@submit
        // Let already queued edits finish during a renderer handoff; never submit behind a legacy modal.
        val isEdit = action is DialogUiAction.EditInput || action is DialogUiAction.EditField
        if (!isEdit && (!published.showComposeOverlay || !composeEnabled ||
                    models.loadingDialog.isVisible)
        ) return@submit
        models.dialog.dispatch(revision, action)
    }


    private fun submit(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                logger.warn(error) { "Unable to process application action" }
            }
            refresh(force = true)
        }
    }

    private fun submitPageAction(page: PageRoute, action: suspend () -> Unit) = submit {
        if (canDispatchPageAction(page)) action()
    }

    /** Called after the frame driver, including changes originating in legacy screens or the engine. */
    fun refresh(force: Boolean = false) {
        if (cleared) return
        synchronizer.synchronize(composeEnabled, force)?.let(::publish)
    }
}
