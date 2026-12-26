package io.github.rwx.ui.viewmodel

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.network.GameModeType
import com.corrodinggames.rts.gameFramework.network.GameRoomSettings
import io.github.rwx.app.defaultBattleRoomAiPlayerCount
import io.github.rwx.app.toBattleRoomModel
import io.github.rwx.logger
import io.github.rwx.session.*
import io.github.rwx.ui.PageRoute
import io.github.rwx.ui.data.MapCatalogFactory
import io.github.rwx.ui.model.*

class BattleRoomViewModel(private val onAction: (BattleRoomAction) -> Unit = {}) :
    StateViewModel<BattleRoomModel>(
        BattleRoomModel(
            BattleRoomInfo("No map selected", "Battle room"),
            emptyList(),
            emptyList(),
            false,
            isAvailable = false
        )
    ) {
    fun beginRoom() {
        publish(state.value.copy(revision = state.value.revision + 1, chatLines = emptyList()))
        markUnavailable()
    }

    fun markUnavailable() {
        val current = state.value
        publish(
            current.copy(
                info = BattleRoomInfo("No map selected", "Battle room"),
                players = emptyList(),
                isHost = false,
                isAvailable = false,
                mapRevision = current.mapRevision + if (current.isAvailable) 1 else 0
            )
        )
    }

    fun updateRoom(model: BattleRoomModel) {
        val current = state.value
        val mapChanged =
            current.info.mapAssetPath != model.info.mapAssetPath || current.info.mapName != model.info.mapName ||
                    current.info.mapPreviewAssetPath != model.info.mapPreviewAssetPath || !current.isAvailable
        publish(
            model.copy(
                info = model.info.copy(detailLines = model.info.detailLines.toList()),
                players = model.players.toList(), chatLines = model.chatLines.toList(), revision = current.revision,
                mapRevision = current.mapRevision + if (mapChanged) 1 else 0
            )
        )
    }

    fun appendChat(line: MultiplayerChatSnapshot) {
        publish(state.value.copy(chatLines = state.value.chatLines + line))
    }

    fun dispatch(action: BattleRoomAction, requestRevision: Long = state.value.revision) {
        if (!cleared) state.value.resolveAction(requestRevision, action)?.let(onAction)
    }

    private lateinit var gameSession: GameSession
    private lateinit var mapCatalogFactory: MapCatalogFactory
    private var showUnavailableDialog: (String) -> Unit = {}
    private var onRoomClosed: () -> Unit = {}

    fun configure(
        gameSession: GameSession, mapCatalogFactory: MapCatalogFactory, initialMode: LevelSelectMode,
        showUnavailableDialog: (String) -> Unit, onRoomClosed: () -> Unit = {}
    ) {
        this.gameSession = gameSession
        this.mapCatalogFactory = mapCatalogFactory
        selectedMode = initialMode
        this.showUnavailableDialog = showUnavailableDialog
        this.onRoomClosed = onRoomClosed
    }


    var selectedMode: LevelSelectMode = LevelSelectMode.Skirmish
    var selectedMap: MapEntry? = null
        private set
    var isSelectingMapForBattleRoom: Boolean = false
    private var returnScreen: PageRoute = PageRoute.LevelSelect
    private val chatLines = mutableListOf<MultiplayerChatSnapshot>()
    private var roomOpen = false
    private var previewMapPath: String? = null
    private var cachedPreview: String? = null

    private fun openRoom() {
        roomOpen = true
        isSelectingMapForBattleRoom = false
        chatLines.clear()
        previewMapPath = null
        cachedPreview = null
        beginRoom()
    }

    /** Recheck authority against the live session before the router executes a UI action. */
    fun resolveCurrentAction(action: BattleRoomAction): BattleRoomAction? {
        if (action == BattleRoomAction.Back) return action
        updateFromNetwork(refreshNetworkStatus = false)
        val state = state.value
        return state.resolveAction(state.revision, action)
    }

    fun selectedOrDefaultMap(): MapEntry? =
        selectedMap ?: selectDefaultMap()

    fun selectDefaultMap(): MapEntry? {
        selectedMap?.let { return it }
        return runCatching {
            mapCatalogFactory.create(LevelSelectMode.Skirmish).items().firstOrNull()
        }.onFailure { error ->
            logger.warn(error) { "Unable to select default RW map for ${selectedMode.label}" }
        }.getOrNull()?.also { map ->
            selectedMap = map
            logger.info { "Selected default RW map: ${map.mapAssetPath}" }
        }
    }

    fun currentSnapshot(refreshNetworkStatus: Boolean = true): BattleRoomSnapshot? =
        gameSession.currentBattleRoom(refreshNetworkStatus)

    fun prepareForMap(
        map: MapEntry,
        sandbox: Boolean = false,
        returnScreen: PageRoute = PageRoute.LevelSelect,
    ) {
        openRoom()
        selectedMap = map
        this.returnScreen = returnScreen
        val newConfig = BattleRoomLaunchConfig(
            sandbox = sandbox,
            aiPlayerCount = if (map.isScriptedScenario) 7 else defaultBattleRoomAiPlayerCount(map.playerCount),
            room = BattleRoomCoreConfig(
                mapPath = map.mapAssetPath,
                options = GameRoomSettings(),
            ),
            useMapRules = map.isScriptedScenario,
        )
        newConfig.room.options.apply {
            aiDifficulty = GameEngine.getInstance()?.settingsEngine?.aiDifficulty ?: 1
            if (map.isSavedGame) gameModeType = GameModeType.savedGame
            if (map.isScriptedScenario) {
                fogMode = -1
                revealedMap = false
            }
            if (sandbox) {
                fogMode = 0
                revealedMap = true
            }
        }
        if (prepareLocalSinglePlayerRoom(newConfig)) {
            return
        }
        roomOpen = false
        showUnavailableDialog("Unable to prepare battle room")
    }

    fun prepareSandboxGame(): Boolean {
        val map = selectSandboxMap() ?: selectDefaultMap()
        if (map == null) {
            showUnavailableDialog("No sandbox map is available")
            return false
        }
        selectedMode = LevelSelectMode.Skirmish
        prepareForMap(
            map = map,
            sandbox = true,
            returnScreen = PageRoute.MainMenu,
        )
        return true
    }

    fun closeRoom(): PageRoute {
        isSelectingMapForBattleRoom = false
        roomOpen = false
        chatLines.clear()
        previewMapPath = null
        cachedPreview = null
        beginRoom()
        onRoomClosed()
        gameSession.leaveBattleRoom()
        return returnScreen
    }

    fun selectBattleRoomMap(map: MapEntry) {
        selectedMap = map
        runCatching {
            check(gameSession.setBattleRoomMap(map.mapAssetPath, gameModeTypeFor(map), map.isScriptedScenario)) {
                "Game session rejected map change"
            }
        }.onFailure { error ->
            logger.warn(error) { "Unable to set battle room map" }
            showUnavailableDialog("Unable to set map: ${error.message ?: error.javaClass.simpleName}")
        }
        updateFromNetwork()
        isSelectingMapForBattleRoom = false
    }

    fun prepareHostRoom(map: MapEntry) {
        openRoom()
        returnScreen = PageRoute.Multiplayer
        selectedMap = map
    }

    fun markJoinedRoomStarted() {
        openRoom()
        returnScreen = PageRoute.Multiplayer
    }

    fun updateConnectedRoom(snapshot: BattleRoomSnapshot?): Boolean {
        if (!roomOpen) return false
        if (snapshot != null) publishRoom(snapshot) else updateFromNetwork()
        return state.value.isAvailable
    }

    fun isMultiplayerRoom(): Boolean =
        runCatching { currentSnapshot(refreshNetworkStatus = false)?.isNetworkMultiplayer }
            .getOrNull() ?: (returnScreen == PageRoute.Multiplayer)

    fun allowedMapSelectModes(): List<LevelSelectMode> =
        if (isMultiplayerRoom()) MULTIPLAYER_MAP_MODES else LevelSelectMode.entries

    fun openMapSelect(): LevelSelectMode {
        if (isMultiplayerRoom() && selectedMode !in MULTIPLAYER_MAP_MODES) {
            selectedMode = LevelSelectMode.Skirmish
        }
        isSelectingMapForBattleRoom = true
        return selectedMode
    }

    fun returnToRoom() {
        val snapshot = currentSnapshot()
        if (!roomOpen) {
            openRoom()
            returnScreen = if (snapshot?.isNetworkMultiplayer == true) PageRoute.Multiplayer else PageRoute.LevelSelect
        }
        if (snapshot == null) markUnavailable() else publishRoom(snapshot)
    }

    fun updateFromNetwork(refreshNetworkStatus: Boolean = true) {
        if (!roomOpen) return
        val snapshot = currentSnapshot(refreshNetworkStatus)
        if (snapshot == null) {
            markUnavailable()
        } else {
            publishRoom(snapshot)
        }
    }

    private fun publishRoom(snapshot: BattleRoomSnapshot) {
        if (!roomOpen) return
        updateRoom(snapshot.toBattleRoomModel(previewFor(snapshot), chatLines))
    }

    private fun previewFor(snapshot: BattleRoomSnapshot): String? {
        val path = snapshot.room.mapPath
        if (snapshot.room.isSavedGame || path.isBlank()) return null
        selectedMap?.takeIf { it.mapAssetPath == path }?.previewAssetPath?.let { return it }
        // A remote map/preview may arrive after the first room snapshot. Cache successful
        // lookups, but keep retrying a missing preview on the existing network refresh cadence.
        if (previewMapPath != path || cachedPreview == null) {
            previewMapPath = path
            cachedPreview = runCatching {
                mapCatalogFactory.create(selectedMode).mapEntry(path).previewAssetPath
            }.getOrNull()
        }
        return cachedPreview
    }

    fun appendChat(text: String, teamColorIndex: Int = -1) {
        if (!roomOpen) return
        val line = MultiplayerChatSnapshot(text, teamColorIndex)
        chatLines += line
        appendChat(line)
    }

    private fun prepareLocalSinglePlayerRoom(config: BattleRoomLaunchConfig): Boolean {
        if (!gameSession.enterLocalBattleRoomLive(config)) {
            return false
        }
        gameSession.currentBattleRoom()?.let(::publishRoom)
        return true
    }

    private fun selectSandboxMap(): MapEntry? =
        runCatching {
            mapCatalogFactory.create(LevelSelectMode.Skirmish).items()
                .firstOrNull { it.fileName.contains("Crossing Large", ignoreCase = true) }
                ?: mapCatalogFactory.create(LevelSelectMode.Skirmish).items().firstOrNull()
        }.onFailure { error ->
            logger.warn(error) { "Unable to select sandbox map" }
        }.getOrNull()

    companion object {
        val MULTIPLAYER_MAP_MODES: List<LevelSelectMode> =
            listOf(LevelSelectMode.Skirmish, LevelSelectMode.CustomMaps, LevelSelectMode.SavedGames)

        fun gameModeTypeFor(map: MapEntry): GameModeType = when (map.type) {
            LevelSelectMode.SavedGames -> GameModeType.savedGame
            LevelSelectMode.CustomMaps -> GameModeType.customMap
            else -> GameModeType.skirmishMap
        }
    }

}
