package io.github.rwx.ui.model

import com.corrodinggames.rts.gameFramework.GameEngine
import io.github.rwx.RENDER_MAP_ATMOSPHERE
import io.github.rwx.VarBackedStateFlow
import io.github.rwx.i18n.I18n
import io.github.rwx.i18n.I18nText
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.ColorSchemeId
import io.github.rwx.ui.ColorSchemeRegistry
import io.github.rwx.ui.DEFAULT_OVERLAY_OPACITY
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.roundToInt


enum class SettingsPage(private val titleText: I18nText, private val tabText: I18nText) {
    Display(I18n.settings.pages.display, I18n.settings.pages.display),
    Audio(I18n.settings.pages.audio, I18n.settings.pages.audio),
    Gameplay(I18n.settings.pages.gameplay, I18n.settings.pages.gameplay),
    KeyBindings(I18n.settings.pages.keybindings, I18n.settings.pages.keybindings),
    Theme(I18n.settings.pages.theme, I18n.settings.pages.theme),
    ;

    /** Resolved at render time so locale switches apply without rebuilding the enum. */
    val title: String get() = titleText()

    /** Resolved at render time so locale switches apply without rebuilding the enum. */
    val tabTitle: String get() = tabText()
}

sealed interface SettingsPageItem {
    data class Toggle(val text: I18nText, val state: MutableStateFlow<Boolean>) : SettingsPageItem
    data class Slider(
        val text: I18nText,
        val state: MutableStateFlow<Float>,
        val min: Float,
        val max: Float,
        val step: Float = 0.05f,
        val formatValue: (Float) -> String = { value -> "${(value * 100f).roundToInt()}%" },
    ) : SettingsPageItem {
        fun normalize(value: Float): Float {
            val clamped = value.coerceIn(min, max)
            if (step <= 0f) return clamped
            return (min + (((clamped - min) / step).roundToInt() * step)).coerceIn(min, max)
        }

        fun formatted(value: Float): String = formatValue(normalize(value))
    }

    data class ColorSchemeSelector(val id: ColorSchemeId, val label: String, val selected: Boolean) : SettingsPageItem
    data class UiStyleSelector(val id: String, val label: String, val description: String, val selected: Boolean) : SettingsPageItem
    data class StorageLocation(val selectedType: Int) : SettingsPageItem
    data class RenderBackend(val selectedId: String) : SettingsPageItem
}

data class SettingsPageContent(
    val page: SettingsPage,
    val items: List<SettingsPageItem>,
)

enum class AndroidStoragePreference(val storageType: Int, private val text: I18nText) {
    Internal(0, I18n.settings.storage.internal),
    External(2, I18n.settings.storage.external),
    ;

    override fun toString(): String = text()

    companion object {
        fun fromStorageType(storageType: Int): AndroidStoragePreference =
            if (storageType >= External.storageType) External else Internal
    }
}

object SettingsModel {
    // Display & Input
    val batterySaving: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val highRefreshRate: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val slick2dFullScreen: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val vsync: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val showUnitHp: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val showWaypoints: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val showZoomButton: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val showFps: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val renderClouds: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val renderMapAtmosphere: MutableStateFlow<Boolean> = VarBackedStateFlow(::RENDER_MAP_ATMOSPHERE)
    val renderDoubleScale: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val uiRenderScale: MutableStateFlow<Float> = MutableStateFlow(1f)
    val softFogFading: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val shaderEffects: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val teamShaders: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val useAndroidOpenGlRenderer: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val showBackgroundBattleDemo: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val mouseCaptureEnabled: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val mouseSupport: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val keyboardSupport: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val gestureZoom: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val useCircleSelect: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val showUnitGroups: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val immersiveFullScreen: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val unlockedScreenRotation: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val classicInterface: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val forceEnglish: MutableStateFlow<Boolean> = MutableStateFlow(false)

    // Render layers (engine-only, no UI toggle)
    val renderBackground: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val renderExtraLayers: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val showHpChanges: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val showUnitIcons: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val useMinimapAllyColors: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val showWarLogOnScreen: MutableStateFlow<Boolean> = MutableStateFlow(true)

    // Gameplay
    val quickRally: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val doubleClickToAttackMove: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val showMapPingsOnBattlefield: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val showMapPingsOnMinimap: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val showPlayerChatInGame: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val showChatAndPingShortcuts: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val smartSelection: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val autosaving: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val udpInMultiplayer: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val saveMultiplayerReplays: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val replaysShowRecordedChat: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val sendReports: MutableStateFlow<Boolean> = MutableStateFlow(true)

    // Audio (engine-only, no UI toggle)
    val enableSounds: MutableStateFlow<Boolean> = MutableStateFlow(true)

    // Volume
    val masterVolume: MutableStateFlow<Float> = MutableStateFlow(0.5f)
    val gameVolume: MutableStateFlow<Float> = MutableStateFlow(1.0f)
    val interfaceVolume: MutableStateFlow<Float> = MutableStateFlow(0.8f)
    val musicVolume: MutableStateFlow<Float> = MutableStateFlow(0.25f)

    // Scroll
    val scrollSpeed: MutableStateFlow<Float> = MutableStateFlow(1.0f)
    val edgeScrollSpeed: MutableStateFlow<Float> = MutableStateFlow(1.0f)

    // Color scheme
    val selectedColorSchemeId: MutableStateFlow<ColorSchemeId> = MutableStateFlow(ColorSchemeRegistry.defaultSchemeId)

    // Theme
    val selectedUiStyleId: MutableStateFlow<String> = MutableStateFlow("tactical")
    val enableAnimations: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val overlayOpacity: MutableStateFlow<Float> = MutableStateFlow(DEFAULT_OVERLAY_OPACITY)

    // Android original-engine file backend.
    val storageType: MutableStateFlow<Int> = MutableStateFlow(2)

    // Desktop render backend id ("slick" | "skia"), restart required.
    val desktopRenderBackend: MutableStateFlow<String> = MutableStateFlow("slick")

}



internal fun visibleSettingsPages(): List<SettingsPage> =
    if (isAndroidPlatform()) {
        SettingsPage.entries.filterNot { it == SettingsPage.KeyBindings }
    } else {
        SettingsPage.entries.toList()
    }

internal fun isAndroidPlatform(): Boolean = GameEngine.isAndroidPlatform()

internal fun isPcPlatform(): Boolean = GameEngine.isPC()

internal fun normalizeDesktopRenderBackend(id: String?): String =
    if (id?.lowercase() == "skia") "skia" else "slick"

sealed interface SettingsAction {
    data object PreviewChanges : SettingsAction
    data object ApplyChanges : SettingsAction
    data object Back : SettingsAction
}

sealed interface SettingsOutcome {
    data object PreviewChanges : SettingsOutcome
    data object ApplyChanges : SettingsOutcome
    data class Navigate(val screen: PageRoute) : SettingsOutcome
}

object SettingsNavigation {
    fun outcomeFor(action: SettingsAction): SettingsOutcome = when (action) {
        SettingsAction.PreviewChanges -> SettingsOutcome.PreviewChanges
        SettingsAction.ApplyChanges -> SettingsOutcome.ApplyChanges
        SettingsAction.Back ->
            SettingsOutcome.Navigate(
PageRoute.MainMenu
            )
    }
}
