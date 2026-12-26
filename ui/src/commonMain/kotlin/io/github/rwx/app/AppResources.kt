package io.github.rwx.app

import io.github.rwx.i18n.I18n
import io.github.rwx.mod.ModRepository
import io.github.rwx.net.ResourceBrowserRepository
import io.github.rwx.net.ResourceType
import io.github.rwx.session.GameSession
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.data.MapCatalogFactory
import io.github.rwx.ui.model.*
import org.koin.mp.KoinPlatform.getKoin

internal class AppResources(
    private val models: AppModels,
    gameSession: GameSession,
    private val aboutDialog: AboutDialog,
    private val navigator: AppNavigator,
) {
    private val koin = getKoin()
    private val modRepository = koin.get<ModRepository>()
    private val resourceBrowserRepository = koin.get<ResourceBrowserRepository>()
    private val mapCatalogFactory = koin.get<MapCatalogFactory>()

    init {
        models.mods.updateMods(modRepository.listMods())
        models.mods.configure(
            modRepository = modRepository,
            gameSession = gameSession,
            loadingDialogViewModel = models.loadingDialog,
            dialogViewModel = models.dialog,
            onModsReloaded = mapCatalogFactory::invalidateCaches,
        )
        models.resourceBrowser.configure(
            searchResources = resourceBrowserRepository::searchBlocking,
            downloadResource = resourceBrowserRepository::download,
            loadingDialogViewModel = models.loadingDialog,
            dialogViewModel = models.dialog,
            showUnavailableDialog = aboutDialog::showUnavailable,
            onDownloaded = ::onDownloaded,
        )
    }

    private fun onDownloaded(type: ResourceType) {
        when (type) {
            ResourceType.Mod -> {
                models.mods.reloadAvailableAndRefresh()
                // Downloaded mods may supply maps, including entries in built-in catalogs.
                mapCatalogFactory.invalidateCaches()
            }

            ResourceType.Map -> models.levelSelect.updateMaps(LevelSelectMode.CustomMaps)
        }
    }

    fun handle(action: ModsAction) {
        if (action is ModsAction.ConsumeNotice) {
            models.mods.consumeNotice(action.noticeRevision)
            return
        }
        if (navigator.current != PageRoute.Mods) return
        when (val outcome = ModsNavigation.outcomeFor(action)) {
            is ModsOutcome.Navigate -> {
                models.mods.applyChangesAndRefresh()
                navigator.popOrReset(outcome.screen)
            }

            ModsOutcome.ReloadRequested -> models.mods.reloadWithDialog()
            ModsOutcome.ImportRequested -> models.mods.showImportDialog()
            ModsOutcome.DisableAllRequested -> models.mods.disableAllAndRefresh()
            ModsOutcome.ApplyRequested -> {
                models.mods.applyChangesAndRefresh()
                navigator.popOrReset(PageRoute.MainMenu)
            }

            is ModsOutcome.ToggleEnable -> models.mods.toggleEnabledAndRefresh(outcome.modId)
            is ModsOutcome.Delete -> models.mods.deleteAndRefresh(outcome.modId)
            is ModsOutcome.ShowDescription -> models.mods.showDetails(outcome.modId, error = false)
            is ModsOutcome.ShowError -> models.mods.showDetails(outcome.modId, error = true)
            is ModsOutcome.OpenSettings -> models.mods.showSettings(outcome.modId)
            is ModsOutcome.ConsumeNotice -> models.mods.consumeNotice(outcome.noticeRevision)
        }
    }

    fun handle(action: ResourceBrowserAction) {
        if (navigator.current != PageRoute.ResourceBrowser) return
        when (val outcome = ResourceBrowserNavigation.outcomeFor(action)) {
            is ResourceBrowserOutcome.Navigate -> navigator.popOrReset(outcome.screen)
            ResourceBrowserOutcome.SearchRequested -> models.resourceBrowser.requestSearch(append = false)
            is ResourceBrowserOutcome.SearchSubmitted -> models.resourceBrowser.submitSearch(outcome.keyword)
            ResourceBrowserOutcome.LoadMoreRequested -> models.resourceBrowser.requestSearch(append = true)
            is ResourceBrowserOutcome.TypeSelected -> models.resourceBrowser.selectType(outcome.type)
            is ResourceBrowserOutcome.SourceSelected -> models.resourceBrowser.selectSource(outcome.provider)
            is ResourceBrowserOutcome.OpenLink -> {
                val url = outcome.item.bbsUrl
                if (url.isNullOrBlank()) {
                    aboutDialog.showUnavailable(I18n.mainmenu.about.openLinkFailed(url.orEmpty()))
                } else {
                    aboutDialog.openLink(url)
                }
            }

            is ResourceBrowserOutcome.Download -> models.resourceBrowser.download(outcome.item)
        }
    }
}
