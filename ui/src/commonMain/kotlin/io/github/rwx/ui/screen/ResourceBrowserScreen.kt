package io.github.rwx.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import io.github.rwx.ui.viewmodel.rememberPageTextField
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.rwx.i18n.I18n
import io.github.rwx.net.ResourceItem
import io.github.rwx.net.ResourceType
import io.github.rwx.ui.Corners
import io.github.rwx.ui.Layout
import io.github.rwx.ui.LocalColorScheme
import io.github.rwx.ui.Spacing
import io.github.rwx.ui.component.itemAppear
import io.github.rwx.ui.component.withStableKeys
import io.github.rwx.ui.model.*
import io.github.rwx.ui.style.Button
import io.github.rwx.ui.style.FilterChip
import io.github.rwx.ui.style.OutlinedButton
import io.github.rwx.ui.style.OutlinedTextField
import io.github.rwx.ui.style.RadioButton
import io.github.rwx.ui.style.TextButton
import io.github.rwx.ui.style.stylePanelShape
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull

private data class ResourcePageRequest(
    val provider: ResourceBrowserProvider,
    val type: ResourceType,
    val keyword: String,
    val page: Int,
    val searchRevision: Long,
)

@Composable
fun ResourceBrowserScreen(
    state: ResourceBrowserModel,
    onAction: (ResourceBrowserAction) -> Unit,
    previewLoader: ResourcePreviewLoader = defaultResourcePreviewLoader,
    menuBackgroundVisible: Boolean = false,
    enableAnimations: Boolean = true,
) {
    val draftState = rememberPageTextField("query", state.keyword)
    val draft = draftState.text.toString()
    var snapshotKeyword by rememberSaveable { mutableStateOf(state.keyword) }
    val listState = rememberLazyListState()
    LaunchedEffect(state.keyword) {
        if (state.keyword != snapshotKeyword) {
            snapshotKeyword = state.keyword
            draftState.setTextAndPlaceCursorAtEnd(state.keyword)
            listState.scrollToItem(0)
        }
    }
    var previousDraft by rememberSaveable { mutableStateOf(draft) }
    LaunchedEffect(draft) {
        if (draft != previousDraft) {
            previousDraft = draft
            listState.scrollToItem(0)
        }
    }
    var snapshotType by rememberSaveable { mutableStateOf(state.type) }
    LaunchedEffect(state.type) {
        if (state.type != snapshotType) {
            snapshotType = state.type
            listState.scrollToItem(0)
        }
    }
    var snapshotProvider by rememberSaveable { mutableStateOf(state.provider) }
    LaunchedEffect(state.provider) {
        if (state.provider != snapshotProvider) {
            snapshotProvider = state.provider
            listState.scrollToItem(0)
        }
    }
    val palette = LocalColorScheme.current.palette
    val submit = { onAction(ResourceBrowserAction.SubmitSearch(draftState.text.toString())) }
    val pullState = rememberPullToRefreshState()
    val triggerRefresh = {
        if (!state.isLoading) onAction(ResourceBrowserAction.Search)
    }
    val currentState by rememberUpdatedState(state)
    val currentOnAction by rememberUpdatedState(onAction)
    LaunchedEffect(listState) {
        snapshotFlow {
            val page = currentState
            val lastIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
            if (!page.isLoading && page.statusText.isBlank() && page.nextPage != null &&
                page.items.isNotEmpty() && lastIndex != null && lastIndex >= page.items.size - 3 &&
                (page.provider == ResourceBrowserProvider.SteamWorkshop || lastIndex >= 5)
            ) ResourcePageRequest(page.provider, page.type, page.keyword, page.nextPage, page.searchRevision) else null
        }.filterNotNull().distinctUntilChanged().collect {
            currentOnAction(ResourceBrowserAction.LoadMore)
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(if (menuBackgroundVisible) Color.Transparent else palette.panelOverlay)) {
        val padding = if (maxHeight < Layout.compactHeightBreakpoint) Spacing.sm else Spacing.xl
        Column(
            Modifier.widthIn(max = 1280.dp).fillMaxSize().align(Alignment.Center).padding(padding),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedButton(onClick = { onAction(ResourceBrowserAction.Back) }, modifier = Modifier.testTag("resource-back")) {
                    Text(I18n.common.back())
                }
                ResourceType.entries.forEach { type ->
                    FilterChip(
                        selected = state.type == type,
                        onClick = { onAction(ResourceBrowserAction.SelectType(type)) },
                        label = { Text(type.label) },
                        modifier = Modifier.testTag("resource-type-${type.name}"),
                    )
                }
                ResourceSourceMenu(state.provider) { onAction(ResourceBrowserAction.SelectSource(it)) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedTextField(
                    state = draftState,
                    label = { Text(I18n.resourcebrowser.searchHint()) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    onKeyboardAction = { submit() },
                    modifier = Modifier.weight(1f).testTag("resource-query"),
                )
                Button(onClick = submit, modifier = Modifier.testTag("resource-search")) { Text(I18n.resourcebrowser.search()) }
                OutlinedButton(
                    onClick = triggerRefresh,
                    enabled = !state.isLoading,
                    modifier = Modifier.testTag("resource-refresh"),
                ) { Text(I18n.resourcebrowser.refresh()) }
            }
            PullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = triggerRefresh,
                state = pullState,
                modifier = Modifier.fillMaxWidth().weight(1f).testTag("resource-pull-refresh"),
            ) {
                if (state.items.isEmpty()) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().testTag("resource-list"),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        contentPadding = PaddingValues(bottom = Spacing.sm),
                    ) {
                        item {
                            Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    state.statusText.ifBlank { if (state.isLoading) I18n.resourcebrowser.loading() else I18n.resourcebrowser.empty() },
                                    color = palette.textSecondary,
                                    modifier = Modifier.testTag("resource-status"),
                                )
                            }
                        }
                    }
                } else {
                    val resourceKeys = remember(state.items) { state.items.withStableKeys { it.id } }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().testTag("resource-list"),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        contentPadding = PaddingValues(bottom = Spacing.sm),
                    ) {
                        itemsIndexed(state.items, key = { index, _ -> resourceKeys[index] }) { index, item ->
                            Box(Modifier.then(if (enableAnimations) Modifier.animateItem() else Modifier).then(Modifier.itemAppear(enableAnimations))) {
                                ResourceCard(index, item, previewLoader, onAction)
                            }
                        }
                    }
                }
            }
            if (state.items.isNotEmpty() && state.statusText.isNotBlank()) {
                Text(state.statusText, color = if (state.isLoading) palette.textSecondary else palette.danger, modifier = Modifier.testTag("resource-status"))
            }
        }
    }
}

