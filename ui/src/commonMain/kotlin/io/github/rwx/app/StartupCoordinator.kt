package io.github.rwx.app

import io.github.rwx.ui.viewmodel.*
import io.github.rwx.ui.AppScreen

internal class StartupCoordinator(
    private val battleRoomViewModel: BattleRoomViewModel,
    private val enginePreparation: EnginePreparation,
) {
    fun start(targetScreen: AppScreen) {
        val startupWarmupMapPath = when (targetScreen) {
            AppScreen.InGame -> battleRoomViewModel.selectedOrDefaultMap()?.mapAssetPath
            AppScreen.BattleRoom -> {
                battleRoomViewModel.selectedOrDefaultMap()?.let { map ->
                    battleRoomViewModel.prepareForMap(map)
                }
                null
            }

            else -> null
        }
        enginePreparation.request(
            mapPath = startupWarmupMapPath,
            targetScreen = targetScreen,
        )
    }
}
