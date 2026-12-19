package io.github.rwx.ui.model

import com.corrodinggames.rts.gameFramework.GameEngine
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import io.github.rwx.i18n.I18n
import io.github.rwx.i18n.I18nText
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.ColorSchemeId
import io.github.rwx.ui.ColorSchemeRegistry
import io.github.rwx.ui.DEFAULT_OVERLAY_OPACITY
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
    data class Toggle(val text: I18nText, val state: MutableState<Boolean>) : SettingsPageItem
    data class Slider(
        val text: I18nText,
        val state: MutableState<Float>,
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

class SettingsModel {
    // Display & Input
    val batterySaving: MutableState<Boolean> = mutableStateOf(false)
    val highRefreshRate: MutableState<Boolean> = mutableStateOf(true)
    val slick2dFullScreen: MutableState<Boolean> = mutableStateOf(true)
    val vsync: MutableState<Boolean> = mutableStateOf(false)
    val showUnitHp: MutableState<Boolean> = mutableStateOf(true)
    val showWaypoints: MutableState<Boolean> = mutableStateOf(true)
    val showZoomButton: MutableState<Boolean> = mutableStateOf(true)
    val showFps: MutableState<Boolean> = mutableStateOf(false)
    val renderClouds: MutableState<Boolean> = mutableStateOf(false)
    val renderDoubleScale: MutableState<Boolean> = mutableStateOf(false)
    val uiRenderScale: MutableState<Float> = mutableFloatStateOf(1f)
    val softFogFading: MutableState<Boolean> = mutableStateOf(false)
    val shaderEffects: MutableState<Boolean> = mutableStateOf(false)
    val teamShaders: MutableState<Boolean> = mutableStateOf(false)
    val useAndroidOpenGlRenderer: MutableState<Boolean> = mutableStateOf(false)
    val showBackgroundBattleDemo: MutableState<Boolean> = mutableStateOf(true)
    val mouseCaptureEnabled: MutableState<Boolean> = mutableStateOf(false)
    val mouseSupport: MutableState<Boolean> = mutableStateOf(true)
    val keyboardSupport: MutableState<Boolean> = mutableStateOf(true)
    val gestureZoom: MutableState<Boolean> = mutableStateOf(true)
    val useCircleSelect: MutableState<Boolean> = mutableStateOf(false)
    val showUnitGroups: MutableState<Boolean> = mutableStateOf(true)
    val immersiveFullScreen: MutableState<Boolean> = mutableStateOf(true)
    val unlockedScreenRotation: MutableState<Boolean> = mutableStateOf(false)
    val classicInterface: MutableState<Boolean> = mutableStateOf(false)
    val forceEnglish: MutableState<Boolean> = mutableStateOf(false)

    // Render layers (engine-only, no UI toggle)
    val renderBackground: MutableState<Boolean> = mutableStateOf(true)
    val renderExtraLayers: MutableState<Boolean> = mutableStateOf(true)
    val showHpChanges: MutableState<Boolean> = mutableStateOf(true)
    val showUnitIcons: MutableState<Boolean> = mutableStateOf(true)
    val useMinimapAllyColors: MutableState<Boolean> = mutableStateOf(true)
    val showWarLogOnScreen: MutableState<Boolean> = mutableStateOf(true)

    // Gameplay
    val quickRally: MutableState<Boolean> = mutableStateOf(true)
    val doubleClickToAttackMove: MutableState<Boolean> = mutableStateOf(true)
    val showMapPingsOnBattlefield: MutableState<Boolean> = mutableStateOf(true)
    val showMapPingsOnMinimap: MutableState<Boolean> = mutableStateOf(true)
    val showPlayerChatInGame: MutableState<Boolean> = mutableStateOf(true)
    val showChatAndPingShortcuts: MutableState<Boolean> = mutableStateOf(true)
    val smartSelection: MutableState<Boolean> = mutableStateOf(true)
    val autosaving: MutableState<Boolean> = mutableStateOf(true)
    val udpInMultiplayer: MutableState<Boolean> = mutableStateOf(false)
    val saveMultiplayerReplays: MutableState<Boolean> = mutableStateOf(true)
    val replaysShowRecordedChat: MutableState<Boolean> = mutableStateOf(true)
    val sendReports: MutableState<Boolean> = mutableStateOf(true)

    // Audio (engine-only, no UI toggle)
    val enableSounds: MutableState<Boolean> = mutableStateOf(true)

    // Volume
    val masterVolume: MutableState<Float> = mutableFloatStateOf(0.5f)
    val gameVolume: MutableState<Float> = mutableFloatStateOf(1.0f)
    val interfaceVolume: MutableState<Float> = mutableFloatStateOf(0.8f)
    val musicVolume: MutableState<Float> = mutableFloatStateOf(0.25f)

    // Scroll
    val scrollSpeed: MutableState<Float> = mutableFloatStateOf(1.0f)
    val edgeScrollSpeed: MutableState<Float> = mutableFloatStateOf(1.0f)

    // Color scheme
    val selectedColorSchemeId: MutableState<ColorSchemeId> = mutableStateOf(ColorSchemeRegistry.defaultSchemeId)

    // Theme
    val enableAnimations: MutableState<Boolean> = mutableStateOf(true)
    val overlayOpacity: MutableState<Float> = mutableFloatStateOf(DEFAULT_OVERLAY_OPACITY)

    // Android original-engine file backend.
    val storageType: MutableState<Int> = mutableIntStateOf(2)

    // Desktop render backend id ("slick" | "skia"), restart required.
    val desktopRenderBackend: MutableState<String> = mutableStateOf("slick")

}

class SettingsViewModel(val model: SettingsModel) {

    private fun displayToggles(): List<SettingsPageItem.Toggle> = buildList {
        if (isAndroidPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.display.batterySaving, model.batterySaving))
            add(SettingsPageItem.Toggle(I18n.settings.display.highRefreshRate, model.highRefreshRate))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.unlockedScreenRotation, model.unlockedScreenRotation))
        }
        if (isPcPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.display.fullscreen, model.slick2dFullScreen))
            add(SettingsPageItem.Toggle(I18n.settings.display.vsync, model.vsync))
        }
        add(SettingsPageItem.Toggle(I18n.settings.display.showUnitHp, model.showUnitHp))
        add(SettingsPageItem.Toggle(I18n.settings.display.showWaypoints, model.showWaypoints))
        add(SettingsPageItem.Toggle(I18n.settings.display.showUnitIcons, model.showUnitIcons))
        add(SettingsPageItem.Toggle(I18n.settings.display.useMinimapAllyColors, model.useMinimapAllyColors))
        if (isAndroidPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.display.showZoomButton, model.showZoomButton))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.immersiveFullScreen, model.immersiveFullScreen))
            add(SettingsPageItem.Toggle(I18n.settings.display.renderDoubleScale, model.renderDoubleScale))
        }
        add(SettingsPageItem.Toggle(I18n.settings.display.renderClouds, model.renderClouds))
        add(SettingsPageItem.Toggle(I18n.settings.display.showWarLogOnScreen, model.showWarLogOnScreen))
        add(SettingsPageItem.Toggle(I18n.settings.display.showFps, model.showFps))
        if (isAndroidPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.classicInterface, model.classicInterface))
        }
        if (isAndroidPlatform()) {
            add(
                SettingsPageItem.Toggle(
                    I18n.settings.display.experimentalAndroidOpenGlRenderer,
                    model.useAndroidOpenGlRenderer,
                )
            )
        }
        if (!isAndroidPlatform() || model.useAndroidOpenGlRenderer.value) {
            add(SettingsPageItem.Toggle(I18n.settings.display.shaderEffects, model.shaderEffects))
            add(SettingsPageItem.Toggle(I18n.settings.display.teamShaders, model.teamShaders))
        }
        add(SettingsPageItem.Toggle(I18n.settings.display.softFogFading, model.softFogFading))
        add(SettingsPageItem.Toggle(I18n.settings.display.showHpChanges, model.showHpChanges))
        if (isPcPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.mouseCapture, model.mouseCaptureEnabled))
        }
        if (isAndroidPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.showUnitGroups, model.showUnitGroups))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.gestureZoom, model.gestureZoom))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.useCircleSelect, model.useCircleSelect))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.mouseSupport, model.mouseSupport))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.keyboardSupport, model.keyboardSupport))
        }
        add(SettingsPageItem.Toggle(I18n.settings.`interface`.forceEnglish, model.forceEnglish))
    }

    private fun displaySliders(): List<SettingsPageItem.Slider> = buildList {
        if (isPcPlatform()) {
            add(SettingsPageItem.Slider(I18n.settings.display.uiRenderScale, model.uiRenderScale, min = 0.5f, max = 3f))
        }
        add(SettingsPageItem.Slider(I18n.settings.display.scrollSpeed, model.scrollSpeed, min = 0.5f, max = 2.0f))
        if (isPcPlatform()) {
            add(
                SettingsPageItem.Slider(
                    I18n.settings.display.edgeScrollSpeed,
                    model.edgeScrollSpeed,
                    min = 0.5f,
                    max = 2.0f
                )
            )
        }
    }

    private fun audioToggles(): List<SettingsPageItem.Toggle> = listOf(
        SettingsPageItem.Toggle(I18n.settings.audio.enableSounds, model.enableSounds),
    )

    private fun audioSliders(): List<SettingsPageItem.Slider> = listOf(
        SettingsPageItem.Slider(I18n.settings.audio.masterVolume, model.masterVolume, min = 0.0f, max = 1.0f),
        SettingsPageItem.Slider(I18n.settings.audio.gameVolume, model.gameVolume, min = 0.0f, max = 1.0f),
        SettingsPageItem.Slider(I18n.settings.audio.interfaceVolume, model.interfaceVolume, min = 0.0f, max = 1.0f),
        SettingsPageItem.Slider(I18n.settings.audio.musicVolume, model.musicVolume, min = 0.0f, max = 1.0f),
    )

    private fun themeToggles(): List<SettingsPageItem.Toggle> = listOf(
        SettingsPageItem.Toggle(I18n.settings.theme.enableAnimations, model.enableAnimations),
        SettingsPageItem.Toggle(I18n.settings.display.showBackgroundBattleDemo, model.showBackgroundBattleDemo),
    )

    private fun gameplayToggles(): List<SettingsPageItem.Toggle> = buildList {
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.quickRally, model.quickRally))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.doubleClickToAttackMove, model.doubleClickToAttackMove))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.smartSelection, model.smartSelection))
        if (isAndroidPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.gameplay.autosaving, model.autosaving))
        }
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.udpInMultiplayer, model.udpInMultiplayer))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.showMapPingsOnBattlefield, model.showMapPingsOnBattlefield))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.showMapPingsOnMinimap, model.showMapPingsOnMinimap))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.showPlayerChatInGame, model.showPlayerChatInGame))
        if (isPcPlatform()) {
            add(
                SettingsPageItem.Toggle(
                    I18n.settings.gameplay.showChatAndPingShortcuts,
                    model.showChatAndPingShortcuts
                )
            )
        }
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.saveMultiplayerReplays, model.saveMultiplayerReplays))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.replaysShowRecordedChat, model.replaysShowRecordedChat))
        add(SettingsPageItem.Toggle(I18n.settings.`interface`.sendReports, model.sendReports))
    }

    fun items(): List<SettingsPageItem.Toggle> = displayToggles() + audioToggles() + gameplayToggles() + themeToggles()

    fun pageAt(index: Int): SettingsPageContent {
        val pages = visibleSettingsPages()
        val page = pages[index.coerceIn(0, pages.lastIndex)]
        return when (page) {
            SettingsPage.Display -> SettingsPageContent(
                page = page,
                items = buildList {
                    addAll(
                        if (isPcPlatform()) {
                            listOf(SettingsPageItem.RenderBackend(normalizeDesktopRenderBackend(this@SettingsViewModel.model.desktopRenderBackend.value)))
                        } else {
                            emptyList()
                        }
                    )
                    addAll(
                        if (isAndroidPlatform()) {
                            listOf(SettingsPageItem.StorageLocation(this@SettingsViewModel.model.storageType.value))
                        } else {
                            emptyList()
                        }
                    )
                    addAll(this@SettingsViewModel.displayToggles())
                    addAll(this@SettingsViewModel.displaySliders())
                },
            )

            SettingsPage.Audio -> SettingsPageContent(
                page = page,
                items = audioToggles() + audioSliders(),
            )

            SettingsPage.Gameplay -> SettingsPageContent(
                page = page,
                items = gameplayToggles(),
            )

            SettingsPage.KeyBindings -> SettingsPageContent(
                page = page,
                items = emptyList(),
            )

            SettingsPage.Theme -> SettingsPageContent(
                page = page,
                items = buildList {
                    addAll(this@SettingsViewModel.themeToggles())
                    add(
                        SettingsPageItem.Slider(
                            I18n.settings.theme.overlayOpacity,
                            this@SettingsViewModel.model.overlayOpacity,
                            min = 0f,
                            max = 1f,
                        )
                    )
                    ColorSchemeRegistry.schemes.mapTo(this) { scheme ->
                        SettingsPageItem.ColorSchemeSelector(
                            id = scheme.id,
                            label = scheme.displayName,
                            selected = this@SettingsViewModel.model.selectedColorSchemeId.value == scheme.id,
                        )
                    }
                },
            )
        }
    }
}

