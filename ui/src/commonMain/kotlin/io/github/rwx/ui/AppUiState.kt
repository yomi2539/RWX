package io.github.rwx.ui

import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.*
import io.github.rwx.ui.style.ComposeUiStyle

data class AppUiState(
    val flow: AppFlowState = AppFlowState.Loading(
        NavigationSnapshot(listOf(NavigationEntry(0L, PageRoute.Loading))),
        LaunchTarget.Page(PageRoute.MainMenu), StartupPhase.EngineDeferred,
    ),
    /** Retained models for destinations below the top; snapshots never contain other snapshots. */
    val pageSnapshots: Map<Long, AppUiState> = emptyMap(),
    val composeEnabled: Boolean = false,
    val mainMenuItems: List<MainMenuItem> = emptyList(),
    val mainMenuOverview: MainMenuOverview? = null,
    /** Recompose even when only a selected mod palette is registered or removed. */
    val uiCatalogRevision: Long = 0L,
    val menuBackgroundVisible: Boolean = false,
    val legacyOverlayVisible: Boolean = false,
    val settings: SettingsPageState? = null,
    val settingsPages: List<SettingsPage> = emptyList(),
    val levelSelect: LevelSelectUiState? = null,
    val multiplayer: MultiplayerRoomListModel? = null,
    val battleRoom: BattleRoomModel? = null,
    val dialog: DialogUiState? = null,
    val loadingDialog: LoadingDialogUiState? = null,
    val mods: ModsUiState? = null,
    val resourceBrowser: ResourceBrowserModel? = null,
    val replaySelect: ReplaySelectUiState? = null,
    val loading: LoadingUiState? = null,
    val modWindow: ModWindowUiState? = null,
    /** Present only while at least one mod HUD layer is registered and the screen draws the HUD. */
    val modHud: ModHudUiState? = null,
) {
    val navigation: NavigationSnapshot get() = flow.navigation
    val screen: PageRoute? get() = flow.page
    val uiStyle: ComposeUiStyle get() = UiRegistry.styleFor(SettingsModel.selectedUiStyleId.value)
    val colorSchemeId: ColorSchemeId get() = SettingsModel.selectedColorSchemeId.value
    val enableAnimations: Boolean get() = SettingsModel.enableAnimations.value
    val overlayOpacity: Float get() = SettingsModel.overlayOpacity.value
    /** Modal input never reaches the page, even before an async action has been acknowledged. */
    val canInteractWithScreen: Boolean get() = showComposeOverlay && dialog == null && loadingDialog == null

    /** Non-modal in-game overlays leave unconsumed input to the live game. */
    val forwardsInputToGame: Boolean get() = flow is AppFlowState.Playing && canInteractWithScreen

    /** The native owner must also stay visible for legacy modals during a renderer handoff. */
    val inGameOverlay: InGameOverlayState?
        get() = if (flow !is AppFlowState.Playing) null else {
            val modal = legacyOverlayVisible || dialog != null || loadingDialog != null
            InGameOverlayState(visible = showComposeOverlay || modal, pausesGame = modal)
        }

    val showComposeOverlay: Boolean
        get() = composeEnabled && !legacyOverlayVisible && when (flow) {
            is AppFlowState.Playing -> modHud?.layers?.isNotEmpty() == true || dialog != null || loadingDialog != null
            is AppFlowState.ModWindow -> modWindow != null
            is AppFlowState.Loading -> loading != null
            is AppFlowState.Pages -> when (screen) {
                PageRoute.MainMenu -> true
                PageRoute.LevelSelect -> levelSelect != null
                PageRoute.Multiplayer -> multiplayer != null
                PageRoute.BattleRoom -> battleRoom != null
                PageRoute.Mods -> mods != null
                PageRoute.ResourceBrowser -> resourceBrowser != null
                PageRoute.ReplaySelect -> replaySelect != null
                PageRoute.Settings -> settings != null &&
                    (settings.page != SettingsPage.KeyBindings || settings.keyBindings != null)
                PageRoute.Loading, null -> false
            }
        }
}

data class InGameOverlayState(val visible: Boolean, val pausesGame: Boolean)
