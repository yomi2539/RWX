package io.github.rwx.ui.data

import io.github.rwx.i18n.I18n
import io.github.rwx.ui.ColorSchemeRegistry
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.*

class SettingsCatalog(val model: SettingsModel) {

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
                            listOf(SettingsPageItem.RenderBackend(normalizeDesktopRenderBackend(this@SettingsCatalog.model.desktopRenderBackend.value)))
                        } else {
                            emptyList()
                        }
                    )
                    addAll(
                        if (isAndroidPlatform()) {
                            listOf(SettingsPageItem.StorageLocation(this@SettingsCatalog.model.storageType.value))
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
                            UiRegistry.styleFor(model.selectedUiStyleId.value).id == style.id,
                        )
                    }
                    addAll(this@SettingsCatalog.themeToggles())
                    add(
                        SettingsPageItem.Slider(
                            I18n.settings.theme.overlayOpacity,
                            this@SettingsCatalog.model.overlayOpacity,
                            min = 0f,
                            max = 1f,
                        )
                    )
                    ColorSchemeRegistry.schemes.mapTo(this) { scheme ->
                        SettingsPageItem.ColorSchemeSelector(
                            id = scheme.id,
                            label = scheme.displayName,
                            selected = ColorSchemeRegistry.schemeFor(this@SettingsCatalog.model.selectedColorSchemeId.value).id == scheme.id,
                        )
                    }
                },
            )
        }
    }
}
