package io.github.rwx.ui.settings

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.SettingsEngine
import io.github.rwx.PREFERENCE_NAME
import io.github.rwx.Preference
import io.github.rwx.PreferenceStorage
import io.github.rwx.ui.ColorSchemeId
import io.github.rwx.ui.DEFAULT_OVERLAY_OPACITY
import io.github.rwx.ui.model.SettingsModel
import io.github.rwx.ui.normalizeOverlayOpacity

private fun normalizeUiRenderScale(value: Float): Float =
    if (value.isFinite()) value.coerceIn(0.5f, 3f) else 1f

class GameSettingsRepository(
    private val preferenceStorage: PreferenceStorage,
) {
    private val preferences: Preference
        get() = preferenceStorage.preference(PREFERENCE_NAME)

    fun loadInto() {
        loadFromPreferences()
        val live = GameEngine.getInstance()?.settingsEngine ?: return
        SettingsModel.batterySaving.value = live.batterySaving
        SettingsModel.highRefreshRate.value = live.highRefreshRate
        SettingsModel.slick2dFullScreen.value = live.slick2dFullScreen
        SettingsModel.vsync.value = live.renderVsync
        SettingsModel.showUnitHp.value = live.showHp
        SettingsModel.showWaypoints.value = live.showUnitWaypoints
        SettingsModel.showZoomButton.value = live.showZoomButton
        SettingsModel.showFps.value = live.showFps
        SettingsModel.renderClouds.value = live.renderClouds
        SettingsModel.renderDoubleScale.value = live.renderDoubleScale
        SettingsModel.uiRenderScale.value = normalizeUiRenderScale(live.uiRenderScale)
        SettingsModel.softFogFading.value = live.softFogFading
        SettingsModel.shaderEffects.value = live.shaderEffects
        SettingsModel.teamShaders.value = live.teamShaders
        SettingsModel.useAndroidOpenGlRenderer.value = live.newRender
        SettingsModel.renderBackground.value = live.renderBackground
        SettingsModel.renderExtraLayers.value = live.renderExtraLayers
        SettingsModel.showHpChanges.value = live.showHpChanges
        SettingsModel.showUnitIcons.value = live.showUnitIcons
        SettingsModel.useMinimapAllyColors.value = live.useMinimapAllyColors
        SettingsModel.showWarLogOnScreen.value = live.showWarLogOnScreen

        SettingsModel.mouseCaptureEnabled.value = live.enableMouseCapture
        SettingsModel.mouseSupport.value = live.mouseSupport
        SettingsModel.keyboardSupport.value = live.keyboardSupport
        SettingsModel.gestureZoom.value = live.gestureZoom
        SettingsModel.useCircleSelect.value = live.useCircleSelect
        SettingsModel.showUnitGroups.value = live.showUnitGroups
        SettingsModel.immersiveFullScreen.value = live.immersiveFullScreen
        SettingsModel.unlockedScreenRotation.value = live.unlockedScreenRotation
        SettingsModel.classicInterface.value = live.classicInterface
        SettingsModel.forceEnglish.value = live.forceEnglish

        SettingsModel.quickRally.value = live.quickRally
        SettingsModel.doubleClickToAttackMove.value = live.doubleClickToAttackMove
        SettingsModel.showMapPingsOnBattlefield.value = live.showMapPingsOnBattlefield
        SettingsModel.showMapPingsOnMinimap.value = live.showMapPingsOnMinimap
        SettingsModel.showPlayerChatInGame.value = live.showPlayerChatInGame
        SettingsModel.showChatAndPingShortcuts.value = live.showChatAndPingShortcuts
        SettingsModel.smartSelection.value = live.smartSelection_v2
        SettingsModel.autosaving.value = live.autosaving
        SettingsModel.udpInMultiplayer.value = live.udpInMultiplayer
        SettingsModel.saveMultiplayerReplays.value = live.saveMultiplayerReplays
        SettingsModel.replaysShowRecordedChat.value = live.replaysShowRecordedChat
        SettingsModel.sendReports.value = live.sendReports

        SettingsModel.enableSounds.value = live.enableSounds
        SettingsModel.masterVolume.value = live.masterVolume.coerceIn(0f, 1f)
        SettingsModel.gameVolume.value = live.gameVolume.coerceIn(0f, 1f)
        SettingsModel.interfaceVolume.value = live.interfaceVolume.coerceIn(0f, 1f)
        SettingsModel.musicVolume.value = live.musicVolume.coerceIn(0f, 1f)
        SettingsModel.scrollSpeed.value = live.scrollSpeed
        SettingsModel.edgeScrollSpeed.value = live.edgeScrollSpeed
        val externalStorageLink = live.externalSAFLink
        SettingsModel.storageType.value = if (
            GameEngine.isAndroidPlatform() &&
            live.storageType >= 2 &&
            externalStorageLink.isNullOrBlank()
        ) {
            0
        } else {
            live.storageType
        }
    }

    private fun loadFromPreferences() {
        val prefs = preferences
        SettingsModel.selectedUiStyleId.value = prefs.getString(KEY_UI_STYLE, "tactical") ?: "tactical"
        SettingsModel.batterySaving.value = prefs.getBoolean(KEY_BATTERY_SAVING, false)
        SettingsModel.highRefreshRate.value = prefs.getBoolean(KEY_HIGH_REFRESH_RATE, GameEngine.isPC())
        SettingsModel.slick2dFullScreen.value = prefs.getBoolean(KEY_SLICK2D_FULL_SCREEN, GameEngine.isPC())
        SettingsModel.vsync.value = prefs.getBoolean(KEY_RENDER_VSYNC, false)
        SettingsModel.showUnitHp.value = prefs.getBoolean(KEY_SHOW_HP, true)
        SettingsModel.showWaypoints.value = prefs.getBoolean(KEY_SHOW_UNIT_WAYPOINTS, true)
        SettingsModel.showZoomButton.value = prefs.getBoolean(KEY_SHOW_ZOOM_BUTTON, true)
        SettingsModel.showFps.value = prefs.getBoolean(KEY_SHOW_FPS, false)
        SettingsModel.renderClouds.value = prefs.getBoolean(KEY_RENDER_CLOUDS, false)
        SettingsModel.renderMapAtmosphere.value = prefs.getBoolean(KEY_RENDER_MAP_ATMOSPHERE, true)
        SettingsModel.renderDoubleScale.value = prefs.getBoolean(KEY_RENDER_DOUBLE_SCALE, false)
        SettingsModel.uiRenderScale.value = normalizeUiRenderScale(prefs.getFloat(KEY_UI_RENDER_SCALE, 1f))
        SettingsModel.softFogFading.value = prefs.getBoolean(KEY_SOFT_FOG_FADING, false)
        SettingsModel.shaderEffects.value = prefs.getBoolean(KEY_SHADER_EFFECTS, false)
        SettingsModel.teamShaders.value = prefs.getBoolean(KEY_TEAM_SHADERS, false)
        SettingsModel.useAndroidOpenGlRenderer.value = prefs.getBoolean(KEY_ANDROID_OPENGL_RENDERER, false)
        SettingsModel.showBackgroundBattleDemo.value = prefs.getBoolean(KEY_SHOW_BACKGROUND_BATTLE_DEMO, true)
        SettingsModel.renderBackground.value = prefs.getBoolean(KEY_RENDER_BACKGROUND, true)
        SettingsModel.renderExtraLayers.value = prefs.getBoolean(KEY_RENDER_EXTRA_LAYERS, true)
        SettingsModel.showHpChanges.value = prefs.getBoolean(KEY_SHOW_HP_CHANGES, true)
        SettingsModel.showUnitIcons.value = prefs.getBoolean(KEY_SHOW_UNIT_ICONS, true)
        SettingsModel.useMinimapAllyColors.value = prefs.getBoolean(KEY_USE_MINIMAP_ALLY_COLORS, true)
        SettingsModel.showWarLogOnScreen.value = prefs.getBoolean(KEY_SHOW_WAR_LOG_ON_SCREEN, true)

        SettingsModel.mouseCaptureEnabled.value = prefs.getBoolean(KEY_ENABLE_MOUSE_CAPTURE, false)
        SettingsModel.mouseSupport.value = prefs.getBoolean(KEY_MOUSE_SUPPORT, !GameEngine.isBlueStacks())
        SettingsModel.keyboardSupport.value = prefs.getBoolean(KEY_KEYBOARD_SUPPORT, true)
        SettingsModel.gestureZoom.value = prefs.getBoolean(KEY_GESTURE_ZOOM, true)
        SettingsModel.useCircleSelect.value = prefs.getBoolean(KEY_USE_CIRCLE_SELECT, false)
        SettingsModel.showUnitGroups.value = prefs.getBoolean(KEY_SHOW_UNIT_GROUPS, true)
        SettingsModel.immersiveFullScreen.value = prefs.getBoolean(KEY_IMMERSIVE_FULL_SCREEN, true)
        SettingsModel.unlockedScreenRotation.value = prefs.getBoolean(KEY_UNLOCKED_SCREEN_ROTATION, false)
        SettingsModel.classicInterface.value = prefs.getBoolean(KEY_CLASSIC_INTERFACE, false)
        SettingsModel.forceEnglish.value = prefs.getBoolean(KEY_FORCE_ENGLISH, false)
        SettingsModel.enableAnimations.value = prefs.getBoolean(KEY_ENABLE_ANIMATIONS, true)
        SettingsModel.overlayOpacity.value = normalizeOverlayOpacity(prefs.getFloat(KEY_OVERLAY_OPACITY, DEFAULT_OVERLAY_OPACITY))
        SettingsModel.desktopRenderBackend.value =
            normalizeDesktopRenderBackend(prefs.getString(KEY_DESKTOP_RENDER_BACKEND, "slick") ?: "slick")

        SettingsModel.quickRally.value = prefs.getBoolean(KEY_QUICK_RALLY, true)
        SettingsModel.doubleClickToAttackMove.value = prefs.getBoolean(KEY_DOUBLE_CLICK_TO_ATTACK_MOVE, true)
        SettingsModel.showMapPingsOnBattlefield.value = prefs.getBoolean(KEY_SHOW_MAP_PINGS_ON_BATTLEFIELD, true)
        SettingsModel.showMapPingsOnMinimap.value = prefs.getBoolean(KEY_SHOW_MAP_PINGS_ON_MINIMAP, true)
        SettingsModel.showPlayerChatInGame.value = prefs.getBoolean(KEY_SHOW_PLAYER_CHAT_IN_GAME, true)
        SettingsModel.showChatAndPingShortcuts.value = prefs.getBoolean(KEY_SHOW_CHAT_AND_PING_SHORTCUTS, true)
        SettingsModel.smartSelection.value = prefs.getBoolean(KEY_SMART_SELECTION, true)
        SettingsModel.autosaving.value = prefs.getBoolean(KEY_AUTOSAVING, true)
        SettingsModel.udpInMultiplayer.value = prefs.getBoolean(KEY_UDP_IN_MULTIPLAYER, false)
        SettingsModel.saveMultiplayerReplays.value = prefs.getBoolean(KEY_SAVE_MULTIPLAYER_REPLAYS, GameEngine.isPC())
        SettingsModel.replaysShowRecordedChat.value = prefs.getBoolean(KEY_REPLAYS_SHOW_RECORDED_CHAT, true)
        SettingsModel.sendReports.value = prefs.getBoolean(KEY_SEND_REPORTS, true)

        SettingsModel.enableSounds.value = prefs.getBoolean(KEY_ENABLE_SOUNDS, true)
        SettingsModel.masterVolume.value = prefs.getFloat(KEY_MASTER_VOLUME, 0.5f).coerceIn(0f, 1f)
        SettingsModel.gameVolume.value = prefs.getFloat(KEY_GAME_VOLUME, 1.0f).coerceIn(0f, 1f)
        SettingsModel.interfaceVolume.value = prefs.getFloat(KEY_INTERFACE_VOLUME, 0.8f).coerceIn(0f, 1f)
        SettingsModel.musicVolume.value = prefs.getFloat(KEY_MUSIC_VOLUME, 0.25f).coerceIn(0f, 1f)
        SettingsModel.scrollSpeed.value = prefs.getFloat(KEY_SCROLL_SPEED, 1.0f)
        SettingsModel.edgeScrollSpeed.value = prefs.getFloat(KEY_EDGE_SCROLL_SPEED, 1.0f)
        val storedStorageType = prefs.getInt(KEY_STORAGE_TYPE, if (GameEngine.isAndroidPlatform()) 2 else 0)
        val externalStorageLink = prefs.getString(KEY_EXTERNAL_SAF_LINK)
        SettingsModel.storageType.value = if (
            GameEngine.isAndroidPlatform() &&
            storedStorageType >= 2 &&
            externalStorageLink.isNullOrBlank()
        ) {
            0
        } else {
            storedStorageType
        }
        prefs.getString(KEY_COLOR_SCHEME)?.let { SettingsModel.selectedColorSchemeId.value = ColorSchemeId(it) }
    }

    fun applyLive() {
        normalizeAudioSettings()
        applySliderSettings(runtimeSettings())
        GameEngine.getInstance()?.musicManager?.onSettingsChanged()
    }

    fun saveExternalStorageLink(uri: String) {
        preferences.putString(KEY_EXTERNAL_SAF_LINK, uri)
        preferenceStorage.flush()
        runtimeSettings().externalSAFLink = uri
    }

    fun saveFrom() {
        normalizeAudioSettings()
        val settings = runtimeSettings()
        applyToLiveSettings(settings)
        settings.save()
        GameEngine.getInstance()?.musicManager?.onSettingsChanged()
        writePreferences()
        preferenceStorage.flush()
    }

    /**
     * Returns the settings object that a newly attached game engine will use.
     *
     * The settings screen is available before a [GameEngine] exists. In that state it is not
     * enough to update preferences: [SettingsEngine] may already have been initialized by the
     * platform bootstrap and would otherwise retain its old defaults when the game starts.
     */
    private fun runtimeSettings(): SettingsEngine =
        GameEngine.getInstance()?.settingsEngine ?: SettingsEngine.getInstance()

    private fun applyToLiveSettings(settings: SettingsEngine) {
        settings.batterySaving = SettingsModel.batterySaving.value
        settings.highRefreshRate = SettingsModel.highRefreshRate.value
        settings.slick2dFullScreen = SettingsModel.slick2dFullScreen.value
        settings.renderVsync = SettingsModel.vsync.value
        settings.showHp = SettingsModel.showUnitHp.value
        settings.showUnitWaypoints = SettingsModel.showWaypoints.value
        settings.showZoomButton = SettingsModel.showZoomButton.value
        settings.showFps = SettingsModel.showFps.value
        settings.renderClouds = SettingsModel.renderClouds.value
        settings.renderDoubleScale = SettingsModel.renderDoubleScale.value
        SettingsModel.uiRenderScale.value = normalizeUiRenderScale(SettingsModel.uiRenderScale.value)
        settings.uiRenderScale = SettingsModel.uiRenderScale.value
        settings.softFogFading = SettingsModel.softFogFading.value
        settings.shaderEffects = SettingsModel.shaderEffects.value
        settings.teamShaders = SettingsModel.teamShaders.value
        settings.newRender = SettingsModel.useAndroidOpenGlRenderer.value
        settings.renderBackground = SettingsModel.renderBackground.value
        settings.renderExtraLayers = SettingsModel.renderExtraLayers.value
        settings.showHpChanges = SettingsModel.showHpChanges.value
        settings.showUnitIcons = SettingsModel.showUnitIcons.value
        settings.useMinimapAllyColors = SettingsModel.useMinimapAllyColors.value
        settings.showWarLogOnScreen = SettingsModel.showWarLogOnScreen.value
        settings.enableMouseCapture = SettingsModel.mouseCaptureEnabled.value
        settings.mouseSupport = SettingsModel.mouseSupport.value
        settings.keyboardSupport = SettingsModel.keyboardSupport.value
        settings.gestureZoom = SettingsModel.gestureZoom.value
        settings.useCircleSelect = SettingsModel.useCircleSelect.value
        settings.showUnitGroups = SettingsModel.showUnitGroups.value
        settings.immersiveFullScreen = SettingsModel.immersiveFullScreen.value
        settings.unlockedScreenRotation = SettingsModel.unlockedScreenRotation.value
        settings.classicInterface = SettingsModel.classicInterface.value
        settings.forceEnglish = SettingsModel.forceEnglish.value
        settings.quickRally = SettingsModel.quickRally.value
        settings.doubleClickToAttackMove = SettingsModel.doubleClickToAttackMove.value
        settings.showMapPingsOnBattlefield = SettingsModel.showMapPingsOnBattlefield.value
        settings.showMapPingsOnMinimap = SettingsModel.showMapPingsOnMinimap.value
        settings.showPlayerChatInGame = SettingsModel.showPlayerChatInGame.value
        settings.showChatAndPingShortcuts = SettingsModel.showChatAndPingShortcuts.value
        settings.smartSelection_v2 = SettingsModel.smartSelection.value
        settings.autosaving = SettingsModel.autosaving.value
        settings.udpInMultiplayer = SettingsModel.udpInMultiplayer.value
        settings.saveMultiplayerReplays = SettingsModel.saveMultiplayerReplays.value
        settings.replaysShowRecordedChat = SettingsModel.replaysShowRecordedChat.value
        settings.sendReports = SettingsModel.sendReports.value
        settings.enableSounds = SettingsModel.enableSounds.value
        settings.masterVolume = SettingsModel.masterVolume.value
        settings.gameVolume = SettingsModel.gameVolume.value
        settings.interfaceVolume = SettingsModel.interfaceVolume.value
        settings.musicVolume = SettingsModel.musicVolume.value
        settings.scrollSpeed = SettingsModel.scrollSpeed.value
        settings.edgeScrollSpeed = SettingsModel.edgeScrollSpeed.value
        settings.storageType = SettingsModel.storageType.value
        if (GameEngine.isAndroidPlatform()) {
            settings.hasSelectedAStorageType = true
        }
    }

    private fun applySliderSettings(settings: SettingsEngine) {
        SettingsModel.uiRenderScale.value = normalizeUiRenderScale(SettingsModel.uiRenderScale.value)
        settings.uiRenderScale = SettingsModel.uiRenderScale.value
        settings.enableSounds = SettingsModel.enableSounds.value
        settings.masterVolume = SettingsModel.masterVolume.value
        settings.gameVolume = SettingsModel.gameVolume.value
        settings.interfaceVolume = SettingsModel.interfaceVolume.value
        settings.musicVolume = SettingsModel.musicVolume.value
        settings.scrollSpeed = SettingsModel.scrollSpeed.value
        settings.edgeScrollSpeed = SettingsModel.edgeScrollSpeed.value
    }

    private fun normalizeDesktopRenderBackend(id: String?): String =
        if (id?.lowercase() == "skia") "skia" else "slick"

    private fun normalizeAudioSettings() {
        SettingsModel.masterVolume.value = SettingsModel.masterVolume.value.coerceIn(0f, 1f)
        SettingsModel.gameVolume.value = SettingsModel.gameVolume.value.coerceIn(0f, 1f)
        SettingsModel.interfaceVolume.value = SettingsModel.interfaceVolume.value.coerceIn(0f, 1f)
        SettingsModel.musicVolume.value = SettingsModel.musicVolume.value.coerceIn(0f, 1f)
    }

    private fun writePreferences() {
        preferences
            .putString(KEY_UI_STYLE, SettingsModel.selectedUiStyleId.value)
            .putBoolean(KEY_BATTERY_SAVING, SettingsModel.batterySaving.value)
            .putBoolean(KEY_HIGH_REFRESH_RATE, SettingsModel.highRefreshRate.value)
            .putBoolean(KEY_SLICK2D_FULL_SCREEN, SettingsModel.slick2dFullScreen.value)
            .putBoolean(KEY_RENDER_VSYNC, SettingsModel.vsync.value)
            .putBoolean(KEY_SHOW_HP, SettingsModel.showUnitHp.value)
            .putBoolean(KEY_SHOW_UNIT_WAYPOINTS, SettingsModel.showWaypoints.value)
            .putBoolean(KEY_SHOW_ZOOM_BUTTON, SettingsModel.showZoomButton.value)
            .putBoolean(KEY_SHOW_FPS, SettingsModel.showFps.value)
            .putBoolean(KEY_RENDER_CLOUDS, SettingsModel.renderClouds.value)
            .putBoolean(KEY_RENDER_MAP_ATMOSPHERE, SettingsModel.renderMapAtmosphere.value)
            .putBoolean(KEY_RENDER_DOUBLE_SCALE, SettingsModel.renderDoubleScale.value)
            .putFloat(KEY_UI_RENDER_SCALE, normalizeUiRenderScale(SettingsModel.uiRenderScale.value))
            .putBoolean(KEY_SOFT_FOG_FADING, SettingsModel.softFogFading.value)
            .putBoolean(KEY_SHADER_EFFECTS, SettingsModel.shaderEffects.value)
            .putBoolean(KEY_TEAM_SHADERS, SettingsModel.teamShaders.value)
            .putBoolean(KEY_ANDROID_OPENGL_RENDERER, SettingsModel.useAndroidOpenGlRenderer.value)
            .putBoolean(KEY_SHOW_BACKGROUND_BATTLE_DEMO, SettingsModel.showBackgroundBattleDemo.value)
            .putBoolean(KEY_RENDER_BACKGROUND, SettingsModel.renderBackground.value)
            .putBoolean(KEY_RENDER_EXTRA_LAYERS, SettingsModel.renderExtraLayers.value)
            .putBoolean(KEY_SHOW_HP_CHANGES, SettingsModel.showHpChanges.value)
            .putBoolean(KEY_SHOW_UNIT_ICONS, SettingsModel.showUnitIcons.value)
            .putBoolean(KEY_USE_MINIMAP_ALLY_COLORS, SettingsModel.useMinimapAllyColors.value)
            .putBoolean(KEY_SHOW_WAR_LOG_ON_SCREEN, SettingsModel.showWarLogOnScreen.value)
            .putBoolean(KEY_ENABLE_MOUSE_CAPTURE, SettingsModel.mouseCaptureEnabled.value)
            .putBoolean(KEY_MOUSE_SUPPORT, SettingsModel.mouseSupport.value)
            .putBoolean(KEY_KEYBOARD_SUPPORT, SettingsModel.keyboardSupport.value)
            .putBoolean(KEY_GESTURE_ZOOM, SettingsModel.gestureZoom.value)
            .putBoolean(KEY_USE_CIRCLE_SELECT, SettingsModel.useCircleSelect.value)
            .putBoolean(KEY_SHOW_UNIT_GROUPS, SettingsModel.showUnitGroups.value)
            .putBoolean(KEY_IMMERSIVE_FULL_SCREEN, SettingsModel.immersiveFullScreen.value)
            .putBoolean(KEY_UNLOCKED_SCREEN_ROTATION, SettingsModel.unlockedScreenRotation.value)
            .putBoolean(KEY_CLASSIC_INTERFACE, SettingsModel.classicInterface.value)
            .putBoolean(KEY_FORCE_ENGLISH, SettingsModel.forceEnglish.value)
            .putBoolean(KEY_ENABLE_ANIMATIONS, SettingsModel.enableAnimations.value)
            .putFloat(KEY_OVERLAY_OPACITY, normalizeOverlayOpacity(SettingsModel.overlayOpacity.value))
            .putString(KEY_DESKTOP_RENDER_BACKEND, normalizeDesktopRenderBackend(SettingsModel.desktopRenderBackend.value))
            .putBoolean(KEY_QUICK_RALLY, SettingsModel.quickRally.value)
            .putBoolean(KEY_DOUBLE_CLICK_TO_ATTACK_MOVE, SettingsModel.doubleClickToAttackMove.value)
            .putBoolean(KEY_SHOW_MAP_PINGS_ON_BATTLEFIELD, SettingsModel.showMapPingsOnBattlefield.value)
            .putBoolean(KEY_SHOW_MAP_PINGS_ON_MINIMAP, SettingsModel.showMapPingsOnMinimap.value)
            .putBoolean(KEY_SHOW_PLAYER_CHAT_IN_GAME, SettingsModel.showPlayerChatInGame.value)
            .putBoolean(KEY_SHOW_CHAT_AND_PING_SHORTCUTS, SettingsModel.showChatAndPingShortcuts.value)
            .putBoolean(KEY_SMART_SELECTION, SettingsModel.smartSelection.value)
            .putBoolean(KEY_AUTOSAVING, SettingsModel.autosaving.value)
            .putBoolean(KEY_UDP_IN_MULTIPLAYER, SettingsModel.udpInMultiplayer.value)
            .putBoolean(KEY_SAVE_MULTIPLAYER_REPLAYS, SettingsModel.saveMultiplayerReplays.value)
            .putBoolean(KEY_REPLAYS_SHOW_RECORDED_CHAT, SettingsModel.replaysShowRecordedChat.value)
            .putBoolean(KEY_SEND_REPORTS, SettingsModel.sendReports.value)
            .putBoolean(KEY_ENABLE_SOUNDS, SettingsModel.enableSounds.value)
            .putFloat(KEY_MASTER_VOLUME, SettingsModel.masterVolume.value)
            .putFloat(KEY_GAME_VOLUME, SettingsModel.gameVolume.value)
            .putFloat(KEY_INTERFACE_VOLUME, SettingsModel.interfaceVolume.value)
            .putFloat(KEY_MUSIC_VOLUME, SettingsModel.musicVolume.value)
            .putFloat(KEY_SCROLL_SPEED, SettingsModel.scrollSpeed.value)
            .putFloat(KEY_EDGE_SCROLL_SPEED, SettingsModel.edgeScrollSpeed.value)
            .putInt(KEY_STORAGE_TYPE, SettingsModel.storageType.value)
            .putString(KEY_COLOR_SCHEME, SettingsModel.selectedColorSchemeId.value.value)
    }

    companion object {
        const val KEY_ANDROID_OPENGL_RENDERER = "newRender"
        private const val KEY_UI_STYLE = "uiStyle"
        private const val KEY_COLOR_SCHEME = "colorSchemeId"
        private const val KEY_ENABLE_ANIMATIONS = "enableAnimations"
        private const val KEY_OVERLAY_OPACITY = "overlayOpacity"
        private const val KEY_BATTERY_SAVING = "batterySaving"
        private const val KEY_HIGH_REFRESH_RATE = "highRefreshRate"
        private const val KEY_SLICK2D_FULL_SCREEN = "slick2dFullScreen"
        private const val KEY_RENDER_VSYNC = "renderVsync"
        private const val KEY_SHOW_HP = "showHp"
        private const val KEY_SHOW_UNIT_WAYPOINTS = "showUnitWaypoints"
        private const val KEY_SHOW_ZOOM_BUTTON = "showZoomButton"
        private const val KEY_SHOW_FPS = "showFps"
        private const val KEY_RENDER_CLOUDS = "renderClouds"
        private const val KEY_RENDER_MAP_ATMOSPHERE = "renderMapAtmosphere"
        private const val KEY_RENDER_DOUBLE_SCALE = "renderDoubleScale"
        private const val KEY_UI_RENDER_SCALE = "uiRenderScale"
        private const val KEY_SOFT_FOG_FADING = "softFogFading"
        private const val KEY_SHADER_EFFECTS = "shaderEffects"
        private const val KEY_TEAM_SHADERS = "teamShaders"
        private const val KEY_SHOW_BACKGROUND_BATTLE_DEMO = "showBackgroundBattleDemo"
        private const val KEY_RENDER_BACKGROUND = "renderBackground"
        private const val KEY_RENDER_EXTRA_LAYERS = "renderExtraLayers"
        private const val KEY_SHOW_HP_CHANGES = "showHpChanges"
        private const val KEY_SHOW_UNIT_ICONS = "showUnitIcons"
        private const val KEY_USE_MINIMAP_ALLY_COLORS = "useMinimapAllyColors"
        private const val KEY_SHOW_WAR_LOG_ON_SCREEN = "showWarLogOnScreen"
        private const val KEY_ENABLE_MOUSE_CAPTURE = "enableMouseCapture"
        private const val KEY_MOUSE_SUPPORT = "mouseSupport"
        private const val KEY_KEYBOARD_SUPPORT = "keyboardSupport"
        private const val KEY_GESTURE_ZOOM = "gestureZoom"
        private const val KEY_USE_CIRCLE_SELECT = "useCircleSelect"
        private const val KEY_SHOW_UNIT_GROUPS = "showUnitGroups"
        private const val KEY_IMMERSIVE_FULL_SCREEN = "immersiveFullScreen"
        private const val KEY_UNLOCKED_SCREEN_ROTATION = "unlockedScreenRotation"
        private const val KEY_CLASSIC_INTERFACE = "classicInterface"
        private const val KEY_FORCE_ENGLISH = "forceEnglish"
        private const val KEY_QUICK_RALLY = "quickRally"
        private const val KEY_DOUBLE_CLICK_TO_ATTACK_MOVE = "doubleClickToAttackMove"
        private const val KEY_SHOW_MAP_PINGS_ON_BATTLEFIELD = "showMapPingsOnBattlefield"
        private const val KEY_SHOW_MAP_PINGS_ON_MINIMAP = "showMapPingsOnMinimap"
        private const val KEY_SHOW_PLAYER_CHAT_IN_GAME = "showPlayerChatInGame"
        private const val KEY_SHOW_CHAT_AND_PING_SHORTCUTS = "showChatAndPingShortcuts"
        private const val KEY_SMART_SELECTION = "smartSelection_v2"
        private const val KEY_AUTOSAVING = "autosaving"
        private const val KEY_UDP_IN_MULTIPLAYER = "udpInMultiplayer"
        private const val KEY_SAVE_MULTIPLAYER_REPLAYS = "saveMultiplayerReplays"
        private const val KEY_REPLAYS_SHOW_RECORDED_CHAT = "replaysShowRecordedChat"
        private const val KEY_SEND_REPORTS = "sendReports"
        private const val KEY_ENABLE_SOUNDS = "enableSounds"
        private const val KEY_MASTER_VOLUME = "masterVolume"
        private const val KEY_GAME_VOLUME = "gameVolume"
        private const val KEY_INTERFACE_VOLUME = "interfaceVolume"
        private const val KEY_MUSIC_VOLUME = "musicVolume"
        private const val KEY_SCROLL_SPEED = "scrollSpeed"
        private const val KEY_EDGE_SCROLL_SPEED = "edgeScrollSpeed"
        private const val KEY_STORAGE_TYPE = "storageType"
        private const val KEY_EXTERNAL_SAF_LINK = "externalSAFLink"
        private const val KEY_DESKTOP_RENDER_BACKEND = "desktopRenderBackend"
    }
}
