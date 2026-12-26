package io.github.rwx.session

import com.corrodinggames.rts.game.PlayerTeam
import com.corrodinggames.rts.game.AtmosphereGameLogic
import com.corrodinggames.rts.game.map.TileMap
import com.corrodinggames.rts.game.units.BaseUnit
import com.corrodinggames.rts.gameFramework.*
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine
import com.corrodinggames.rts.gameFramework.network.*
import com.corrodinggames.rts.gameFramework.network.ChatMessage
import io.github.rwx.applyBattleRoomPlayerConfig
import io.github.rwx.battleRoomPlayerDisplayName
import io.github.rwx.battleRoomPlayerPingLabel
import io.github.rwx.geometry.Point
import io.github.rwx.geometry.Viewport
import io.github.rwx.logger
import io.github.rwx.map.MapMetadata
import io.github.rwx.net.SessionNetworkCallbacks
import com.corrodinggames.rts.gameFramework.steam.DisabledSteamEngine
import io.github.rwx.steam.SteamLobbyConnection
import io.github.rwx.platform.CoreGameView
import io.github.rwx.render.RenderBackend
import java.util.concurrent.atomic.AtomicReference

data class RunningMultiplayerExitInfo(
    val isHost: Boolean,
)

internal fun battleRoomPlayerTeams(): List<PlayerTeam> = PlayerTeam.getSortedTeams(true)

abstract class GameSession {
    init {
        if (GameEngine.getInstance() == null) {
            GameEngine.gameEngineFactory = AtmosphereGameLogic.Factory
        }
    }

    protected val gameLock = Any()
    private val engineStartLock = Any()
    val inGameMenuController = GameMenuController()
    private val menuWorldSnapshot = MenuWorldSnapshot()

    val isMenuWorldSnapshotVisible: Boolean get() = menuWorldSnapshot.visible

    fun setMenuWorldSnapshotVisible(visible: Boolean) {
        if (visible && !menuWorldSnapshot.visible) clearInputState()
        menuWorldSnapshot.setVisible(visible)
    }

    fun clearMenuWorldSnapshot() = menuWorldSnapshot.clear()

    /** Called with the backend's frame bound; multiplayer can keep ticking behind the fixed image. */
    fun renderMenuWorldSnapshot(
        engine: GameEngine,
        graphics: GraphicsEngine,
        width: Int,
        height: Int,
        deltaMillis: Int,
    ): Boolean {
        if (!menuWorldSnapshot.render(engine, graphics, width, height)) return false
        if (engine.isNetworkGameActive() && engine.networkEngine?.gameHasBeenStarted == true) {
            val previousSkipDraw = engine.shouldSkipNextDraw
            engine.shouldSkipNextDraw = true
            try {
                engine.gameLoop(deltaMillis * 0.060000002f, deltaMillis)
            } finally {
                engine.shouldSkipNextDraw = previousSkipDraw
            }
        }
        return true
    }

    protected abstract val renderBackend: RenderBackend
    protected open val defaultPreloadViewport: Viewport = Viewport(1280, 720)

    open val inputCoordinateScale: Float = 1f

    @Volatile
    protected var gameEngine: GameEngine? = null

    private val loadStateRef = AtomicReference(SessionLoadState())

    /** Consistent snapshot of the session's pending-request / load-progress state. */
    val loadState: SessionLoadState
        get() = loadStateRef.get()

    /**
     * Atomically applies [transform] and returns the state it installed (or the unchanged current
     * state when the transform was a no-op). [transform] may run more than once under contention,
     * so it must be pure.
     */
    protected fun updateLoadState(transform: (SessionLoadState) -> SessionLoadState): SessionLoadState {
        while (true) {
            val current = loadStateRef.get()
            val next = transform(current)
            if (next == current) return current
            if (loadStateRef.compareAndSet(current, next)) return next
        }
    }

    @Volatile
    protected var lastViewport: Viewport = Viewport(0, 0)

    private val engineWork = EngineWorkTracker()

    private val enginePreloader = EnginePreloader(
        work = engineWork,
        prepare = ::preloadEngine,
        onStarted = { lastViewport = it },
        taskName = { "${renderBackend.id}-engine-preloader" },
    )

    protected val modReloadInProgress: Boolean get() = engineWork.contains(EngineWorkTracker.Kind.ModReload)

    protected fun isEngineBusyForUiReads(): Boolean = engineWork.isBusy || loadState.asyncMapLoadInProgress

    protected fun <T> withMapLoadEngine(action: () -> T): T {
        val ticket = engineWork.begin(EngineWorkTracker.Kind.Map)
        try { return action() } finally { engineWork.end(ticket) }
    }

    protected suspend fun <T> withModReload(action: suspend () -> T): T {
        val ticket = engineWork.begin(EngineWorkTracker.Kind.ModReload)
        try { return action() } finally { engineWork.end(ticket) }
    }

    // Last successfully built engine-backed UI views. Rebuilds happen on battle-room UI events and
    // the app layer's 500ms network poll; while the engine is busy, readers get these instead of
    // parking on gameLock behind a multi-second load.
    private val publishedBattleRoom = AtomicReference<BattleRoomSnapshot?>(null)
    private val publishedPlayerList = AtomicReference<List<BattleRoomPlayerSnapshot>>(emptyList())
    private val publishedChatHistory = AtomicReference<List<MultiplayerChatSnapshot>>(emptyList())

    private val roomConnections = BattleRoomConnectionController(::postEngineCommand)
    private val publishedNetworkSession = AtomicReference<NetworkSessionState>(NetworkSessionState.Detached)

    @Volatile
    private var cachedBattleRoomRequiredModsSummary: String? = null

    @Volatile
    private var cachedBattleRoomNetworkStatusText: String? = null

    val latestBattleRoomJoinError: String? get() = roomConnections.error
    val battleRoomJoinState: BattleRoomJoinState get() = roomConnections.status

    /**
     * Runs [command] against the live engine on whichever thread owns it and returns its result,
     * or null when no engine is available or the owner could not complete it in time.
     *
     * Base behavior executes inline under [gameLock]; that is correct wherever the engine's owner
     * itself serializes on [gameLock] (Android's tick, the background loaders). A backend whose
     * owner thread never takes [gameLock] — the embedded Slick render thread — overrides this to
     * hand the command to that thread, so UI-triggered engine access stops racing the game loop.
     */
    protected open fun <T> runEngineCommand(label: String, command: (GameEngine) -> T?): T? =
        synchronized(gameLock) {
            val engine = activeEngineLocked() ?: return null
            runCatching { command(engine) }
                .onFailure { error -> logger.warn(error) { "Engine command failed: $label" } }
                .getOrNull()
        }

    /** Fire-and-forget form of [runEngineCommand]: the caller never waits for the result. */
    protected open fun postEngineCommand(label: String, command: (GameEngine) -> Unit) {
        runEngineCommand(label, command)
    }

    open fun updateFrame(
        viewport: Viewport,
        deltaSeconds: Float,
        drainVisibleLayerBuffers: Boolean = false,
    ) {
    }

    open fun setGameVisible(
        visible: Boolean,
        viewport: Viewport,
        uiOverlay: Boolean = false,
        pausedBackground: Boolean = false,
    ) = Unit

    open fun submitPointer(
        screenX: Float,
        screenY: Float,
        isDown: Boolean,
        pointerId: Int,
    ) = Unit

