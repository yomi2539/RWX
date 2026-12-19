package io.github.rwx.ui.di

import io.github.rwx.PlatformStorage
import io.github.rwx.ui.host.*
import io.github.rwx.ui.model.*
import io.github.rwx.ui.settings.GameSettingsRepository
import org.koin.dsl.module

val uiModule = module {
    single { GameSettingsRepository(preferenceStorage = get()) }
    single<LevelSelectViewModelFactory> {
        val storage = get<PlatformStorage>()
        val viewModels = mutableMapOf<LevelSelectMode, LevelSelectViewModel>()
        object : LevelSelectViewModelFactory {
            override fun create(mode: LevelSelectMode): LevelSelectViewModel =
                synchronized(viewModels) {
                    viewModels.getOrPut(mode) { LevelSelectViewModel(mode, storage) }
                }

            override fun invalidateCaches() {
                synchronized(viewModels) {
                    viewModels.values.forEach { it.invalidateCache() }
                }
            }
        }
    }
    single<ReplaySelectViewModelFactory> {
        ReplaySelectViewModelFactory { ReplaySelectViewModel() }
    }

    factory { parameters ->
        MainMenuSceneHost(
            model = parameters.getOrNull<SettingsModel>() ?: SettingsModel(),
            onAction = parameters.getOrNull<(MainMenuAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        PauseMenuSceneHost(
            model = parameters.getOrNull<SettingsModel>() ?: SettingsModel(),
            onAction = parameters.getOrNull<(PauseMenuAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        LevelSelectSceneHost(
            model = parameters.getOrNull<SettingsModel>() ?: SettingsModel(),
            viewModelFactory = get(),
            onAction = parameters.getOrNull<LevelSelectActionHandler>() ?: LevelSelectActionHandler {},
        )
    }
    factory { parameters ->
        ReplaySelectSceneHost(
            model = parameters.getOrNull<SettingsModel>() ?: SettingsModel(),
            viewModelFactory = get(),
            onAction = parameters.getOrNull<ReplaySelectActionHandler>() ?: ReplaySelectActionHandler {},
        )
    }
    factory { parameters ->
        SettingsSceneHost(
            model = parameters.getOrNull<SettingsModel>() ?: SettingsModel(),
            onAction = parameters.getOrNull<(SettingsAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        DialogSceneHost(
            model = parameters.getOrNull<SettingsModel>() ?: SettingsModel(),
            onVisibilityChanged = parameters.getOrNull<(Boolean) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        LoadingDialogSceneHost(
            model = parameters.getOrNull<SettingsModel>() ?: SettingsModel(),
            onVisibilityChanged = parameters.getOrNull<(Boolean) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        MultiplayerSceneHost(
            onAction = parameters.getOrNull<(MultiplayerAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        ModsSceneHost(
            onAction = parameters.getOrNull<(ModsAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        ResourceBrowserSceneHost(
            onAction = parameters.getOrNull<(ResourceBrowserAction) -> Unit>() ?: {},
        )
    }
    factory { parameters ->
        BattleRoomSceneHost(
            onAction = parameters.getOrNull<(BattleRoomAction) -> Unit>() ?: {},
        )
    }
}
