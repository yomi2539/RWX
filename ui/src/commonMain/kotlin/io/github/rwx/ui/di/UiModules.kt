package io.github.rwx.ui.di

import io.github.rwx.PlatformStorage
import io.github.rwx.ui.data.MapCatalog
import io.github.rwx.ui.data.MapCatalogFactory
import io.github.rwx.ui.data.ReplayCatalog
import io.github.rwx.ui.data.ReplayCatalogFactory
import io.github.rwx.ui.model.*
import io.github.rwx.ui.settings.GameSettingsRepository
import io.github.rwx.ui.viewmodel.*
import org.koin.dsl.module

val uiModule = module {
    single { GameSettingsRepository(preferenceStorage = get()) }
    single<MapCatalogFactory> {
        val storage = get<PlatformStorage>()
        val catalogs = mutableMapOf<LevelSelectMode, MapCatalog>()
        object : MapCatalogFactory {
            override fun create(mode: LevelSelectMode): MapCatalog =
                synchronized(catalogs) {
                    catalogs.getOrPut(mode) { MapCatalog(mode, storage) }
                }

            override fun invalidateCaches() {
                synchronized(catalogs) {
                    catalogs.values.forEach { it.invalidateCache() }
                }
            }
        }
    }
    single<ReplayCatalogFactory> {
        ReplayCatalogFactory { ReplayCatalog() }
    }

    factory { parameters ->
        MainMenuViewModel(
            onAction = parameters.getOrNull<(MainMenuAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        LevelSelectViewModel(
            catalogFactory = get(),
            onAction = parameters.getOrNull<LevelSelectActionHandler>() ?: LevelSelectActionHandler {},
        )
    }
    factory { parameters ->
        ReplaySelectViewModel(
            catalogFactory = get(),
            onAction = parameters.getOrNull<ReplaySelectActionHandler>() ?: ReplaySelectActionHandler {},
        )
    }
    factory { parameters ->
        SettingsViewModel(
            model = parameters.getOrNull<SettingsModel>() ?: SettingsModel(),
            onAction = parameters.getOrNull<(SettingsAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        DialogViewModel(
            onVisibilityChanged = parameters.getOrNull<(Boolean) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        LoadingDialogViewModel(
            onVisibilityChanged = parameters.getOrNull<(Boolean) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        MultiplayerViewModel(
            onAction = parameters.getOrNull<(MultiplayerAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        ModsViewModel(
            onAction = parameters.getOrNull<(ModsAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        ResourceBrowserViewModel(
            onAction = parameters.getOrNull<(ResourceBrowserAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        BattleRoomViewModel(
            onAction = parameters.getOrNull<(BattleRoomAction) -> Unit>() ?: {},
        )
    }
}
