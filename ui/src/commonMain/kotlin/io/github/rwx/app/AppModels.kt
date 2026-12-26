package io.github.rwx.app

import androidx.lifecycle.ViewModel
import io.github.rwx.i18n.I18n
import io.github.rwx.session.GameSession
import io.github.rwx.ui.model.*
import io.github.rwx.ui.viewmodel.*
import org.koin.core.Koin
import org.koin.core.parameter.parametersOf
import org.koin.mp.KoinPlatform.getKoin

internal class AppModels(
    val owner: UiViewModelOwner,
    options: AppOptions,
    private val onCommand: (AppCommand) -> Unit,
    private val koin: Koin = getKoin(),
) {
    fun dispatch(command: AppCommand) = onCommand(command)

    private inline fun <reified T : ViewModel> resolve(vararg parameters: Any): T = owner.get(T::class) {
        koin.get<T> { parametersOf(*parameters) }
    }

    val loadingDialog = resolve<LoadingDialogViewModel>()
    val gameOverlay = owner.get(GameOverlayViewModel::class) { GameOverlayViewModel(koin.get<GameSession>()) }
    val loading = owner.get(LoadingViewModel::class) { LoadingViewModel() }
    val mainMenu = resolve<MainMenuViewModel>({ action: MainMenuAction -> dispatch(AppCommand.Menu(action)) })
    val levelSelect = resolve<LevelSelectViewModel>(LevelSelectActionHandler { dispatch(AppCommand.LevelSelect(it)) })
    val replaySelect =
        resolve<ReplaySelectViewModel>(ReplaySelectActionHandler { dispatch(AppCommand.ReplaySelect(it)) })
    val settings = resolve<SettingsViewModel>({ action: SettingsAction -> dispatch(AppCommand.Settings(action)) })
    val multiplayer =
        resolve<MultiplayerViewModel>({ action: MultiplayerAction -> dispatch(AppCommand.Multiplayer(action)) })
    val mods = resolve<ModsViewModel>({ action: ModsAction -> dispatch(AppCommand.Mods(action)) })
    val resourceBrowser =
        resolve<ResourceBrowserViewModel>({ action: ResourceBrowserAction -> dispatch(AppCommand.ResourceBrowser(action)) })
    val battleRoom =
        resolve<BattleRoomViewModel>({ action: BattleRoomAction -> dispatch(AppCommand.BattleRoom(action)) })
    val dialog = resolve<DialogViewModel>()

    init {
        mainMenu.updateItems()
        options.levelSelectMode?.let(levelSelect::updateMaps)
        options.settingsPage?.let(settings::showPage)
        if (options.showDemoDialog) {
            dialog.show(
                Dialog(
                    title = "Connection Error",
                    message = "Unable to reach the server.\nPlease check your connection and try again.",
                    buttons = listOf(DialogButton(I18n.common.ok())),
                ),
            )
        }
    }
}
