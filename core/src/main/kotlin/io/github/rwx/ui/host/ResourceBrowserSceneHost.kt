package io.github.rwx.ui.host

import io.github.rwx.i18n.I18n
import io.github.rwx.ui.model.ResourceBrowserAction
import io.github.rwx.ui.model.ResourceBrowserModel
import io.github.rwx.ui.model.ResourceBrowserProvider
import io.github.rwx.ui.model.ResourceBrowserSearchResult
import io.github.rwx.ui.model.ResourceBrowserType

class ResourceBrowserSceneHost(
    private val onAction: (ResourceBrowserAction) -> Unit = {},
) {
    private var browserModel = ResourceBrowserModel()

    fun currentModel(): ResourceBrowserModel = browserModel

    fun setKeyword(keyword: String) {
        browserModel = browserModel.copy(
            keyword = keyword.trim(), nextPage = null, items = emptyList(), statusText = "",
            revision = browserModel.revision + 1,
        )
    }

    fun beginVisit() {
        browserModel = browserModel.copy(revision = browserModel.revision + 1)
    }

    fun setLoading(loading: Boolean, statusText: String = browserModel.statusText) {
        browserModel = browserModel.copy(
            isLoading = loading, statusText = statusText,
            revision = browserModel.revision + 1,
        )
    }

    fun setType(type: ResourceBrowserType) {
        browserModel = browserModel.copy(
            type = type, nextPage = null, items = emptyList(), statusText = "",
            revision = browserModel.revision + 1,
        )
    }

    fun setProvider(provider: ResourceBrowserProvider) {
        browserModel = browserModel.copy(
            provider = provider, nextPage = null, items = emptyList(), statusText = "",
            revision = browserModel.revision + 1,
        )
    }

    fun applySearchResult(result: ResourceBrowserSearchResult) {
        val current = browserModel
        val items = result.page?.let { page ->
            (if (result.append) current.items + page.items else page.items)
                .associateBy { it.type to it.id }.values.toList()
        } ?: current.items
        browserModel = current.copy(
            items = items,
            nextPage = if (result.page == null) current.nextPage else result.page.nextPage,
            isLoading = false,
            statusText = result.errorMessage ?: if (items.isEmpty()) I18n.resourcebrowser.empty() else "",
            revision = current.revision + 1,
        )
    }

    fun dispatch(action: ResourceBrowserAction) = onAction(action)
}
