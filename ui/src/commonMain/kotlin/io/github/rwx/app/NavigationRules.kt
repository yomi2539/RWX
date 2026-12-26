package io.github.rwx.app

import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.PageRoute

internal fun shouldStartLiveBattleRoomInPlace(
    hasLaunchConfig: Boolean,
    isHost: Boolean,
    isNetworkMultiplayer: Boolean,
    isBattleRoomLive: Boolean,
): Boolean = !hasLaunchConfig && isHost && (isNetworkMultiplayer || isBattleRoomLive)

/** A server disconnect also leaves its map picker without redirecting unrelated pages. */
internal fun isBattleRoomOwnedScreen(state: AppFlowState, selectingRoomMap: Boolean): Boolean =
    state is AppFlowState.Pages && (state.page == PageRoute.BattleRoom ||
            (state.page == PageRoute.LevelSelect && selectingRoomMap))

internal fun AppNavigator.popOrReset(fallback: PageRoute) {
    if (!pop()) resetTo(fallback)
}
