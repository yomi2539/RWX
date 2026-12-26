package io.github.rwx.ui.data

import io.github.rwx.i18n.I18n
import io.github.rwx.ui.ColorSchemeRegistry
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.SettingsModel
import io.github.rwx.ui.model.SettingsPage
import io.github.rwx.ui.model.SettingsPageContent
import io.github.rwx.ui.model.SettingsPageItem
import io.github.rwx.ui.model.isAndroidPlatform
import io.github.rwx.ui.model.isPcPlatform
import io.github.rwx.ui.model.normalizeDesktopRenderBackend
import io.github.rwx.ui.model.visibleSettingsPages

class SettingsCatalog {

    private fun displayToggles(): List<SettingsPageItem.Toggle> = buildList {
        if (isAndroidPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.display.batterySaving, SettingsModel.batterySaving))
            add(SettingsPageItem.Toggle(I18n.settings.display.highRefreshRate, SettingsModel.highRefreshRate))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.unlockedScreenRotation, SettingsModel.unlockedScreenRotation))
        }
        if (isPcPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.display.fullscreen, SettingsModel.slick2dFullScreen))
            add(SettingsPageItem.Toggle(I18n.settings.display.vsync, SettingsModel.vsync))
        }
        add(SettingsPageItem.Toggle(I18n.settings.display.showUnitHp, SettingsModel.showUnitHp))
        add(SettingsPageItem.Toggle(I18n.settings.display.showWaypoints, SettingsModel.showWaypoints))
        add(SettingsPageItem.Toggle(I18n.settings.display.showUnitIcons, SettingsModel.showUnitIcons))
        add(SettingsPageItem.Toggle(I18n.settings.display.useMinimapAllyColors, SettingsModel.useMinimapAllyColors))
        if (isAndroidPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.display.showZoomButton, SettingsModel.showZoomButton))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.immersiveFullScreen, SettingsModel.immersiveFullScreen))
            add(SettingsPageItem.Toggle(I18n.settings.display.renderDoubleScale, SettingsModel.renderDoubleScale))
        }
        add(SettingsPageItem.Toggle(I18n.settings.display.renderClouds, SettingsModel.renderClouds))
        add(SettingsPageItem.Toggle(I18n.settings.display.renderMapAtmosphere, SettingsModel.renderMapAtmosphere))
        add(SettingsPageItem.Toggle(I18n.settings.display.showWarLogOnScreen, SettingsModel.showWarLogOnScreen))
        add(SettingsPageItem.Toggle(I18n.settings.display.showFps, SettingsModel.showFps))
        if (isAndroidPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.classicInterface, SettingsModel.classicInterface))
        }
        if (isAndroidPlatform()) {
            add(
                SettingsPageItem.Toggle(
                    I18n.settings.display.experimentalAndroidOpenGlRenderer,
                    SettingsModel.useAndroidOpenGlRenderer,
                )
            )
        }
        if (!isAndroidPlatform() || SettingsModel.useAndroidOpenGlRenderer.value) {
            add(SettingsPageItem.Toggle(I18n.settings.display.shaderEffects, SettingsModel.shaderEffects))
            add(SettingsPageItem.Toggle(I18n.settings.display.teamShaders, SettingsModel.teamShaders))
        }
        add(SettingsPageItem.Toggle(I18n.settings.display.softFogFading, SettingsModel.softFogFading))
        add(SettingsPageItem.Toggle(I18n.settings.display.showHpChanges, SettingsModel.showHpChanges))
        if (isPcPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.mouseCapture, SettingsModel.mouseCaptureEnabled))
        }
        if (isAndroidPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.showUnitGroups, SettingsModel.showUnitGroups))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.gestureZoom, SettingsModel.gestureZoom))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.useCircleSelect, SettingsModel.useCircleSelect))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.mouseSupport, SettingsModel.mouseSupport))
            add(SettingsPageItem.Toggle(I18n.settings.`interface`.keyboardSupport, SettingsModel.keyboardSupport))
        }
        add(SettingsPageItem.Toggle(I18n.settings.`interface`.forceEnglish, SettingsModel.forceEnglish))
    }

    private fun displaySliders(): List<SettingsPageItem.Slider> = buildList {
        if (isPcPlatform()) {
            add(SettingsPageItem.Slider(I18n.settings.display.uiRenderScale, SettingsModel.uiRenderScale, min = 0.5f, max = 3f))
        }
        add(SettingsPageItem.Slider(I18n.settings.display.scrollSpeed, SettingsModel.scrollSpeed, min = 0.5f, max = 2.0f))
        if (isPcPlatform()) {
            add(
                SettingsPageItem.Slider(
                    I18n.settings.display.edgeScrollSpeed,
                    SettingsModel.edgeScrollSpeed,
                    min = 0.5f,
                    max = 2.0f
                )
            )
        }
    }

    private fun audioToggles(): List<SettingsPageItem.Toggle> = listOf(
        SettingsPageItem.Toggle(I18n.settings.audio.enableSounds, SettingsModel.enableSounds),
    )

    private fun audioSliders(): List<SettingsPageItem.Slider> = listOf(
        SettingsPageItem.Slider(I18n.settings.audio.masterVolume, SettingsModel.masterVolume, min = 0.0f, max = 1.0f),
        SettingsPageItem.Slider(I18n.settings.audio.gameVolume, SettingsModel.gameVolume, min = 0.0f, max = 1.0f),
        SettingsPageItem.Slider(I18n.settings.audio.interfaceVolume, SettingsModel.interfaceVolume, min = 0.0f, max = 1.0f),
        SettingsPageItem.Slider(I18n.settings.audio.musicVolume, SettingsModel.musicVolume, min = 0.0f, max = 1.0f),
    )

    private fun themeToggles(): List<SettingsPageItem.Toggle> = listOf(
        SettingsPageItem.Toggle(I18n.settings.theme.enableAnimations, SettingsModel.enableAnimations),
        SettingsPageItem.Toggle(I18n.settings.display.showBackgroundBattleDemo, SettingsModel.showBackgroundBattleDemo),
    )

    private fun gameplayToggles(): List<SettingsPageItem.Toggle> = buildList {
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.quickRally, SettingsModel.quickRally))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.doubleClickToAttackMove, SettingsModel.doubleClickToAttackMove))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.smartSelection, SettingsModel.smartSelection))
        if (isAndroidPlatform()) {
            add(SettingsPageItem.Toggle(I18n.settings.gameplay.autosaving, SettingsModel.autosaving))
        }
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.udpInMultiplayer, SettingsModel.udpInMultiplayer))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.showMapPingsOnBattlefield, SettingsModel.showMapPingsOnBattlefield))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.showMapPingsOnMinimap, SettingsModel.showMapPingsOnMinimap))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.showPlayerChatInGame, SettingsModel.showPlayerChatInGame))
        if (isPcPlatform()) {
            add(
                SettingsPageItem.Toggle(
                    I18n.settings.gameplay.showChatAndPingShortcuts,
                    SettingsModel.showChatAndPingShortcuts
                )
            )
        }
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.saveMultiplayerReplays, SettingsModel.saveMultiplayerReplays))
        add(SettingsPageItem.Toggle(I18n.settings.gameplay.replaysShowRecordedChat, SettingsModel.replaysShowRecordedChat))
        add(SettingsPageItem.Toggle(I18n.settings.`interface`.sendReports, SettingsModel.sendReports))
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
                            listOf(SettingsPageItem.RenderBackend(normalizeDesktopRenderBackend(SettingsModel.desktopRenderBackend.value)))
                        } else {
                            emptyList()
                        }
                    )
                    addAll(
                        if (isAndroidPlatform()) {
                            listOf(SettingsPageItem.StorageLocation(SettingsModel.storageType.value))
                        } else {
                            emptyList()
                        }
                    )
                    addAll(this@SettingsCatalog.displayToggles())
                    addAll(this@SettingsCatalog.displaySliders())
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
                    UiRegistry.availableStyles().mapTo(this) { style ->
                        SettingsPageItem.UiStyleSelector(
                            style.id, style.name.resolve(I18n.currentLocale.toLanguageTag()),
                            style.description.resolve(I18n.currentLocale.toLanguageTag()),
                            UiRegistry.styleFor(SettingsModel.selectedUiStyleId.value).id == style.id,
                        )
                    }
                    addAll(this@SettingsCatalog.themeToggles())
                    add(
                        SettingsPageItem.Slider(
                            I18n.settings.theme.overlayOpacity,
                            SettingsModel.overlayOpacity,
                            min = 0f,
                            max = 1f,
                        )
                    )
                    ColorSchemeRegistry.schemes.mapTo(this) { scheme ->
                        SettingsPageItem.ColorSchemeSelector(
                            id = scheme.id,
                            label = scheme.displayName,
                            selected = ColorSchemeRegistry.schemeFor(SettingsModel.selectedColorSchemeId.value).id == scheme.id,
                        )
                    }
                },
            )
        }
    }
}
