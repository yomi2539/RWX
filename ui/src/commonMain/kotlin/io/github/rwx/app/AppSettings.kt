package io.github.rwx.app

import io.github.rwx.PlatformBridge
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.ColorSchemeRegistry
import io.github.rwx.ui.model.SettingsAction
import io.github.rwx.ui.model.SettingsModel
import io.github.rwx.ui.model.SettingsNavigation
import io.github.rwx.ui.model.SettingsOutcome
import io.github.rwx.ui.settings.GameSettingsRepository
import io.github.rwx.ui.viewmodel.SettingsViewModel
import org.koin.mp.KoinPlatform.getKoin

internal class AppSettings(options: AppOptions) {
    private val koin = getKoin()
    val repository = koin.get<GameSettingsRepository>()
    private val platformBridge = runCatching { koin.get<PlatformBridge>() }.getOrNull()

    init {
        repository.loadInto()
        if (options.colorSchemeId != ColorSchemeRegistry.defaultSchemeId) {
            SettingsModel.selectedColorSchemeId.value = options.colorSchemeId
        }
    }

    fun configure(viewModel: SettingsViewModel, canInteract: () -> Boolean = { true }) {
        viewModel.configure(repository, platformBridge, canInteract)
    }

    fun handle(action: SettingsAction, navigator: AppNavigator, refreshScreen: () -> Unit) {
        when (val outcome = SettingsNavigation.outcomeFor(action)) {
            SettingsOutcome.PreviewChanges -> repository.applyLive()
            SettingsOutcome.ApplyChanges -> {
                repository.saveFrom()
                refreshScreen()
            }

            is SettingsOutcome.Navigate -> {
                repository.saveFrom()
                navigator.popOrReset(outcome.screen)
            }
        }
    }
}
