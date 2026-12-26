package io.github.rwx.app

import io.github.rwx.ui.AppFlowState

internal data class DialogUiOwner(val entryId: Long?, val scene: Scene, val roomRevision: Long? = null, val isHost: Boolean? = null) {
    enum class Scene { Loading, Page, Game, ModWindow }
    companion object {
        fun from(flow: AppFlowState, roomRevision: Long?, isHost: Boolean?): DialogUiOwner = DialogUiOwner(
            flow.navigation.current.id.takeIf { flow.page != null },
            when (flow) {
                is AppFlowState.Loading -> Scene.Loading
                is AppFlowState.Pages -> Scene.Page
                is AppFlowState.Playing -> Scene.Game
                is AppFlowState.ModWindow -> Scene.ModWindow
            }, roomRevision, isHost,
        )
    }
}

/** Bind presented dialogs to their page; automatic startup navigation may transfer their owner. */
internal class DialogUiOwnership {
    private var presented: Pair<Long, DialogUiOwner>? = null

    fun canDispatch(revision: Long, owner: DialogUiOwner): Boolean = presented == (revision to owner)

    fun shouldDismiss(revision: Long, owner: DialogUiOwner): Boolean =
        presented?.first == revision && presented?.second != owner &&
            presented?.second?.scene != DialogUiOwner.Scene.Loading

    fun publish(revision: Long?, owner: DialogUiOwner, composeVisible: Boolean) {
        if (presented?.first != revision) presented = null
        // Preserve an existing binding while a loading dialog/snackbar temporarily owns input.
        if (revision != null && composeVisible) presented = revision to owner
    }
}