    open fun movePointer(screenX: Float, screenY: Float) = Unit

    open fun submitKey(androidKeyCode: Int, isDown: Boolean) {
        // Input during a long engine hold is meaningless (nothing interactive is running) and must
        // not park the UI thread on gameLock — drop it.
        if (isEngineBusyForUiReads()) return
        postEngineCommand("key state") { engine ->
            engine.setKeyState(androidKeyCode, isDown)
        }
    }

    open fun submitMouseWheel(amount: Int) {
        if (amount == 0) return
        if (isEngineBusyForUiReads()) return
        postEngineCommand("mouse wheel") { engine ->
            engine.queueMouseWheelDelta(amount)
        }
    }

    open fun setInGameMenuCallbacks(callbacks: GameMenuCallbacks?) {
        inGameMenuController.setCallbacks(callbacks)
    }

    open fun preload(viewport: Viewport): GameEngine {
        lastViewport = viewport
        val engine = ensureStartedOutsideGameLock(viewport)
        synchronized(gameLock) {
            applyViewport(engine, viewport)
        }
        return engine
    }

    open fun ensureRendererEngine(
        viewport: Viewport,
        graphicsEngine: GraphicsEngine,
        view: CoreGameView,
        platformCallbacks: PlatformCallbacks? = null,
    ): GameEngine {
        synchronized(gameLock) {
            lastViewport = viewport
            val width = viewport.width.coerceAtLeast(1)
            val height = viewport.height.coerceAtLeast(1)
            GameEngine.screenSize = Point(width, height)
            GameEngine.graphicsEngine = graphicsEngine
            GameEngine.externalGameLoopDriver = true
            val engine = ensureSessionEngineLocked {
                GameEngine.createGameEngine(platformCallbacks)
            }
            engine.renderGraphicsEngine = graphicsEngine
            engine.minimap?.bindGraphicsBackend(graphicsEngine)
            TileMap.layerBufferManager.bindGraphicsBackend(graphicsEngine)
            TileMap.bindGraphicsBackend(graphicsEngine)
            engine.colorizeLogMessage(view, false)
            view.onResume()
            engine.updateWindowResolution(width, height)
            enginePreloader.engineReady()
            return engine
        }
    }

    open fun prepareEngineAsync(viewport: Viewport) {
        if (gameEngine != null) enginePreloader.engineReady()
        else enginePreloader.prepare(viewport)
    }

    open fun isPreparingEngine(): Boolean = enginePreloader.isPreparing

    open fun requestMap(mapPath: String?) {
        val request = mapPath?.takeIf { it.isNotBlank() }?.let { SessionMapRequest.Map(it) }
        updateLoadState { it.queue(request).copy(activeRendererBattleRoomConfig = null) }
    }

    open fun prepareMapAsync(mapPath: String?, viewport: Viewport) {
        val path = mapPath?.takeIf { it.isNotBlank() } ?: return
        if (!isMapLoaded(path)) prepareLevelAsync(SessionMapRequest.Map(path), viewport)
    }

    open fun prepareSavedGameAsync(saveName: String, viewport: Viewport) {
        val name = saveName.takeIf { it.isNotBlank() } ?: return
        if (!isMapLoaded(name)) prepareLevelAsync(SessionMapRequest.SavedGame(name), viewport)
    }

    open fun prepareReplayAsync(replayName: String, viewport: Viewport) {
        val name = replayName.takeIf { it.isNotBlank() } ?: return
        prepareLevelAsync(SessionMapRequest.Replay(name), viewport)
    }

    open fun prepareBattleRoomAsync(config: BattleRoomLaunchConfig, viewport: Viewport) {
        if (config.room.mapPath.isBlank()) return
        if (isMapLoaded(config.room.mapPath) && loadState.activeRendererBattleRoomConfig == config) return
        prepareLevelAsync(SessionMapRequest.BattleRoom(config), viewport)
    }

    private fun prepareLevelAsync(request: SessionMapRequest, viewport: Viewport) {
        val generation = beginMapPreparation(request) ?: return
        launchOnIO("${renderBackend.id}-level-loader") {
            loadLevelInBackground(request, viewport, generation)
        }.invokeOnCompletion { error ->
            if (error != null) failMapPreparation(generation, error)
        }
    }

    /** Atomically claims a request; no callback side effects occur inside a retried transform. */
    protected fun beginMapPreparation(request: SessionMapRequest, clearRunningMap: Boolean = false): Long? {
        while (true) {
            val current = loadState
            val next = current.begin(request, clearRunningMap)
            if (next == current) return null
            if (loadStateRef.compareAndSet(current, next)) return next.mapLoadGeneration
        }
    }

    protected fun beginMenuBackgroundPreparation(): Long? {
        while (true) {
            val current = loadState
            if (current.pendingRequest != null || current.asyncMapLoadInProgress || current.menuBackgroundActive) return null
            val next = current.begin(SessionMapRequest.MenuBackground)
            if (loadStateRef.compareAndSet(current, next)) return next.mapLoadGeneration
        }
    }

    protected fun completeMapPreparation(generation: Long, mapPath: String): Boolean {
        while (true) {
            val current = loadState
            val next = current.complete(generation, mapPath)
            if (next == current) return false
            if (loadStateRef.compareAndSet(current, next)) return true
        }
    }

    protected fun failMapPreparation(generation: Long, error: Throwable) {
        updateLoadState { it.fail(generation, error) }
    }

    open fun adoptStartedGameFromEngine(viewport: Viewport): Boolean = false

    open fun prepareLocalBattleRoom(config: BattleRoomLaunchConfig): Boolean {
        updateLoadState {
            it.copy(
                pendingRequest = SessionMapRequest.BattleRoom(config),
                preparation = MapPreparation.Idle,
                mapLoadGeneration = it.mapLoadGeneration + 1,
            )
        }
        disconnectUnstartedNetworking("starting local battleroom")
        return true
    }


    /** Drops a network room that was opened but never started. */
    private fun disconnectUnstartedNetworking(reason: String) {
        synchronized(gameLock) {
            gameEngine?.networkEngine?.takeIf { it.sessionState() is NetworkSessionState.Room }
                ?.disconnectNetworking(reason)
        }
    }

    open fun enterLocalBattleRoomLive(config: BattleRoomLaunchConfig): Boolean =
        runBattleRoomCommand("enter local battle room") { engine, networkEngine ->
            if (networkEngine.sessionState() is NetworkSessionState.Room) {
                networkEngine.disconnectNetworking("starting local battleroom")
            }
            initBattleRoomMap(
                engine, config.room.mapPath, force = true,
                savedGame = config.room.isSavedGame
            )
            engine.configureLocalBattleRoom(config, "local")

            // Keep the config around so a room rebuild can restore the rules,
            // but do NOT mark the level running: the level loads only at "Start game".
            updateLoadState { it.copy(activeRendererBattleRoomConfig = config) }
            BattleRoomRuntime.refreshNetworkState()
            true
        }

    fun networkSessionState(): NetworkSessionState {
        if (isEngineBusyForUiReads()) return publishedNetworkSession.get()
        val network = (gameEngine ?: GameEngine.getInstance())?.networkEngine
            ?: return NetworkSessionState.Detached
        return network.sessionState().also(publishedNetworkSession::set)
    }

