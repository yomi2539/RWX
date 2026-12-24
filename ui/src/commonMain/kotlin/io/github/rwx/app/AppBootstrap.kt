package io.github.rwx.app

import io.github.rwx.AppMetadata
import io.github.rwx.PlatformBridge
import io.github.rwx.i18n.I18n
import io.github.rwx.mod.ModRepository
import io.github.rwx.mod.registry.ModFrontendBridge
import io.github.rwx.net.ResourceBrowserRepository
import io.github.rwx.net.UpdateRepository
import io.github.rwx.session.GameSession
import io.github.rwx.ui.ColorSchemeRegistry
import io.github.rwx.ui.data.MapCatalogFactory
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.model.*
import io.github.rwx.ui.settings.GameSettingsRepository
import io.github.rwx.ui.viewmodel.*
import org.koin.core.parameter.parametersOf
import org.koin.mp.KoinPlatform.getKoin

internal class ActionHandlers {
    var menu: (MainMenuAction) -> Unit = {}
    var menuReplay: (ReplayEntry) -> Unit = {}
    var discardGame: () -> Unit = {}
    var levelSelect: (LevelSelectAction) -> Unit = {}
    var replaySelect: (ReplaySelectAction) -> Unit = {}
    var settings: (SettingsAction) -> Unit = {}
    var multiplayer: (MultiplayerAction) -> Unit = {}
    var mods: (ModsAction) -> Unit = {}
    var resourceBrowser: (ResourceBrowserAction) -> Unit = {}
    var battleRoom: (BattleRoomAction) -> Unit = {}
}

internal data class AppBootstrap(
    val viewModelOwner: UiViewModelOwner,
    val platformBridge: PlatformBridge?,
    val appMetadata: AppMetadata,
    val gameSession: GameSession,
    val menuBackgroundSession: GameSession,
    val modRepository: ModRepository,
    val resourceBrowserRepository: ResourceBrowserRepository,
    val updateRepository: UpdateRepository,
    val settingsRepository: GameSettingsRepository,
    val actions: ActionHandlers,
    val settingsModel: SettingsModel,
    val gameOverlayViewModel: GameOverlayViewModel,
    val loadingViewModel: LoadingViewModel,
    val mainMenuViewModel: MainMenuViewModel,
    val levelSelectViewModel: LevelSelectViewModel,
    val mapCatalogFactory: MapCatalogFactory,
    val replaySelectViewModel: ReplaySelectViewModel,
    val settingsViewModel: SettingsViewModel,
    val multiplayerViewModel: MultiplayerViewModel,
    val modsViewModel: ModsViewModel,
    val resourceBrowserViewModel: ResourceBrowserViewModel,
    val loadingDialogViewModel: LoadingDialogViewModel,
    val battleRoomViewModel: BattleRoomViewModel,
    val dialogViewModel: DialogViewModel,
)