internal fun visibleSettingsPages(): List<SettingsPage> =
    if (isAndroidPlatform()) {
        SettingsPage.entries.filterNot { it == SettingsPage.KeyBindings }
    } else {
        SettingsPage.entries.toList()
    }

private fun isAndroidPlatform(): Boolean = GameEngine.isAndroidPlatform()

private fun isPcPlatform(): Boolean = GameEngine.isPC()

private fun normalizeDesktopRenderBackend(id: String?): String =
    if (id?.lowercase() == "skia") "skia" else "slick"

sealed interface SettingsAction {
    data object PreviewChanges : SettingsAction
    data object ApplyChanges : SettingsAction
    data object Back : SettingsAction
}

sealed interface SettingsOutcome {
    data object PreviewChanges : SettingsOutcome
    data object ApplyChanges : SettingsOutcome
    data class Navigate(val screen: AppScreen) : SettingsOutcome
}

object SettingsNavigation {
    fun outcomeFor(action: SettingsAction, origin: AppScreen = AppScreen.MainMenu): SettingsOutcome = when (action) {
        SettingsAction.PreviewChanges -> SettingsOutcome.PreviewChanges
        SettingsAction.ApplyChanges -> SettingsOutcome.ApplyChanges
        SettingsAction.Back ->
            SettingsOutcome.Navigate(
                if (origin == AppScreen.InGame || origin == AppScreen.Paused)
                    AppScreen.InGame
                else
                    AppScreen.MainMenu
            )
    }
}