    /** True when a live engine-backed battle room is open (host or client), started or not. */
    open fun isBattleRoomLive(): Boolean {
        if (gameEngine == null && GameEngine.getInstance() == null) return false
        if (isEngineBusyForUiReads()) return publishedBattleRoom.get() != null
        return synchronized(gameLock) { currentBattleRoomFromEngineLocked() != null }
    }

    open fun prepareMenuBackgroundAsync(viewport: Viewport) = Unit

    open fun isMenuBackgroundActive(): Boolean = loadState.menuBackgroundActive

    open fun hostBattleRoom(
        mapPath: String,
        savedGame: Boolean = false,
        isPublic: Boolean,
        password: String? = null,
        useMods: Boolean = true,
        rwxP2PSession: Boolean = false
    ): Boolean =
        runBattleRoomCommand("host battle room") { engine, networkEngine ->
            if (networkEngine.sessionState() !is NetworkSessionState.Detached) {
                networkEngine.disconnectNetworking("starting new host")
            }
            engine.currentMapPath = mapPath
            networkEngine.roomPassword = password
            networkEngine.publishToMasterServer = isPublic
            networkEngine.requireActiveMods = useMods
            initBattleRoomMap(engine, mapPath, force = true, savedGame = savedGame)
            check(networkEngine.startServerHosting(false)) { "Unable to host battle room" }
            networkEngine.p2pSession = rwxP2PSession
            true
        }

    open fun joinBattleRoom(address: String, serverId: String?, p2pSession: Boolean): Boolean {
        val trimmedAddress = address.trim()
        if (trimmedAddress.isBlank()) {
            reportBattleRoomJoinFailure("Missing server address")
            return false
        }
        return runBattleRoomCommand("join battle room") { engine, network ->
            network.serverAddress = serverId
            initBattleRoomMap(engine, network.selectedMapPath, force = false)
            roomConnections.startDirect(trimmedAddress, p2pSession)
        }
    }

    val isJoiningBattleRoom: Boolean get() = roomConnections.isJoining

    open fun joinSteamBattleRoom(lobbyId: Long): Boolean {
        val steam = DisabledSteamEngine.getInstance() as? SteamLobbyConnection ?: return false
        if (lobbyId <= 0) return false
        return runBattleRoomCommand("join Steam battle room") { engine, network ->
            network.disconnectNetworking("joining Steam lobby")
            network.serverAddress = null
            initBattleRoomMap(engine, network.selectedMapPath, force = false)
            roomConnections.startSteam(steam, lobbyId)
        }
    }

    fun reportBattleRoomJoinFailure(message: String) = roomConnections.reportFailure(message)

    open fun inviteSteamFriends(): Boolean = runBattleRoomCommand("invite Steam friends") { _, network ->
        val steam = DisabledSteamEngine.getInstance()
        val state = network.sessionState()
        if (state.authority != NetworkAuthority.Host || !state.isMultiplayer ||
            (steam as? SteamLobbyConnection)?.canInviteFriends != true) return@runBattleRoomCommand false
        steam.showInviteDialog()
        true
    }

    open fun cancelBattleRoomJoin() = roomConnections.cancel()

    open fun leaveBattleRoom() {
        cancelBattleRoomJoin()
        roomConnections.clear()
        publishedNetworkSession.set(NetworkSessionState.Detached)
        publishedBattleRoom.set(null)
        publishedPlayerList.set(emptyList())
        publishedChatHistory.set(emptyList())
        updateLoadState { it.clearPending() }
        synchronized(gameLock) {
            val engine = gameEngine ?: GameEngine.getInstance() ?: return
            engine.networkEngine?.takeIf { it.sessionState() is NetworkSessionState.Room }
                ?.disconnectNetworking("left battleroom")
        }
    }

    open fun currentBattleRoom(refreshNetworkStatus: Boolean = true): BattleRoomSnapshot? {
        if (isEngineBusyForUiReads()) {
            return publishedBattleRoom.get()
        }
        // A live engine room is authoritative: never let a leftover pending draft shadow real teams.
        if (gameEngine != null || GameEngine.getInstance() != null) {
            return synchronized(gameLock) {
                currentBattleRoomFromEngineLocked(refreshNetworkStatus)
            }.also(publishedBattleRoom::set)
        }
        return loadState.pendingRendererBattleRoomConfig?.toBattleRoomSnapshot()
    }

    /**
     * Applies a battle room change to whichever room is real right now.
     *
     * Until the host presses "Start game" the room exists only as a draft config inside
     * [loadState]: a local staging area with no engine or network state, so an edit rewrites that
     * config via one atomic state update. Once the engine owns a live room the same edit becomes a
     * network command instead.
     *
     * @param editDraft returns the replacement state for a draft edit, or null to reject it.
     */
    private inline fun editBattleRoom(
        label: String,
        crossinline editDraft: (SessionLoadState, BattleRoomLaunchConfig) -> SessionLoadState?,
        noinline commandLiveRoom: (GameEngine, NetworkEngine) -> Boolean,
    ): Boolean {
        val hasLiveRoom = synchronized(gameLock) { currentBattleRoomFromEngineLocked() != null }
        if (!hasLiveRoom) {
            var applied = false
            updateLoadState { current ->
                val draft = current.pendingRendererBattleRoomConfig
                val edited = draft?.let { editDraft(current, it) }
                if (edited == null) {
                    applied = false
                    current
                } else {
                    applied = true
                    edited
                }
            }
            return applied
        }
        return runBattleRoomCommand(label, commandLiveRoom)
    }

    open fun setBattleRoomMap(mapPath: String, gameModeType: GameModeType, useMapRules: Boolean = false): Boolean {
        val requestedMapPath = mapPath.takeIf { it.isNotBlank() } ?: return false
        val isSavedGame = gameModeType == GameModeType.savedGame
        return editBattleRoom(
            "set battle room map",
            editDraft = { state, draft ->
                val newOptions = draft.room.options.clone().apply {
                    this.gameModeType = gameModeType
                    this.mapPath = if (isSavedGame) requestedMapPath
                    else MapMetadata.getMapNameFromPath(requestedMapPath)
                    if (useMapRules && !draft.useMapRules) {
                        fogMode = -1
                        revealedMap = false
                    }
                }
                state.copy(
                    pendingRequest = SessionMapRequest.BattleRoom(draft.copy(
                        useMapRules = useMapRules,
                        room = draft.room.copy(
                            mapPath = requestedMapPath,
                            options = newOptions,
                        ),
                    )),
                )
            },
        ) { engine, networkEngine ->
            initBattleRoomMap(engine, requestedMapPath, force = true, savedGame = isSavedGame)
            if (networkEngine.sessionState().authority == NetworkAuthority.Local) {
                if (useMapRules && !LocalBattleRoomRules.appliesTo(engine)) {
                    networkEngine.roomSettings.fogMode = -1
                    networkEngine.roomSettings.revealedMap = false
                }
                LocalBattleRoomRules.set(engine, useMapRules)
                if (useMapRules) engine.configureLocalScenarioTeams()
                updateLoadState { current ->
                    current.copy(activeRendererBattleRoomConfig = current.activeRendererBattleRoomConfig?.copy(
                        useMapRules = useMapRules,
                        room = BattleRoomCoreConfig(requestedMapPath, networkEngine.roomSettings),
                    ))
                }
            }
            networkEngine.getEditableRoomSettings()?.let { settings ->
                settings.gameModeType = gameModeType
                settings.mapPath = if (isSavedGame) requestedMapPath else engine.currentMapFilename
                networkEngine.a(settings)
            }
            BattleRoomRuntime.refreshNetworkState()
            true
        }
    }

