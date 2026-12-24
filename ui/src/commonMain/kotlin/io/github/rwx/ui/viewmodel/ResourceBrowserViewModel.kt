package io.github.rwx.ui.viewmodel

import androidx.lifecycle.viewModelScope
import io.github.rwx.i18n.I18n
import io.github.rwx.net.ResourceItem
import io.github.rwx.net.ResourcePage
import io.github.rwx.net.ResourceSource
import io.github.rwx.net.ResourceType
import io.github.rwx.ui.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.atomic.AtomicReference

class ResourceBrowserViewModel(
    private val onAction: (ResourceBrowserAction) -> Unit = {},
) : StateViewModel<ResourceBrowserModel>(ResourceBrowserModel()) {
    private var browserModel: ResourceBrowserModel
        get() = state.value
        set(value) {
            publish(value)
        }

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

    fun setType(type: ResourceType) {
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
                .associateBy { (val id, val type) -> type to id }.values.toList()
        } ?: current.items
        browserModel = current.copy(
            items = items,
            nextPage = if (result.page == null) current.nextPage else result.page.nextPage,
            isLoading = false,
            statusText = result.errorMessage ?: if (items.isEmpty()) I18n.resourcebrowser.empty() else "",
            revision = current.revision + 1,
        )
    }

    fun dispatch(action: ResourceBrowserAction, revision: Long = state.value.revision) {
        if (!cleared) state.value.resolveAction(revision, action)?.let(onAction)
    }

    private lateinit var searchResources: (ResourceSource, ResourceType, Int, String) -> Result<ResourcePage>
    private lateinit var downloadResource: suspend (ResourceItem, (Float) -> Unit) -> Result<File>
    private lateinit var loadingDialogViewModel: LoadingDialogViewModel
    private lateinit var dialogViewModel: DialogViewModel
    private var showUnavailableDialog: (String) -> Unit = {}
    private var onDownloaded: (ResourceType) -> Unit = {}
    private var launchSearch: (() -> Unit) -> Unit = { work -> viewModelScope.launch(Dispatchers.IO) { work() } }

    fun configure(
        searchResources: (ResourceSource, ResourceType, Int, String) -> Result<ResourcePage>,
        downloadResource: suspend (ResourceItem, (Float) -> Unit) -> Result<File>,
        loadingDialogViewModel: LoadingDialogViewModel,
        dialogViewModel: DialogViewModel,
        showUnavailableDialog: (String) -> Unit,
        onDownloaded: (ResourceType) -> Unit,
        launchSearch: ((() -> Unit) -> Unit)? = null
    ) {
        this.searchResources = searchResources
        this.downloadResource = downloadResource
        this.loadingDialogViewModel = loadingDialogViewModel
        this.dialogViewModel = dialogViewModel
        this.showUnavailableDialog = showUnavailableDialog
        this.onDownloaded = onDownloaded
        if (launchSearch != null) this.launchSearch = launchSearch
    }

    override fun dispose() {
        requestId++; searchState.set(null); downloadState.set(null)
    }


    private var requestId = 0
    private val searchState = AtomicReference<SearchObservation?>(null)
    private val downloadState = AtomicReference<DownloadObservation?>(null)
    private var downloadRequestId = 0L
    private var loadingHandle: LoadingDialogHandle? = null

    fun submitSearch(keyword: String) {
        setKeyword(keyword)
        requestSearch()
    }

    fun requestSearch(append: Boolean = false) {
        if (cleared) return
        val state = state.value
        if (append && state.isLoading) return
        val page = if (append) state.nextPage ?: return else 1
        val nextRequestId = ++requestId
        searchState.set(SearchObservation(nextRequestId))
        browserModel = state.copy(
            isLoading = true,
            statusText = I18n.resourcebrowser.loading(),
            revision = state.revision + 1,
            searchRevision = state.searchRevision + if (append) 0 else 1,
        )
        launchSearch {
            val result = searchResources(state.source, state.type, page, state.keyword)
            val completed = result.fold(
                onSuccess = { searchPage ->
                    ResourceBrowserSearchResult(
                        requestId = nextRequestId,
                        append = append,
                        page = searchPage,
                    )
                },
                onFailure = { error ->
                    ResourceBrowserSearchResult(
                        requestId = nextRequestId,
                        append = append,
                        errorMessage = I18n.resourcebrowser.failed(error.message ?: error.javaClass.simpleName),
                    )
                },
            )
            searchState.updateAndGet { current ->
                if (current?.id == nextRequestId) current.copy(result = completed) else current
            }
            viewModelScope.launch { handleSearchCompleted() }
        }
    }

    fun selectType(type: ResourceType) {
        if (state.value.type == type) return
        setType(type)
        requestSearch(append = false)
    }

    fun selectSource(provider: ResourceBrowserProvider) {
        if (state.value.provider == provider) return
        setProvider(provider)
        requestSearch()
    }


    fun requestInitialSearchIfEmpty() {
        (val items, val isLoading) = state.value
        if (items.isEmpty() && !isLoading) {
            requestSearch(append = false)
        }
    }

    fun handleSearchCompleted() {
        if (cleared) return
        val result = searchState.getAndUpdate { if (it?.result != null) null else it }?.result ?: return
        if (result.requestId == requestId) {
            applySearchResult(result)
        }
    }

    fun leaveScreen() {
        if (!state.value.isLoading) return
        requestId++
        searchState.set(null)
        setLoading(false, "")
    }

    fun download(item: ResourceItem) {
        if (cleared) return
        if (downloadState.get() != null) return
        if (!item.canDownload) {
            showUnavailableDialog(I18n.resourcebrowser.missingDownloadUrl())
            return
        }

        val id = ++downloadRequestId
        downloadState.set(DownloadObservation(id))
        val job = viewModelScope.launch(Dispatchers.IO) {
            if (downloadState.get()?.id != id) return@launch
            val result = downloadResource(item) { progress ->
                if (progress >= 0.0f) {
                    downloadState.updateAndGet { current -> if (current?.id == id) current.copy(progress = progress) else current }
                    viewModelScope.launch { handleDownloadProgress() }
                }
            }
            downloadState.updateAndGet { current ->
                if (current?.id == id) current.copy(result = ResourceBrowserDownloadResult(item, result)) else current
            }
            viewModelScope.launch { handleDownloadCompleted() }
        }
        loadingHandle = loadingDialogViewModel.showProgress(
            title = I18n.resourcebrowser.downloading(),
            message = item.title,
            progress = 0.01f,
        ) {
            if (downloadState.get()?.id == id) {
                downloadState.set(null)
                hideLoading()
                job.cancel()
            }
        }
    }

    private fun hideLoading() {
        val handle = loadingHandle
        loadingHandle = null
        handle?.let(loadingDialogViewModel::hide)
    }

    fun handleDownloadProgress() {
        if (cleared) return
        val progress = downloadState.getAndUpdate { it?.copy(progress = null) }?.progress ?: return
        loadingHandle?.let { loadingDialogViewModel.updateProgress(I18n.resourcebrowser.downloading(), progress, it) }
    }

    fun handleDownloadCompleted() {
        if (cleared) return
        (val item, val file) = downloadState.getAndUpdate { if (it?.result != null) null else it }?.result ?: return
        hideLoading()
        file.fold(onSuccess = { file ->
            val mapPack = item.type == ResourceType.Map && item.workshopAssetId != null &&
                    file.extension.equals("rwmod", ignoreCase = true)
            onDownloaded(if (mapPack) ResourceType.Mod else item.type)
            dialogViewModel.show(
                Dialog(
                    title = I18n.resourcebrowser.downloadDone(),
                    message = if (mapPack) I18n.resourcebrowser.downloadMapPackMessage() else I18n.resourcebrowser.downloadDoneMessage(),
                    buttons = listOf(DialogButton(I18n.common.ok())),
                ),
            )
        }, onFailure = { error ->
            showUnavailableDialog(
                I18n.resourcebrowser.downloadFailed(error.message ?: error.javaClass.simpleName)
            )
        })
    }

}


private data class SearchObservation(
    val id: Int,
    val result: ResourceBrowserSearchResult? = null,
)

private data class ResourceBrowserDownloadResult(
    val item: ResourceItem,
    val file: Result<File>,
)

private data class DownloadObservation(
    val id: Long,
    val progress: Float? = null,
    val result: ResourceBrowserDownloadResult? = null,
)