@Composable
private fun ResourceSourceMenu(provider: ResourceBrowserProvider, onSelect: (ResourceBrowserProvider) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.testTag("resource-source")) {
            Text(provider.displayName)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ResourceBrowserProvider.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.displayName) },
                    leadingIcon = { RadioButton(selected = option == provider, onClick = null) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                    modifier = Modifier.testTag("resource-source-${option.name}"),
                )
            }
        }
    }
}

@Composable
private fun ResourceCard(
    index: Int,
    item: ResourceItem,
    previewLoader: ResourcePreviewLoader,
    onAction: (ResourceBrowserAction) -> Unit,
) {
    val palette = LocalColorScheme.current.palette
    Column(
        Modifier.fillMaxWidth()
            .background(palette.surfaceSunken, stylePanelShape(RoundedCornerShape(Corners.sm)))
            .border(1.dp, palette.borderSubtle, stylePanelShape(RoundedCornerShape(Corners.sm)))
            .testTag("resource:$index:${item.id}")
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.tight),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            item.imageUrl?.takeIf { it.isNotBlank() }?.let { imageUrl ->
                LibraryPreviewImage(
                    source = imageUrl,
                    revision = 0L,
                    imageTag = "resource-preview",
                    modifier = Modifier.size(84.dp),
                    loader = previewLoader,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(item.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                Text(item.sourceName, color = palette.textSecondary, style = MaterialTheme.typography.bodySmall)
                Text(item.type.label, color = palette.textSecondary, style = MaterialTheme.typography.bodySmall)
                item.author?.takeIf { it.isNotBlank() }?.let { Text(I18n.resourcebrowser.author(it), color = palette.textSecondary, style = MaterialTheme.typography.bodySmall) }
                item.version?.takeIf { it.isNotBlank() }?.let { Text(I18n.resourcebrowser.version(it), color = palette.textSecondary, style = MaterialTheme.typography.bodySmall) }
                item.downloadCount?.let { Text(I18n.resourcebrowser.downloads(it), color = palette.textSecondary, style = MaterialTheme.typography.bodySmall) }
            }
        }
        item.description?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = palette.textSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
        if (!item.bbsUrl.isNullOrBlank() || item.canDownload) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (!item.bbsUrl.isNullOrBlank()) {
                    TextButton(onClick = { onAction(ResourceBrowserAction.OpenLink(item)) }, modifier = Modifier.testTag("resource-open:$index")) {
                        Text(I18n.resourcebrowser.open())
                    }
                }
                if (item.canDownload) {
                    TextButton(onClick = { onAction(ResourceBrowserAction.Download(item)) }, modifier = Modifier.testTag("resource-download:$index")) {
                        Text(I18n.resourcebrowser.download())
                    }
                }
            }
        }
    }
}