    open fun addBattleRoomAi(count: Int): Boolean {
        val addCount = count.coerceAtLeast(0)
        if (addCount == 0) return true
        return editBattleRoom(
            "add battle room AI",
            editDraft = { state, draft ->
                state.copy(pendingRequest = SessionMapRequest.BattleRoom(draft.copy(aiPlayerCount = draft.aiPlayerCount + addCount)))
            },
        ) { _, networkEngine ->
            repeat(addCount) {
                networkEngine.addAIToGame()
            }
            BattleRoomRuntime.refreshNetworkState()
            true
        }
    }

    open fun setBattleRoomMaxPlayers(maxPlayers: Int): Boolean {
        val target = maxPlayers.coerceIn(BATTLE_ROOM_MIN_MAX_PLAYERS, BATTLE_ROOM_MAX_MAX_PLAYERS)
        // Team slots are an engine-global, so there is no draft equivalent to edit.
        return runBattleRoomCommand("set battle room max players") { _, networkEngine ->
            if (!networkEngine.sessionState().canAdministerServer) return@runBattleRoomCommand false
            if (PlayerTeam.TEAM_NEUTRAL == target) return@runBattleRoomCommand true
            PlayerTeam.setMaxTeamId(target, true)
            BattleRoomRuntime.refreshNetworkState()
            true
        }
    }

    open fun applyBattleRoomTeamLayout(layout: BattleRoomTeamLayout): Boolean =
        editBattleRoom(
            "apply battle room team layout",
            editDraft = { state, draft ->
                state.copy(pendingRequest = SessionMapRequest.BattleRoom(draft.copy(teamLayout = layout)))
            },
        ) { _, networkEngine ->
            networkEngine.applyBattleRoomTeamLayout(layout)
            BattleRoomRuntime.refreshNetworkState()
            true
        }

    open fun applyBattleRoomOptions(options: GameRoomSettings): Boolean =
        editBattleRoom(
            "apply battle room options",
            editDraft = { state, draft ->
                state.copy(pendingRequest = SessionMapRequest.BattleRoom(draft.copy(room = draft.room.copy(options = options))))
            },
        ) { _, networkEngine ->
            networkEngine.roomSettings = options
            val settings = networkEngine.getEditableRoomSettings() ?: options
            networkEngine.a(settings)
            BattleRoomRuntime.refreshNetworkState()
            true
        }

    open fun configureBattleRoomPlayer(
        playerId: String,
        spawn: Int?,
        team: Int?,
        startingUnits: Int? = null,
        aiDifficulty: Int? = null,
    ): Boolean =
        editBattleRoom(
            "configure battle room player",
            // A draft slot carries no per-player overrides yet, so this only reports whether the
            // player exists and returns the state unchanged.
            editDraft = { state, draft ->
                state.takeIf { resolveBattleRoomPlayerSnapshot(playerId, draft.draftBattleRoomPlayers()) != null }
            },
        ) { engine, networkEngine ->
            val player = resolveBattleRoomPlayer(playerId, engine, networkEngine)
                ?: return@editBattleRoom false
            applyBattleRoomPlayerConfig(networkEngine, player, spawn, team, startingUnits, aiDifficulty)
        }

    open fun kickBattleRoomPlayer(playerId: String): Boolean =
        editBattleRoom(
            "kick battle room player",
            // Local draft room: drop the AI slot from the pending config.
            editDraft = { state, draft ->
                val index = draftAiPlayerIndex(playerId)
                if (index == null || index <= 0 || index > draft.aiPlayerCount) {
                    null
                } else {
                    state.copy(pendingRequest = SessionMapRequest.BattleRoom(draft.copy(aiPlayerCount = draft.aiPlayerCount - 1)))
                }
            },
        ) { engine, networkEngine ->
            if (!networkEngine.sessionState().canManageRoom) {
                return@editBattleRoom false
            }
            val player = resolveBattleRoomPlayer(playerId, engine, networkEngine)
                ?: return@editBattleRoom false
            if (player == networkEngine.localPlayerTeam || player == engine.playerTeam) {
                return@editBattleRoom false
            }
            networkEngine.e(player)
            BattleRoomRuntime.refreshNetworkState()
            true
        }

    open fun startBattleRoom(): Boolean =
        runBattleRoomCommand("start battle room") { _, networkEngine ->
            check(networkEngine.startBattleRoomGame()) { "Unable to start battle room game" }
            true
        }

    open fun sendBattleRoomMessage(message: String): Boolean {
        if (message.isBlank()) return false
        val hasLiveRoom = synchronized(gameLock) { currentBattleRoomFromEngineLocked() != null }
        if (!hasLiveRoom && loadState.pendingRendererBattleRoomConfig != null) {
            return true
        }
        return runBattleRoomCommand("send battle room message") { _, networkEngine ->
            networkEngine.sendChatMessage(message)
            true
        }
    }

    open fun sendBattleRoomSystemMessage(message: String): Boolean {
        return message.isNotBlank() && runBattleRoomCommand("send battle room system message") { _, networkEngine ->
            if (!networkEngine.sessionState().canAdministerServer) return@runBattleRoomCommand false
            networkEngine.j(message)
            true
        }
    }


    open fun sendBattleRoomQuickCommand(command: String): Boolean {
        return command.isNotBlank() && runBattleRoomCommand("send battle room quick command") { _, networkEngine ->
            networkEngine.k(command)
            true
        }
    }

    open fun isPreparingMap(mapPath: String? = null): Boolean {
        val state = loadState
        if (!state.asyncMapLoadInProgress) {
            return false
        }
        return mapPath == null || state.asyncMapLoadPath == mapPath
    }

    open fun mapLoadError(mapPath: String? = null): Throwable? {
        val state = loadState
        val error = state.asyncMapLoadError ?: return null
        return if (mapPath == null || state.asyncMapLoadPath == mapPath) error else null
    }

    open fun loadingStatus(): GameLoadingStatus {
        val preload = enginePreloader.snapshot
        (preload as? EnginePreloadState.Failed)?.error?.let { error ->
            return GameLoadingStatus(
                text = "Loading failed: ${error.message ?: error.javaClass.simpleName}",
                progress = 1.0f,
            )
        }
        val state = loadState
        val engine = gameEngine ?: GameEngine.getInstance()
        val fallbackText = when {
            state.asyncMapLoadInProgress -> "Loading map data"
            else -> "Loading..."
        }
        val text = engine?.getLoadingText()?.takeIf { it.isNotBlank() } ?: fallbackText
        val progress = engine?.getLoadingProgress()?.coerceIn(0.0f, 1.0f)
            ?: when {
                state.asyncMapLoadInProgress -> 0.15f
                preload is EnginePreloadState.Loading -> 0.05f
                else -> null
            }
        return GameLoadingStatus(text = text, progress = progress)
    }

    open fun canResume(): Boolean {
        val state = loadState
        if (state.menuBackgroundActive || state.asyncMapLoadInProgress) return false
        // Never park the frame loop behind a long engine hold: no engine or a busy engine simply
        // means "nothing to resume right now".
        val engine = gameEngine ?: return false
        if (isEngineBusyForUiReads()) return false
        return synchronized(gameLock) {
            engine.hasLoadedLevel && !engine.isMenuBackgroundMap && activeRunningMapPath(engine) != null
        }
    }

