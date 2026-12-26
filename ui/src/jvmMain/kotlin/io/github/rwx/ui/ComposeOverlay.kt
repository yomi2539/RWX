package io.github.rwx.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalWindowInfo
import io.github.rwx.app.AppAction
import io.github.rwx.ui.input.DesktopKeyBindingCapture
import io.github.rwx.ui.input.forwardUnconsumedInputToGame
import io.github.rwx.ui.model.*


@Composable
fun ComposeOverlayContent(
    state: AppUiState,
    dispatch: (AppAction) -> Unit,
    onModalVisibilityChanged: (Boolean) -> Unit = {},
    onScreenVisibilityChanged: (Boolean) -> Unit = {},
) {
    val presentation = rememberAppOverlayPresentation(state)
    val modal = presentation.modal
    val pages = presentation.pages
    val onSettingsAction: (SettingsUiAction) -> Unit = { dispatch(AppAction.Settings(it)) }
    val onGameInput: (GameInputEvent) -> Unit = { dispatch(AppAction.GameInput(it)) }
    val focusRequester = remember { FocusRequester() }
    val dialogKey = state.dialog?.revision
    val roomStateKey = state.battleRoom?.takeIf { state.screen == PageRoute.BattleRoom }?.let { "BattleRoom:${it.revision}" }
    var escapePressedHere by remember { mutableStateOf(false) }
    val keyCaptureHandler = remember { DesktopKeyBindingCapture() }
    var pendingCapture by remember { mutableStateOf<KeyBindingCapture?>(null) }
    val keyPageVisible = state.canInteractWithScreen && state.screen == PageRoute.Settings && state.settings?.page == SettingsPage.KeyBindings
    val keyBindings = state.settings?.keyBindings
    fun currentCapture(): KeyBindingCapture? = if (!keyPageVisible) null else {
        pendingCapture?.takeIf { it.requestId > (keyBindings?.lastCaptureRequestId ?: 0L) } ?: keyBindings?.activeCapture
    }
    val activeCapture = currentCapture()
    val styleState = if (keyPageVisible && keyBindings != null) {
        state.copy(settings = state.settings.copy(keyBindings = keyBindings.copy(activeCapture = activeCapture)))
    } else state
    val dispatchSettings: (SettingsUiAction) -> Unit = dispatch@{ action ->
        if (!state.canInteractWithScreen && action !is SettingsUiAction.CancelKeyCapture) return@dispatch
        when (action) {
            is SettingsUiAction.BeginKeyCapture -> {
                pendingCapture = action.capture
                focusRequester.requestFocus()
            }
            is SettingsUiAction.CaptureKey -> keyCaptureHandler.finish(action.requestId)
            is SettingsUiAction.CancelKeyCapture -> keyCaptureHandler.finish(action.requestId)
            is SettingsUiAction.ClearKeyBinding, is SettingsUiAction.SelectPage, SettingsUiAction.Back -> {
                keyCaptureHandler.finish(currentCapture()?.requestId)
                pendingCapture = null
            }
            else -> Unit
        }
        onSettingsAction(action)
    }
    val windowInfo = LocalWindowInfo.current
    val windowFocused = windowInfo.isWindowFocused
    val currentGameInput by rememberUpdatedState(onGameInput)
    val forwardGameInput = remember {
        { event: GameInputEvent ->
            // Clicking back on the game returns keyboard focus from a HUD/notification control.
            if (event is GameInputEvent.PointerButton && event.isDown) focusRequester.requestFocus()
            currentGameInput(event)
        }
    }
    val forwardsGameInput = state.forwardsInputToGame && !modal.isPresent && !pages.isPresent && windowFocused
    DisposableEffect(forwardsGameInput) {
        onDispose { if (forwardsGameInput) currentGameInput(GameInputEvent.ReleaseAll) }
    }
    LaunchedEffect(windowFocused, keyPageVisible) {
        if (!windowFocused) escapePressedHere = false
        if (!windowFocused || !keyPageVisible) {
            (pendingCapture ?: keyBindings?.activeCapture)?.let { onSettingsAction(SettingsUiAction.CancelKeyCapture(it.requestId)) }
            pendingCapture = null
            keyCaptureHandler.reset()
        }
    }
    LaunchedEffect(state.flow::class, state.screen, state.showComposeOverlay, roomStateKey, dialogKey, state.loadingDialog?.revision, modal.isPresent, pages.isTransitioning) {
        escapePressedHere = false
        if (state.canInteractWithScreen && !modal.isPresent && !pages.isTransitioning) focusRequester.requestFocus()
    }
    val dispatchStyle: (AppAction) -> Unit = { action ->
        if (action is AppAction.Settings) dispatchSettings(action.action) else dispatch(action)
    }
    AppOverlayContent(
        state = styleState,
        dispatch = dispatchStyle,
        presentation = AppOverlayPresentation(modal, pages.withState(styleState)),
        onModalVisibilityChanged = onModalVisibilityChanged,
        onScreenVisibilityChanged = onScreenVisibilityChanged,
        modifier = Modifier.fillMaxSize().focusRequester(focusRequester).onPreviewKeyEvent { event ->
            if (!state.showComposeOverlay || !windowInfo.isWindowFocused) {
                false
            } else if (modal.isPresent) {
                // Modal keys belong to AppDialog's focus boundary, never to the page/capture.
                false
            } else if (pages.isTransitioning) {
                escapePressedHere = false
                true
            } else if (state.screen == PageRoute.Loading && event.key == Key.Escape) {
                // Full-screen startup is not a cancellable loading dialog.
                escapePressedHere = false
                true
            } else if (keyCaptureHandler.handle(event, currentCapture().takeIf { windowInfo.isWindowFocused }, dispatchSettings)) {
                escapePressedHere = false
                true
            } else if (state.flow is AppFlowState.Playing) {
                escapePressedHere = false
                false
            } else if (event.key != Key.Escape) {
                false
            } else when (event.type) {
                KeyEventType.KeyDown -> {
                    escapePressedHere = true
                    true
                }
                KeyEventType.KeyUp -> {
                    // A popup may consume Escape-down and close before Escape-up arrives here.
                    // That release must not also navigate out of the underlying screen.
                    val handled = escapePressedHere
                    escapePressedHere = false
                    if (handled) {
                        val room = state.battleRoom
                        val modWindow = state.modWindow
                        when {
                            state.screen == PageRoute.BattleRoom && room != null -> {
                                dispatch(AppAction.BattleRoom(room.revision, BattleRoomAction.Back))
                            }
                            state.flow is AppFlowState.ModWindow && modWindow != null -> {
                                dispatch(AppAction.ModWindow(modWindow.revision))
                            }
                            else -> dispatch(AppAction.Back)
                        }
                    }
                    handled
                }
                else -> false
            }
        }.let { if (forwardsGameInput) it.forwardUnconsumedInputToGame(forwardGameInput) else it }.focusable(),
    )
}
