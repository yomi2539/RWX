package io.github.mods.areacontrol

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.rwx.mod.JvmMod
import io.github.rwx.mod.api.*

class AreaControlMod : JvmMod() {
    private var activeMode by mutableStateOf<AreaControlMode?>(null)
    private var progressDisplay by mutableStateOf(DISPLAY_HUD)
    private var progressMenuId: Int? = null

    override fun init() {
        progressDisplay = api.preferences.getString(PREF_PROGRESS_DISPLAY, DISPLAY_HUD)
            ?.takeIf { it == DISPLAY_HUD || it == DISPLAY_WINDOW } ?: DISPLAY_HUD
        api.rules.registerGameMode(
            GameModeDefinition(
                id = MODE_ID,
                displayName = areaText("Area Control", "区域控制", "Контроль территорий"),
                objectTypes = setOf(ZONE_TYPE),
                mapPropertyKeys = setOf("type", "area_control_score_limit", "area_control_score_interval"),
                factory = GameModeFactory { context, snapshot ->
                    AreaControlMode(context, snapshot).also { mode ->
                        mode.onDisposed = { if (activeMode === mode) activeMode = null }
                        activeMode = mode
                    }
                },
            )
        )
        AreaControlEditor.register(api)
        api.ui.registerWindow(WINDOW_ID, areaText("Area Control", "区域控制", "Контроль территорий")) {
            AreaControlWindow(activeMode?.hudState)
        }
        api.ui.registerHud("area-control.hud") {
            if (progressDisplay == DISPLAY_HUD) activeMode?.hudState?.let { AreaControlHud(it) }
        }
        api.ui.registerSettingsPanel(
            areaText(
                "Area Control Settings",
                "区域控制设置",
                "Настройки контроля территорий"
            )
        ) { context ->
            AreaControlSettings(context, progressDisplay) { value ->
                progressDisplay = value
                api.preferences.putString(PREF_PROGRESS_DISPLAY, value)
                syncProgressMenu()
            }
        }
        syncProgressMenu()
    }

    private fun syncProgressMenu() {
        val menuId = progressMenuId
        if (progressDisplay == DISPLAY_WINDOW && menuId == null) {
            progressMenuId =
                api.ui.addInGameMenuItem(text = areaText("Area Control", "区域控制", "Контроль территорий")) {
                    api.ui.openWindow(WINDOW_ID)
                }
        } else if (progressDisplay != DISPLAY_WINDOW && menuId != null) {
            api.ui.removeInGameMenuItem(menuId)
            progressMenuId = null
        }
    }

    override fun dispose() {
        progressMenuId?.let(api.ui::removeInGameMenuItem)
        progressMenuId = null
        activeMode = null
    }

    private companion object {
        const val WINDOW_ID = "area-control.progress"
    }
}