    open fun runningMapPath(): String? = loadState.runningMapPath

    /** Read once on menu entry; never update the world or move its camera for a preview. */
    open fun currentGameSnapshot(): RunningGameSnapshot? {
        if (gameEngine == null || isEngineBusyForUiReads() || loadState.menuBackgroundActive) return null
        return runEngineCommand("menu-game-snapshot") { engine ->
            if (!engine.hasLoadedLevel || engine.isMenuBackgroundMap || activeRunningMapPath(engine) == null) {
                return@runEngineCommand null
            }
            val minimap = engine.minimap
            val texture = minimap?.unitsTexture
            val preview = runCatching {
                val pixels = texture?.argbPixelsCopy ?: return@runCatching null
                val width = texture.p
                val height = texture.q
                if (width <= 0 || height <= 0 || pixels.size != width * height) return@runCatching null
                if (minimap.mapWidth > 0 && minimap.mapHeight > 0) {
                    val units = BaseUnit.bE.getElements()
                    for (index in BaseUnit.bE.indices) {
                        val unit = units[index] ?: continue
                        if (unit.isDead || !unit.hasMinimapPosition || !unit.isVisibleToLocalPlayer) continue
                        val x = (unit.posX / minimap.mapWidth * width).toInt().coerceIn(0, width - 1)
                        val y = (unit.posY / minimap.mapHeight * height).toInt().coerceIn(0, height - 1)
                        val color = unit.team?.teamColorPaint?.e() ?: continue
                        for (row in (y - 1).coerceAtLeast(0)..(y + 1).coerceAtMost(height - 1)) {
                            for (column in (x - 1).coerceAtLeast(0)..(x + 1).coerceAtMost(width - 1)) {
                                pixels[row * width + column] = color
                            }
                        }
                    }
                }
                GameMapPreview(width, height, pixels)
            }.getOrNull()
            RunningGameSnapshot(
                mapPath = engine.currentMapPath?.takeIf { it.isNotBlank() } ?: activeRunningMapPath(engine),
                mapName = engine.getCurrentMapName().orEmpty(),
                elapsedSeconds = (engine.gameTimeMillis / 1000).coerceAtLeast(0),
                preview = preview,
            )
        }
    }

    open fun currentMapDisplayName(): String? {
        if (gameEngine == null || isEngineBusyForUiReads()) return null
        return synchronized(gameLock) {
            activeEngineLocked()
                ?.getCurrentMapName()
                ?.takeIf { it.isNotBlank() }
        }
    }

    open fun activeRendererBattleRoomConfig(): BattleRoomLaunchConfig {
        val state = loadState
        return state.activeRendererBattleRoomConfig ?: state.pendingRendererBattleRoomConfig
        ?: throw IllegalStateException("Unable to load renderer battle room config")
    }

    protected data class RendererPreparationSnapshot(
        val mapPath: String?,
        val battleRoomConfig: BattleRoomLaunchConfig?,
    )

    protected fun rendererPreparationSnapshot(): RendererPreparationSnapshot {
        val state = loadState
        return RendererPreparationSnapshot(
            mapPath = state.pendingRendererBattleRoomConfig?.room?.mapPath?.takeIf { it.isNotBlank() }
                ?: state.pendingMapPath?.takeIf { it.isNotBlank() },
            battleRoomConfig = state.pendingRendererBattleRoomConfig,
        )
    }

    protected fun beginRendererMapPreparation(
        mapPath: String,
        battleRoomConfig: BattleRoomLaunchConfig? = null,
    ): Long? {
        require(battleRoomConfig == null || battleRoomConfig.room.mapPath == mapPath) {
            "Battle room path does not match renderer map path"
        }
        val request = battleRoomConfig?.let { SessionMapRequest.BattleRoom(it) } ?: SessionMapRequest.Map(mapPath)
        return beginMapPreparation(request, clearRunningMap = true)
    }

    protected fun beginRendererStandalonePreparation(request: SessionMapRequest): Long? =
        beginMapPreparation(request, clearRunningMap = true)

    protected fun beginRendererStartedGamePreparation(mapPath: String): Long? =
        beginMapPreparation(SessionMapRequest.StartedGame(mapPath), clearRunningMap = true)

    protected fun markRendererMenuBackgroundReady(mapPath: String) {
        val state = loadState
        if ((state.preparation as? MapPreparation.Loading)?.request == SessionMapRequest.MenuBackground) {
            completeMapPreparation(state.mapLoadGeneration, mapPath)
        }
    }

    protected fun markRendererMenuBackgroundError(requestPath: String, error: Throwable) {
        val state = loadState
        if ((state.preparation as? MapPreparation.Loading)?.request == SessionMapRequest.MenuBackground &&
            state.asyncMapLoadPath == requestPath) failMapPreparation(state.mapLoadGeneration, error)
    }

    protected fun markRendererSurfaceStopped() {
        updateLoadState { state ->
            if (state.preparation is MapPreparation.Loading) {
                state.copy(preparation = MapPreparation.Idle, mapLoadGeneration = state.mapLoadGeneration + 1)
            } else state.stopMenuBackground()
        }
    }

    open fun markRendererMapReady(mapPath: String, viewport: Viewport) {
        lastViewport = viewport
        val state = loadState
        val request = (state.preparation as? MapPreparation.Loading)?.request ?: return
        if (request != SessionMapRequest.MenuBackground && request.path == mapPath) {
            completeMapPreparation(state.mapLoadGeneration, mapPath)
        }
    }

    open fun markRendererMapError(mapPath: String, error: Throwable) {
        val state = loadState
        if (state.asyncMapLoadPath == mapPath) failMapPreparation(state.mapLoadGeneration, error)
    }

    open fun discardRunningGame() {
        roomConnections.clear()
        clearMenuWorldSnapshot()
        publishedNetworkSession.set(NetworkSessionState.Detached)
        publishedBattleRoom.set(null)
        publishedPlayerList.set(emptyList())
        publishedChatHistory.set(emptyList())
        updateLoadState { it.discard() }
        enginePreloader.reset(engineAvailable = gameEngine != null)
        // Physical workers keep their own leases until they actually release the engine.
        clearInputState()
        synchronized(gameLock) {
            gameEngine?.let { engine ->
                runCatching { engine.networkEngine?.disconnectNetworking("exited") }
                engine.hasLoadedLevel = false
                engine.isMenuBackgroundMap = false
                engine.isGameStarted = false
                engine.isStopped = true
                engine.isPaused = true
            }
        }
    }

    open fun requestSaveGame(name: String) {
        val saveName = name.toRwSaveName()
        postEngineCommand("save game") { engine ->
            runCatching {
                engine.gameSaver.saveGame(saveName, false)
                engine.gameUI?.showMediumPriorityMessage("Game saved")
            }.onFailure { error ->
                logger.error(error) { "Failed to save game: $saveName" }
                engine.gameUI?.showHighPriorityMessage("Save failed: ${error.message ?: error.javaClass.simpleName}")
            }
        }
    }

