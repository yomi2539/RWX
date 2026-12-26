package io.github.rwx.app

import io.github.rwx.logger
import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.model.ReplayEntry
import io.github.rwx.ui.viewmodel.UiViewModelOwner

internal class AppRuntime(
    private val owner: UiViewModelOwner,
    private val host: AppHost,
    private val options: AppOptions,
    private val lifetime: AppLifetime,
) {
    private val settings = AppSettings(options)
    private val models: AppModels = AppModels(owner, options, ::dispatch)

    init {
        settings.configure(models.settings)
    }

    private val navigator: AppNavigator = AppNavigator(onStateChanged = ::onStateChanged)
    private val updates = AppUpdates(models)
    private val game: AppGame = AppGame(models, navigator, host, updates.aboutDialog, options, settings)
    private val multiplayer: AppMultiplayer =
        AppMultiplayer(models, navigator, game, updates.aboutDialog, options).also {
            lifetime.onClose(it.preparation::close)
        }
    private val resources: AppResources = AppResources(models, game.gameSession, updates.aboutDialog, navigator)
    private val navigationEffects: NavigationEffects = NavigationEffects(models, game, multiplayer, settings, options)
    private val appViewModel = owner.get(AppViewModel::class) {
        AppViewModel(models, navigator, game, settings)
    }

    private fun onStateChanged(state: AppFlowState): Unit = navigationEffects.onStateChanged(state)

    private fun dispatch(command: AppCommand) {
        when (command) {
            is AppCommand.Menu -> game.handle(command.action)
            is AppCommand.MenuReplay -> game.replayFromMenu(command.replay)
            AppCommand.DiscardGame -> game.discardGame()
            is AppCommand.LevelSelect -> game.handle(command.action)
            is AppCommand.ReplaySelect -> game.handle(command.action)
            is AppCommand.Settings -> settings.handle(command.action, navigator) {
                game.surface.apply(navigator.snapshot)
            }

            is AppCommand.Multiplayer -> multiplayer.handle(command.action)
            is AppCommand.BattleRoom -> multiplayer.handle(command.action)
            is AppCommand.Mods -> resources.handle(command.action)
            is AppCommand.ResourceBrowser -> resources.handle(command.action)
        }
    }

    fun install(): AppSession {
        lifetime.onClose { game.gameSession.setInGameMenuCallbacks(null) }
        game.installMenuCallbacks()
        game.start(options.initialTarget)
        game.surface.apply(navigator.snapshot)
        appViewModel.observeModels()
        val loop = lifetime.own(
            AppFrameLoop(models, navigator, host, game, multiplayer, updates, appViewModel::refresh)
        )
        loop.start()
        logger.info { "Starting application" }
        logger.info { "Prepared game presenter and UI ViewModels" }
        applyLaunchOptions()
        appViewModel.refresh(force = true)
        return AppSession(appViewModel, owner, lifetime)
    }

    private fun applyLaunchOptions() {
        options.joinServer?.let { address ->
            multiplayer.connection.joinOriginalServer(address, roomLabel = address)
        }
        options.autoReplay?.let { replayName ->
            game.launcher.enterReplay(
                ReplayEntry(
                    id = 0,
                    fileName = replayName,
                    displayName = replayName,
                    replayName = replayName,
                    modifiedAt = "",
                    sizeLabel = "",
                ),
                startNew = true,
            )
        }
    }
}