internal fun createAppBootstrap(
    options: AppOptions,
): AppBootstrap {
    val koin = getKoin()
    val platformBridge = runCatching { koin.get<PlatformBridge>() }.getOrNull()
    val appMetadata = platformBridge?.appMetadata ?: runCatching { koin.get<AppMetadata>() }.getOrDefault(AppMetadata())

    val gameSession = koin.get<GameSession>()
    val modRepository = koin.get<ModRepository>()
    val resourceBrowserRepository = koin.get<ResourceBrowserRepository>()
    val updateRepository = koin.get<UpdateRepository>()
    val settingsRepository = koin.get<GameSettingsRepository>()
    val actions = ActionHandlers()
    val viewModelOwner = UiViewModelOwner()

    val settingsModel = SettingsModel()
    settingsRepository.loadInto(settingsModel)
    if (options.colorSchemeId != ColorSchemeRegistry.defaultSchemeId) {
        settingsModel.selectedColorSchemeId.value = options.colorSchemeId
    }

    val loadingDialogViewModel = viewModelOwner.get(LoadingDialogViewModel::class) {
        koin.get<LoadingDialogViewModel> {
            parametersOf(settingsModel)
        }
    }

    val gameOverlayViewModel = viewModelOwner.get(GameOverlayViewModel::class) { GameOverlayViewModel(gameSession) }

    val loadingViewModel = viewModelOwner.get(LoadingViewModel::class) { LoadingViewModel() }

    val mainMenuViewModel = viewModelOwner.get(MainMenuViewModel::class) {
        koin.get<MainMenuViewModel> {
            parametersOf(settingsModel, { action: MainMenuAction -> actions.menu(action) })
        }
    }
    mainMenuViewModel.updateItems()

    val levelSelectViewModel = viewModelOwner.get(LevelSelectViewModel::class) {
        koin.get<LevelSelectViewModel> {
            parametersOf(
                settingsModel,
                LevelSelectActionHandler { actions.levelSelect(it) },
            )
        }
    }
    val mapCatalogFactory = koin.get<MapCatalogFactory>()

    val replaySelectViewModel = viewModelOwner.get(ReplaySelectViewModel::class) {
        koin.get<ReplaySelectViewModel> {
            parametersOf(
                settingsModel,
                ReplaySelectActionHandler { actions.replaySelect(it) },
            )
        }
    }

    val settingsViewModel = viewModelOwner.get(SettingsViewModel::class) {
        koin.get<SettingsViewModel> {
            parametersOf(settingsModel, { action: SettingsAction -> actions.settings(action) })
        }
    }

    val multiplayerViewModel = viewModelOwner.get(MultiplayerViewModel::class) {
        koin.get<MultiplayerViewModel> {
            parametersOf(settingsModel, { action: MultiplayerAction -> actions.multiplayer(action) })
        }
    }

    val modsViewModel = viewModelOwner.get(ModsViewModel::class) {
        koin.get<ModsViewModel> {
            parametersOf(settingsModel, { action: ModsAction -> actions.mods(action) })
        }
    }
    modsViewModel.updateMods(modRepository.listMods())

    val resourceBrowserViewModel = viewModelOwner.get(ResourceBrowserViewModel::class) {
        koin.get<ResourceBrowserViewModel> {
            parametersOf(settingsModel, { action: ResourceBrowserAction -> actions.resourceBrowser(action) })
        }
    }

    val battleRoomViewModel = viewModelOwner.get(BattleRoomViewModel::class) {
        koin.get<BattleRoomViewModel> {
            parametersOf(settingsModel, { action: BattleRoomAction -> actions.battleRoom(action) })
        }
    }

    val dialogViewModel = viewModelOwner.get(DialogViewModel::class) {
        koin.get<DialogViewModel> {
            parametersOf(settingsModel)
        }
    }

    settingsViewModel.configure(settingsRepository, platformBridge)
    mainMenuViewModel.configure(
        gameSession,
        { replaySelectViewModel.state.value.replays },
        replaySelectViewModel::refresh
    )

    options.levelSelectMode?.let(levelSelectViewModel::updateMaps)
    options.settingsPage?.let(settingsViewModel::showPage)
    if (options.showDemoDialog) {
        dialogViewModel.show(
            Dialog(
                title = "Connection Error",
                message = "Unable to reach the server.\nPlease check your connection and try again.",
                buttons = listOf(DialogButton(I18n.common.ok())),
            ),
        )
    }

    return AppBootstrap(
        viewModelOwner = viewModelOwner,
        platformBridge = platformBridge,
        appMetadata = appMetadata,
        gameSession = gameSession,
        menuBackgroundSession = gameSession,
        modRepository = modRepository,
        resourceBrowserRepository = resourceBrowserRepository,
        updateRepository = updateRepository,
        settingsRepository = settingsRepository,
        actions = actions,
        settingsModel = settingsModel,
        gameOverlayViewModel = gameOverlayViewModel,
        loadingViewModel = loadingViewModel,
        mainMenuViewModel = mainMenuViewModel,
        levelSelectViewModel = levelSelectViewModel,
        mapCatalogFactory = mapCatalogFactory,
        replaySelectViewModel = replaySelectViewModel,
        settingsViewModel = settingsViewModel,
        multiplayerViewModel = multiplayerViewModel,
        modsViewModel = modsViewModel,
        resourceBrowserViewModel = resourceBrowserViewModel,
        loadingDialogViewModel = loadingDialogViewModel,
        battleRoomViewModel = battleRoomViewModel,
        dialogViewModel = dialogViewModel,
    )
}