    open fun requestExportMap(name: String) {
        val exportName = name.toRwExportMapName()
        postEngineCommand("export map") { engine ->
            val sourceMap = engine.currentMapPath?.takeIf { it.isNotBlank() }
                ?: loadState.runningMapPath?.takeIf { it.isNotBlank() }
                ?: return@postEngineCommand
            val exportPath = "/SD/rustedWarfare/maps/$exportName.tmx"
            runCatching {
                val mission = engine.missionEngine
                if (mission != null && !engine.currentMapPath.isNullOrBlank()) {
                    mission.exportEditorMap(exportPath)
                } else {
                    engine.tileMap.exportMapToPath(sourceMap, exportPath)
                }
                engine.gameUI?.showMediumPriorityMessage("Map exported: $exportName")
            }.onFailure { error ->
                logger.error(error) { "Failed to export map: $exportPath" }
                engine.gameUI?.showHighPriorityMessage("Export failed: ${error.message ?: error.javaClass.simpleName}")
            }
        }
    }

    fun captureTransferState(): io.github.rwx.p2p.transfer.ModEngineSnapshot? =
        runEngineCommand("capture mod state", io.github.rwx.p2p.transfer.ModTransferEngine::capture)

    fun selectTransferArtifacts(existingIds: Set<String>, installedNames: Set<String>): Boolean =
        runEngineCommand("select session mods") {
            io.github.rwx.p2p.transfer.ModTransferEngine.select(
                it,
                existingIds,
                installedNames
            )
        } == true

    fun restoreTransfer(snapshot: io.github.rwx.p2p.transfer.ModSelectionSnapshot): Boolean =
        runEngineCommand("restore mod selection") {
            io.github.rwx.p2p.transfer.ModTransferEngine.restoreSelection(it, snapshot)
            true
        } == true

    fun removeTransferEntries(names: Set<String>, snapshot: io.github.rwx.p2p.transfer.ModSelectionSnapshot): Boolean =
        runEngineCommand("release session mods") {
            io.github.rwx.p2p.transfer.ModTransferEngine.removeInstalled(it, names, snapshot)
            true
        } == true

    open suspend fun requestReloadTransfer(): Boolean = withModReload {
        synchronized(gameLock) {
            val engine = gameEngine ?: ensureStarted(lastViewport)
            runCatching {
                engine.beginLoadingStatus("Loading custom unit data", 12)
                engine.loadLevel("Loading custom unit data")
                engine.modManager.saveModSelection()
                engine.modManager.applyAndSaveMods()
                engine.markLoadingStatusComplete("Mods reloaded")
                engine.settingsEngine?.save()
            }.onFailure { error ->
                logger.error(error) { "Failed to reload mods" }
                engine.gameUI?.showHighPriorityMessage("Mod reload failed: ${error.message ?: error.javaClass.simpleName}")
                throw error
            }
        }
        true
    }

    open fun requestSurrender() {
        postEngineCommand("surrender") { engine ->
            engine.networkEngine?.sendChatMessage("-surrender")
        }
    }

    open fun requestChatMessage(message: String, teamOnly: Boolean = false) {
        val trimmed = message.trim()
        if (trimmed.isBlank()) return
        postEngineCommand("chat message") { engine ->
            engine.networkEngine?.sendChatMessage(if (teamOnly) "-t $trimmed" else trimmed)
        }
    }

    open fun isNetworkMultiplayerActive(): Boolean {
        if (gameEngine == null || isEngineBusyForUiReads()) return false
        return synchronized(gameLock) {
            activeEngineLocked()?.isNetworkGameActive() == true
        }
    }

    open fun multiplayerPlayerList(): List<BattleRoomPlayerSnapshot> {
        if (isEngineBusyForUiReads()) return publishedPlayerList.get()
        return synchronized(gameLock) {
            val engine = activeEngineLocked() ?: return@synchronized emptyList()
            val networkEngine = engine.networkEngine ?: return@synchronized emptyList()
            if (!engine.isNetworkGameActive()) return@synchronized emptyList()
            battleRoomPlayerTeams().map { team ->
                team.toBattleRoomPlayer(
                    isLocal = team == networkEngine.localPlayerTeam || team == engine.playerTeam,
                )
            }
        }.also(publishedPlayerList::set)
    }

    open fun multiplayerChatHistory(): List<MultiplayerChatSnapshot> {
        if (isEngineBusyForUiReads()) return publishedChatHistory.get()
        return synchronized(gameLock) {
            val engine = activeEngineLocked() ?: return@synchronized emptyList()
            val networkEngine = engine.networkEngine ?: return@synchronized emptyList()
            if (!engine.isNetworkGameActive()) return@synchronized emptyList()
            networkEngine.chatLog.messages.mapNotNull { entry ->
                val message = entry as? ChatMessage ?: return@mapNotNull null
                MultiplayerChatSnapshot(
                    text = message.displayText,
                    teamColorIndex = message.teamColorIndex,
                )
            }
        }.also(publishedChatHistory::set)
    }

    open fun runningMultiplayerExitInfo(): RunningMultiplayerExitInfo? {
        if (gameEngine == null || isEngineBusyForUiReads()) return null
        return synchronized(gameLock) {
            val engine = activeEngineLocked() ?: return@synchronized null
            val networkEngine = engine.networkEngine ?: return@synchronized null
            val state = networkEngine.sessionState() as? NetworkSessionState.Playing ?: return@synchronized null
            if (!state.isMultiplayer || engine.replayEngine.isReplaying) return@synchronized null
            RunningMultiplayerExitInfo(isHost = state.authority == NetworkAuthority.Host)
        }
    }

    open fun disconnectRunningMultiplayer() {
        postEngineCommand("disconnect multiplayer") { engine ->
            engine.networkEngine?.disconnectNetworking("exited")
        }
    }

    open fun scheduleReturnToBattleRoom(): Boolean =
        runEngineCommand("schedule return to battle room") { engine ->
            val networkEngine = engine.networkEngine ?: return@runEngineCommand false
            val state = networkEngine.sessionState()
            if (state !is NetworkSessionState.Playing || state.authority != NetworkAuthority.Host) {
                return@runEngineCommand false
            }
            networkEngine.scheduleDefaultReturnToBattleroom()
            engine.gameUI?.isDraggingSelection = false
            true
        } ?: false

    open fun currentMultiplayerPlayerName(): String {
        if (isEngineBusyForUiReads()) {
            return SettingsEngine.getInstance()?.lastNetworkPlayerName ?: "Player"
        }
        return synchronized(gameLock) {
            val engine = activeEngineLocked()
            engine?.networkEngine?.playerName
                ?: engine?.settingsEngine?.lastNetworkPlayerName
                ?: SettingsEngine.getInstance()?.lastNetworkPlayerName
                ?: "Player"
        }
    }

    open fun updateMultiplayerPlayerName(name: String): Boolean {
        val normalizedName = name.trim().replace(' ', '_')
        if (normalizedName.isBlank()) return false
        runEngineCommand("update multiplayer player name") { engine ->
            engine.networkEngine?.playerName = normalizedName
            val settings = engine.settingsEngine ?: SettingsEngine.getInstance() ?: return@runEngineCommand false
            settings.lastNetworkPlayerName = normalizedName
            settings.save()
            true
        }?.let { return it }
        // No engine yet: persist to settings alone, like before.
        val settings = SettingsEngine.getInstance() ?: return false
        settings.lastNetworkPlayerName = normalizedName
        settings.save()
        return true
    }

