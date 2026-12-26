package io.github.rwx.ui.model

import io.github.rwx.i18n.I18n
import io.github.rwx.net.ResourceItem
import io.github.rwx.net.ResourcePage
import io.github.rwx.net.ResourceSource
import io.github.rwx.net.ResourceType
import io.github.rwx.ui.PageRoute

val ResourceType.label: String
    get() = when (this) {
        ResourceType.Mod -> I18n.resourcebrowser.typeMod()
        ResourceType.Map -> I18n.resourcebrowser.typeMap()
    }

val ResourceSource.displayName: String
    get() = when (this) {
        ResourceSource.RtsBoxSearch -> I18n.resourcebrowser.sourceSearch()
        ResourceSource.RtsBoxWeeklyDownloads -> I18n.resourcebrowser.sourceWeekly()
        ResourceSource.SteamWorkshop -> I18n.resourcebrowser.sourceSteamWorkshop()
    }

enum class ResourceBrowserProvider {
    RtsBox,
    SteamWorkshop;

    val displayName: String
        get() = when (this) {
            RtsBox -> I18n.resourcebrowser.sourceRtsBox()
            SteamWorkshop -> I18n.resourcebrowser.sourceSteamWorkshop()
        }
}

data class ResourceBrowserModel(
    val items: List<ResourceItem> = emptyList(),
    val type: ResourceType = ResourceType.Mod,
    val keyword: String = "",
    val nextPage: Int? = null,
    val isLoading: Boolean = false,
    val statusText: String = "",
    val revision: Long = 0,
    val provider: ResourceBrowserProvider = ResourceBrowserProvider.RtsBox,
    val searchRevision: Long = 0L,
) {
    val source: ResourceSource
        get() = when (provider) {
            ResourceBrowserProvider.RtsBox -> resourceBrowserSourceForFilter(keyword)
            ResourceBrowserProvider.SteamWorkshop -> ResourceSource.SteamWorkshop
        }

    internal fun resolveAction(requestRevision: Long, action: ResourceBrowserAction): ResourceBrowserAction? {
        if (action is ResourceBrowserAction.Back || action is ResourceBrowserAction.SubmitSearch ||
            action is ResourceBrowserAction.SelectType || action is ResourceBrowserAction.SelectSource) return action
        if (requestRevision != revision) return null
        return when (action) {
            ResourceBrowserAction.LoadMore -> action.takeIf { !isLoading && nextPage != null }
            is ResourceBrowserAction.OpenLink -> items.singleOrNull { it.id == action.item.id && it.id.isNotBlank() }
                ?.takeIf { it == action.item && !it.bbsUrl.isNullOrBlank() }?.let(ResourceBrowserAction::OpenLink)
            is ResourceBrowserAction.Download -> items.singleOrNull { it.id == action.item.id && it.id.isNotBlank() }
                ?.takeIf { it == action.item && it.canDownload }?.let(ResourceBrowserAction::Download)
            else -> action
        }
    }
}

internal fun resourceBrowserSourceForFilter(filter: String): ResourceSource =
    if (filter.isBlank()) ResourceSource.RtsBoxWeeklyDownloads else ResourceSource.RtsBoxSearch

sealed interface ResourceBrowserAction {
    data object Back : ResourceBrowserAction
    data object Search : ResourceBrowserAction
    data class SubmitSearch(val keyword: String) : ResourceBrowserAction
    data object LoadMore : ResourceBrowserAction
    data class SelectType(val type: ResourceType) : ResourceBrowserAction
    data class SelectSource(val provider: ResourceBrowserProvider) : ResourceBrowserAction
    data class OpenLink(val item: ResourceItem) : ResourceBrowserAction
    data class Download(val item: ResourceItem) : ResourceBrowserAction
}

sealed interface ResourceBrowserOutcome {
    data class Navigate(val screen: PageRoute) : ResourceBrowserOutcome
    data object SearchRequested : ResourceBrowserOutcome
    data class SearchSubmitted(val keyword: String) : ResourceBrowserOutcome
    data object LoadMoreRequested : ResourceBrowserOutcome
    data class TypeSelected(val type: ResourceType) : ResourceBrowserOutcome
    data class SourceSelected(val provider: ResourceBrowserProvider) : ResourceBrowserOutcome
    data class OpenLink(val item: ResourceItem) : ResourceBrowserOutcome
    data class Download(val item: ResourceItem) : ResourceBrowserOutcome
}

object ResourceBrowserNavigation {
    fun outcomeFor(action: ResourceBrowserAction): ResourceBrowserOutcome = when (action) {
        ResourceBrowserAction.Back -> ResourceBrowserOutcome.Navigate(PageRoute.MainMenu)
        ResourceBrowserAction.Search -> ResourceBrowserOutcome.SearchRequested
        is ResourceBrowserAction.SubmitSearch -> ResourceBrowserOutcome.SearchSubmitted(action.keyword)
        ResourceBrowserAction.LoadMore -> ResourceBrowserOutcome.LoadMoreRequested
        is ResourceBrowserAction.SelectType -> ResourceBrowserOutcome.TypeSelected(action.type)
        is ResourceBrowserAction.SelectSource -> ResourceBrowserOutcome.SourceSelected(action.provider)
        is ResourceBrowserAction.OpenLink -> ResourceBrowserOutcome.OpenLink(action.item)
        is ResourceBrowserAction.Download -> ResourceBrowserOutcome.Download(action.item)
    }
}

data class ResourceBrowserSearchResult(
    val requestId: Int,
    val append: Boolean,
    val page: ResourcePage? = null,
    val errorMessage: String? = null,
)

internal fun resourceBrowserColumnCount(isAndroidPlatform: Boolean): Int =
    if (isAndroidPlatform) 2 else 1
