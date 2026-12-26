package io.github.rwx.app

import io.github.rwx.PlatformBridge
import io.github.rwx.ui.AppFlowState
import io.github.rwx.ui.AppNavigator
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.data.MapCatalogFactory
import io.github.rwx.ui.model.*
import io.github.rwx.ui.viewmodel.BattleRoomJoinViewModel
import io.github.rwx.ui.viewmodel.P2PJoinPreparationViewModel
import org.koin.mp.KoinPlatform.getKoin


internal class AppMultiplayer(
    private val models: AppModels,
    private val navigator: AppNavigator,
    private val game: AppGame,
    private val aboutDialog: AboutDialog,
    options: AppOptions,
) {
    private var nextBattleRoomNetworkPollMillis = 0L
    private val koin = getKoin()
    private val gameSession = game.gameSession
    private val mapCatalogFactory = koin.get<MapCatalogFactory>()
    private val platformBridge = runCatching { koin.get<PlatformBridge>() }.getOrNull()
    val joining: BattleRoomJoinViewModel = models.owner.get(BattleRoomJoinViewModel::class) {
        BattleRoomJoinViewModel(
            gameSession = gameSession,
            loadingDialogViewModel = models.loadingDialog,
            onStarted = models.battleRoom::markJoinedRoomStarted,
            onConnected = { snapshot ->
                if (models.battleRoom.updateConnectedRoom(snapshot)) navigator.push(PageRoute.BattleRoom)
            },
            onFailed = ::onJoinFailed,
        )
    }
    val preparation: P2PJoinPreparationViewModel = models.owner.get(P2PJoinPreparationViewModel::class) {
        P2PJoinPreparationViewModel(
            game = gameSession,
            storage = { platformBridge?.storage ?: error("Platform storage is unavailable") },
            joining = joining,
            loading = models.loadingDialog,
            dialogs = models.dialog,
            showError = aboutDialog::showUnavailable,
        )
    }
    val connection = MultiplayerConnectionController(
        gameSession = gameSession,
        battleRoomJoinViewModel = joining,
        p2pPreparation = preparation,
        dialogViewModel = models.dialog,
        multiplayerViewModel = models.multiplayer,
        selectHostMap = models.battleRoom::selectedOrDefaultMap,
        onHostPreparing = models.battleRoom::prepareHostRoom,
        updateBattleRoomFromNetwork = models.battleRoom::updateFromNetwork,
        openBattleRoom = { navigator.push(PageRoute.BattleRoom) },
        showUnavailableDialog = aboutDialog::showUnavailable,
    )
    val admin = BattleRoomAdminController(
        currentRoomRevision = { models.battleRoom.state.value.revision },
        gameSession = gameSession,
        dialogViewModel = models.dialog,
        updateBattleRoomFromNetwork = models.battleRoom::updateFromNetwork,
        showUnavailableDialog = aboutDialog::showUnavailable,
    )
    val launcher = BattleRoomLauncher(
        gameSession = gameSession,
        viewport = game.viewport,
        currentState = { navigator.snapshot },
        enterRwGame = game.launcher::enterRwGame,
        clearPendingStartState = game.startMonitor::clear,
        setPendingStartState = game.startMonitor::set,
        showGame = { navigator.enterGame() },
        showUnavailableDialog = aboutDialog::showUnavailable,
    )

    init {
        joining.onSettled = preparation::onGameJoinFinished
        models.battleRoom.configure(
            gameSession = gameSession,
            mapCatalogFactory = mapCatalogFactory,
            initialMode = options.levelSelectMode ?: LevelSelectMode.Skirmish,
            showUnavailableDialog = aboutDialog::showUnavailable,
            onRoomClosed = preparation::onRoomClosed,
        )
        connection.refreshLastJoinState()
    }

    fun pollNetwork(isRenderLoopFrame: Boolean, nowMillis: Long = System.currentTimeMillis()) {
        if (!shouldPollConnectedBattleRoomNetwork(
                isRenderLoopFrame,
                navigator.snapshot,
                nowMillis,
                nextBattleRoomNetworkPollMillis,
            )
        ) return
        nextBattleRoomNetworkPollMillis = nowMillis + BATTLE_ROOM_NETWORK_POLL_INTERVAL_MILLIS
        models.battleRoom.updateFromNetwork(refreshNetworkStatus = false)
    }

    private fun onJoinFailed(message: String) {
        if (!preparation.recordJoinError(message)) aboutDialog.showUnavailable(message)
    }

    fun onRoomClosed(reason: String?, message: String?) {
        joining.handleBattleRoomClosed()
        launcher.clearPendingGameStart()
        val showingRoom = isBattleRoomOwnedScreen(navigator.snapshot, models.battleRoom.isSelectingMapForBattleRoom)
        val returnScreen = models.battleRoom.closeRoom()
        if (showingRoom && !navigator.popTo(returnScreen)) navigator.resetTo(returnScreen)
        val text = listOfNotNull(reason, message).joinToString("\n").ifBlank { null }
        text?.let(aboutDialog::showUnavailable)
    }

    fun handle(action: BattleRoomAction) {
        if (navigator.current != PageRoute.BattleRoom) {
            return
        }
        val allowedAction = models.battleRoom.resolveCurrentAction(action) ?: return
        when (val outcome = BattleRoomNavigation.outcomeFor(allowedAction)) {
            BattleRoomOutcome.InviteSteamFriends -> admin.inviteSteamFriends()
            BattleRoomOutcome.Close -> {
                game.startMonitor.clear()
                val returnScreen = models.battleRoom.closeRoom()
                if (!navigator.popTo(returnScreen)) navigator.resetTo(returnScreen)
            }

            BattleRoomOutcome.StartGame -> launcher.startBattleRoomGame()
            is BattleRoomOutcome.SendChat -> admin.sendBattleRoomChatMessage(outcome.message)
            BattleRoomOutcome.AddAI -> admin.addAiToBattleRoom()
            BattleRoomOutcome.OpenGameOptions -> admin.showBattleRoomOptionsDialog()
            BattleRoomOutcome.OpenMapSelect -> {
                val mode = models.battleRoom.openMapSelect()
                models.levelSelect.updateMaps(mode, models.battleRoom.allowedMapSelectModes())
                navigator.push(PageRoute.LevelSelect)
            }

            is BattleRoomOutcome.OpenPlayerConfig -> admin.showPlayerConfigDialog(outcome.playerId)
            is BattleRoomOutcome.OpenPlayersConfig -> admin.showPlayersConfigDialog(
                outcome.playerIds,
                outcome.operation
            )
        }
    }

    fun handle(action: MultiplayerAction) {
        when (val outcome = MultiplayerNavigation.outcomeFor(action)) {
            is MultiplayerOutcome.Navigate -> navigator.popOrReset(outcome.screen)
            MultiplayerOutcome.RefreshRequested -> models.multiplayer.requestRefresh()
            is MultiplayerOutcome.SwitchLobby -> models.multiplayer.switchLobby(outcome.lobbyKind)
            MultiplayerOutcome.HostGameRequested -> connection.hostMultiplayerGame()
            MultiplayerOutcome.JoinDirectRequested -> connection.showJoinDirectDialog()
            is MultiplayerOutcome.JoinDirectWithAddressRequested ->
                connection.joinDirectWithAddress(outcome.address)

            MultiplayerOutcome.JoinLastGameRequested -> connection.joinLastGame()
            MultiplayerOutcome.ConfigurePlayerNameRequested -> connection.showPlayerNameDialog()
            is MultiplayerOutcome.JoinRoom -> connection.showJoinRoomDialog(outcome.roomId)
        }
    }

}

private const val BATTLE_ROOM_NETWORK_POLL_INTERVAL_MILLIS = 500L

internal fun shouldPollConnectedBattleRoomNetwork(
    isRenderLoopFrame: Boolean,
    state: AppFlowState,
    nowMillis: Long,
    nextPollMillis: Long,
): Boolean =
    isRenderLoopFrame &&
            state.page == PageRoute.BattleRoom &&
            nowMillis >= nextPollMillis