    open fun isEngineGameLoaded(): Boolean {
        val engine = gameEngine ?: return false
        synchronized(gameLock) {
            return engine.hasLoadedLevel
        }
    }

    open fun isMapLoaded(mapPath: String? = runningMapPath()): Boolean {
        if (loadState.asyncMapLoadInProgress) {
            return false
        }
        // Fast, lock-free exits for the per-frame callers: no engine or an engine owned by a
        // long-running worker cannot have the requested map ready.
        val engine = gameEngine ?: return false
        if (isEngineBusyForUiReads()) return false
        synchronized(gameLock) {
            val activeMapPath = activeRunningMapPath(engine)
            if (mapPath != null && activeMapPath != mapPath) {
                return false
            }
            return engine.hasLoadedLevel
        }
    }

    open fun isReadyForDisplay(mapPath: String? = runningMapPath()): Boolean {
        if (!isMapLoaded(mapPath)) {
            return false
        }
        return !TileMap.layerBufferManager.hasVisiblePendingRedraws()
    }

    abstract fun loadPendingMapNow()

    protected abstract fun ensureStarted(viewport: Viewport): GameEngine

    protected abstract fun applyViewport(engine: GameEngine, viewport: Viewport)

    open fun clearInputState() = Unit

    protected open fun activeRunningMapPath(engine: GameEngine): String? =
        loadState.runningMapPath
            ?: engine.networkEngine?.selectedMapPath?.takeIf { it.isNotBlank() }
            ?: engine.currentMapPath?.takeIf { it.isNotBlank() }

    protected open fun activeEngineLocked(): GameEngine? {
        val sessionEngine = gameEngine
        val singletonEngine = GameEngine.getInstance()
        return when {
            sessionEngine == null -> singletonEngine?.also { gameEngine = it }
            singletonEngine == null || singletonEngine === sessionEngine -> sessionEngine
            else -> {
                logger.warn {
                    "GameSession engine reference differed from GameEngine singleton; adopting singleton"
                }
                gameEngine = singletonEngine
                singletonEngine
            }
        }
    }

    protected fun ensureSessionEngineLocked(createEngine: () -> GameEngine): GameEngine {
        activeEngineLocked()?.let { return it }
        val created = createEngine()
        val singletonEngine = GameEngine.getInstance()
        check(singletonEngine === created) {
            "GameEngine.createGameEngine returned a non-singleton engine"
        }
        gameEngine = created
        return created
    }

    private fun ensureStartedOutsideGameLock(viewport: Viewport): GameEngine =
        synchronized(engineStartLock) engineStart@{
            synchronized(gameLock) {
                activeEngineLocked()
            }?.let { return@engineStart it }
            ensureStarted(viewport)
        }

    private fun preloadEngine(requestedViewport: Viewport) {
        val viewport = requestedViewport.takeIf { it.width > 0 && it.height > 0 } ?: defaultPreloadViewport
        lastViewport = viewport
        val engine = ensureStartedOutsideGameLock(viewport)
        synchronized(gameLock) { applyViewport(engine, viewport) }
    }

    private fun runBattleRoomCommand(
        label: String,
        command: (GameEngine, NetworkEngine) -> Boolean,
    ): Boolean =
        runCatching {
            val viewport = lastViewport.takeIf { it.width > 0 && it.height > 0 } ?: defaultPreloadViewport
            ensureStartedOutsideGameLock(viewport)
            runEngineCommand(label) { engine ->
                val networkEngine = engine.networkEngine ?: return@runEngineCommand false
                prepareActiveBattleRoomEngine(engine)
                command(engine, networkEngine)
            } ?: false
        }.onFailure { error ->
            logger.warn(error) { "Unable to $label" }
        }.getOrDefault(false)

    private fun currentBattleRoomFromEngineLocked(refreshNetworkStatus: Boolean = true): BattleRoomSnapshot? {
        val engine = gameEngine ?: GameEngine.getInstance() ?: return null
        val networkEngine = engine.networkEngine ?: return null
        val state = networkEngine.sessionState()
        publishedNetworkSession.set(state)
        if (state is NetworkSessionState.Detached || state is NetworkSessionState.Disconnected) return null
        val settings = networkEngine.roomSettings
        val players = battleRoomPlayerTeams().map { team ->
            team.toBattleRoomPlayer(
                isLocal = team == networkEngine.localPlayerTeam || team == engine.playerTeam,
            )
        }
        if (players.isNotEmpty()) {
            networkEngine.getActiveServerConnection()?.socket?.let(roomConnections::roomReady)
        }
        return BattleRoomSnapshot(
            room = BattleRoomCoreConfig(
                mapPath = networkEngine.selectedMapPath ?: engine.currentMapPath ?: "",
                options = settings,
            ),
            mapDisplayName = settings.mapPath?.let(MapMetadata::getMapName) ?: "Unknown map",
            mapTypeLabel = settings.gameModeType?.getDisplayName() ?: "Multiplayer",
            players = players,
            isHost = state.canManageRoom,
            isNetworkMultiplayer = state.isMultiplayer && !engine.replayEngine.isReplaying,
            rwxP2PSession = networkEngine.p2pSession,
            canInviteSteamFriends = state.authority == NetworkAuthority.Host && state.isMultiplayer &&
                    (DisabledSteamEngine.getInstance() as? SteamLobbyConnection)?.canInviteFriends == true,
            requiredModsSummary = if (refreshNetworkStatus || cachedBattleRoomRequiredModsSummary == null) {
                runCatching { networkEngine.requiredModsSummary }.getOrNull()
                    .also { cachedBattleRoomRequiredModsSummary = it }
            } else {
                cachedBattleRoomRequiredModsSummary
            },
            networkStatusText = if (refreshNetworkStatus || cachedBattleRoomNetworkStatusText == null) {
                runCatching { networkEngine.getPublicIpStatusText() }.getOrNull()
                    .also { cachedBattleRoomNetworkStatusText = it }
            } else {
                cachedBattleRoomNetworkStatusText
            },
            maxPlayers = PlayerTeam.TEAM_NEUTRAL,
        )
    }

    private fun BattleRoomLaunchConfig.toBattleRoomSnapshot(): BattleRoomSnapshot = BattleRoomSnapshot(
        room = BattleRoomCoreConfig(mapPath = room.mapPath, options = room.options),
        mapDisplayName = MapMetadata.getMapName(room.mapPath),
        mapTypeLabel = when {
            sandbox -> "Sandbox"
            room.isSavedGame -> "Saved Game"
            else -> "Skirmish"
        },
        players = draftBattleRoomPlayers(),
        isHost = true
    )

    private fun prepareActiveBattleRoomEngine(engine: GameEngine) {
        updateLoadState { it.queue(null) }
        engine.isStopped = false
        engine.isPaused = false
        installCoreNetworkCallbacksIfMissing(engine)
    }

    private fun installCoreNetworkCallbacksIfMissing(engine: GameEngine) {
        val networkEngine = engine.networkEngine ?: return
        if (networkEngine.callbacks !is SessionNetworkCallbacks) {
            networkEngine.callbacks = SessionNetworkCallbacks()
        }
    }

