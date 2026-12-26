package io.github.rwx.session

sealed interface SessionMapRequest {
    val path: String

    data class Map(override val path: String) : SessionMapRequest
    data class SavedGame(override val path: String) : SessionMapRequest
    data class Replay(override val path: String) : SessionMapRequest
    data class BattleRoom(val config: BattleRoomLaunchConfig) : SessionMapRequest {
        override val path: String get() = config.room.mapPath
    }
    data class StartedGame(override val path: String) : SessionMapRequest
    data object MenuBackground : SessionMapRequest {
        override val path: String = "<menu-background>"
    }
}

sealed interface MapPreparation {
    data object Idle : MapPreparation
    data class Loading(val request: SessionMapRequest) : MapPreparation
    data class Ready(val request: SessionMapRequest) : MapPreparation
    data class Failed(val request: SessionMapRequest, val error: Throwable) : MapPreparation
}

/** Pending requests and published load outcomes are changed in the same atomic snapshot. */
data class SessionLoadState(
    val pendingRequest: SessionMapRequest? = null,
    val activeRendererBattleRoomConfig: BattleRoomLaunchConfig? = null,
    val runningMapPath: String? = null,
    val preparation: MapPreparation = MapPreparation.Idle,
    val mapLoadGeneration: Long = 0L,
) {
    init {
        require(pendingRequest == null || pendingRequest is SessionMapRequest.Map || pendingRequest is SessionMapRequest.BattleRoom)
    }

    val pendingMapPath: String? get() = pendingRequest?.path
    val pendingRendererBattleRoomConfig: BattleRoomLaunchConfig?
        get() = (pendingRequest as? SessionMapRequest.BattleRoom)?.config
    val asyncMapLoadInProgress: Boolean get() = preparation is MapPreparation.Loading
    val asyncMapLoadPath: String?
        get() = when (val phase = preparation) {
            is MapPreparation.Loading -> phase.request.path
            is MapPreparation.Failed -> phase.request.path
            is MapPreparation.Idle, is MapPreparation.Ready -> null
        }
    val asyncMapLoadError: Throwable? get() = (preparation as? MapPreparation.Failed)?.error
    val menuBackgroundActive: Boolean
        get() = (preparation as? MapPreparation.Ready)?.request == SessionMapRequest.MenuBackground

    fun queue(request: SessionMapRequest?): SessionLoadState {
        if (request != null && pendingRequest == request && preparation !is MapPreparation.Failed) return this
        return copy(
            pendingRequest = request,
            activeRendererBattleRoomConfig = activeRendererBattleRoomConfig.takeUnless { request is SessionMapRequest.Map },
            preparation = MapPreparation.Idle,
            mapLoadGeneration = mapLoadGeneration + 1,
        )
    }

    /** A same-path replay, saved game or room with different options is a different request. */
    fun begin(request: SessionMapRequest, clearRunningMap: Boolean = false): SessionLoadState {
        if ((preparation as? MapPreparation.Loading)?.request == request) return this
        return copy(
            pendingRequest = request.takeIf { it is SessionMapRequest.Map || it is SessionMapRequest.BattleRoom },
            activeRendererBattleRoomConfig = activeRendererBattleRoomConfig.takeIf { request is SessionMapRequest.StartedGame },
            runningMapPath = runningMapPath.takeUnless { clearRunningMap },
            preparation = MapPreparation.Loading(request),
            mapLoadGeneration = mapLoadGeneration + 1,
        )
    }

    fun complete(generation: Long, mapPath: String): SessionLoadState {
        val loading = preparation as? MapPreparation.Loading ?: return this
        if (generation != mapLoadGeneration) return this
        return copy(
            pendingRequest = pendingRequest.takeUnless { it == loading.request },
            activeRendererBattleRoomConfig = when (val request = loading.request) {
                is SessionMapRequest.BattleRoom -> request.config
                is SessionMapRequest.StartedGame -> activeRendererBattleRoomConfig
                else -> null
            },
            runningMapPath = mapPath,
            preparation = MapPreparation.Ready(loading.request),
        )
    }

    fun fail(generation: Long, error: Throwable): SessionLoadState {
        val loading = preparation as? MapPreparation.Loading ?: return this
        if (generation != mapLoadGeneration) return this
        return copy(
            pendingRequest = pendingRequest.takeUnless { it == loading.request },
            preparation = MapPreparation.Failed(loading.request, error),
        )
    }

    fun clearPending(): SessionLoadState {
        val request = pendingRequest ?: return this
        return if ((preparation as? MapPreparation.Loading)?.request == request) {
            copy(pendingRequest = null, preparation = MapPreparation.Idle, mapLoadGeneration = mapLoadGeneration + 1)
        } else copy(pendingRequest = null)
    }

    fun stopMenuBackground(): SessionLoadState = if (menuBackgroundActive) copy(preparation = MapPreparation.Idle) else this

    fun adopt(mapPath: String): SessionLoadState = copy(
        pendingRequest = null,
        runningMapPath = mapPath,
        preparation = MapPreparation.Ready(SessionMapRequest.StartedGame(mapPath)),
        mapLoadGeneration = mapLoadGeneration + 1,
    )

    fun discard(): SessionLoadState = SessionLoadState(mapLoadGeneration = mapLoadGeneration + 1)
}