    private fun initBattleRoomMap(
        engine: GameEngine,
        mapPath: String?,
        force: Boolean,
        savedGame: Boolean = false,
    ) {
        val networkEngine = engine.networkEngine ?: return
        val resolvedPath = mapPath?.takeIf { it.isNotBlank() }
            ?: networkEngine.networkMapPath?.takeIf { it.isNotBlank() }
            ?: "maps/skirmish/[z;p10]Crossing Large (10p).tmx"
        engine.currentMapPath = resolvedPath
        networkEngine.selectedMapPath = resolvedPath
        val settings = networkEngine.roomSettings
        if (settings.gameModeType == null || force) {
            settings.gameModeType = if (savedGame) GameModeType.savedGame else engine.getGameModeType()
        }
        if (settings.mapPath == null || force) {
            settings.mapPath = if (savedGame) resolvedPath else engine.currentMapFilename
        }
        if (networkEngine.playerName == null) {
            networkEngine.playerName = engine.settingsEngine.lastNetworkPlayerName ?: "Player"
        }
    }

    private fun resolveBattleRoomPlayer(
        playerId: String,
        engine: GameEngine,
        networkEngine: NetworkEngine,
    ): PlayerTeam? {
        val teams = battleRoomPlayerTeams()
        teams.firstOrNull { it.teamId.toString() == playerId }?.let { return it }
        if (playerId == DRAFT_LOCAL_PLAYER_ID) {
            return networkEngine.localPlayerTeam ?: engine.playerTeam
        }
        val draftIndex = draftAiPlayerIndex(playerId) ?: return null
        return teams.firstOrNull { it.teamId == draftIndex }
            ?: teams.getOrNull(draftIndex)
    }

    private fun PlayerTeam.toBattleRoomPlayer(isLocal: Boolean): BattleRoomPlayerSnapshot {
        val isSpectator = isSpectatorTeamColor
        val isAi = isTeamSpectator || isTeamControlledByAI
        val teamIndex = teamColorId.takeIf { it >= 0 } ?: -1
        return BattleRoomPlayerSnapshot(
            id = teamId.toString(),
            name = battleRoomPlayerDisplayName(teamName, isAi, teamId),
            spawnLabel = if (isSpectator) "Spec" else (teamId + 1).toString(),
            teamLabel = if (isSpectator) "-" else teamLabelFor(teamColorId),
            pingLabel = battleRoomPlayerPingLabel(this),
            nameColorIndex = getTeamColorIndex(),
            spawnColorIndex = teamId.takeIf { it >= 0 } ?: -1,
            teamColorIndex = teamIndex,
            isSpectator = isSpectator,
            isReady = isTeamReady,
            isAI = isAi,
            isLocal = isLocal,
            startingUnitsOverride = startingUnitsOverride,
            aiDifficultyOverride = teamAIDifficultyOverride,
        )
    }

    private fun loadLevelInBackground(
        request: SessionMapRequest,
        requestedViewport: Viewport,
        generation: Long,
    ) = withMapLoadEngine {
        val startedAt = System.nanoTime()
        runCatching {
            synchronized(gameLock) {
                if (generation != loadState.mapLoadGeneration) return@synchronized false
                val viewport = requestedViewport.takeIf { it.width > 0 && it.height > 0 } ?: defaultPreloadViewport
                lastViewport = viewport
                val engine = ensureStarted(viewport)
                applyViewport(engine, viewport)
                loadRequestedLevel(engine, request)
                completeMapPreparation(generation, request.path)
            }
        }.onSuccess { published ->
            if (published) logger.info { "Prepared level: ${request.path} (${elapsedMs(startedAt)}ms)" }
        }.onFailure { error ->
            failMapPreparation(generation, error)
            if (loadState.mapLoadGeneration == generation) logger.error(error) { "Level load failed: ${request.path}" }
        }
        Unit
    }

    protected fun loadPendingMap(engine: GameEngine) {
        val staged = loadState
        val request = staged.pendingRequest ?: return
        val loading = staged.begin(request)
        if (loading == staged || !loadStateRef.compareAndSet(staged, loading)) return
        val generation = loading.mapLoadGeneration
        runCatching {
            val sameRoom = request !is SessionMapRequest.BattleRoom || staged.activeRendererBattleRoomConfig == request.config
            if (staged.runningMapPath != request.path || !engine.hasLoadedLevel || !sameRoom) {
                loadRequestedLevel(engine, request)
            }
            completeMapPreparation(generation, request.path)
        }.onFailure { error ->
            failMapPreparation(generation, error)
            logger.error(error) { "Map load failed: ${request.path}" }
        }
    }

    private fun loadRequestedLevel(engine: GameEngine, request: SessionMapRequest) {
        when (request) {
            is SessionMapRequest.Map -> loadMap(engine, request.path)
            is SessionMapRequest.SavedGame -> loadSavedGame(engine, request.path)
            is SessionMapRequest.Replay -> loadReplay(engine, request.path)
            is SessionMapRequest.BattleRoom -> loadBattleRoomMap(engine, request.config)
            is SessionMapRequest.StartedGame -> BattleRoomRuntime.setupGame()
            SessionMapRequest.MenuBackground -> engine.loadMenuBackground()
        }
        check(engine.hasLoadedLevel) { "Level did not load: ${request.path}" }
    }

    protected open fun loadMap(engine: GameEngine, mapPath: String) {
        // Standalone missions create their own teams and use the map's rules. A previous
        // local room must not leave its server flags, teams or income settings active.
        engine.networkEngine?.disconnectNetworking("loading new map")
        engine.remoteMapStream = null
        engine.isStopped = false
        engine.isPaused = false
        engine.currentMapPath = mapPath
        engine.loadGame(true, GameMode.normal)
    }

    protected open fun loadSavedGame(engine: GameEngine, saveName: String) {
        engine.networkEngine?.disconnectNetworking("loading new save")
        engine.isStopped = false
        engine.isPaused = false
        check(engine.gameSaver.loadSaveFile(saveName, false)) {
            "Unable to load saved game: $saveName"
        }
        engine.applyLoadedSinglePlayerFogRules()
    }

    protected open fun loadBattleRoomMap(engine: GameEngine, config: BattleRoomLaunchConfig) {
        engine.currentMapPath = config.room.mapPath
        engine.isStopped = false
        engine.isPaused = false
        engine.minimap?.release()
        val networkEngine = engine.configureLocalBattleRoom(config, "") ?: run {
            if (config.room.isSavedGame) {
                loadSavedGame(engine, config.room.mapPath)
            } else {
                loadMap(engine, config.room.mapPath)
            }
            return
        }

        check(networkEngine.startBattleRoomGame()) { "Unable to start battle room game" }
        BattleRoomRuntime.setupGame()
    }

    protected open fun loadReplay(engine: GameEngine, replayName: String) {
        engine.isGameStarted = false
        engine.isStopped = false
        engine.isPaused = false
        check(engine.replayEngine.loadReplay(replayName)) { "Unable to load replay: $replayName" }
    }

    protected fun elapsedMs(startedAt: Long): Long =
        (System.nanoTime() - startedAt) / 1_000_000L

    protected fun Float.toGameSpeedDelta(): Float =
        (this * 60f).coerceIn(0f, 3f)
}

// Engine team-slot bounds: PlayerTeam.setMaxTeamId rejects < 10, and TEAM_ALLIES is the hard cap.
private const val BATTLE_ROOM_MIN_MAX_PLAYERS: Int = 10
private const val BATTLE_ROOM_MAX_MAX_PLAYERS: Int = 100
