package io.github.rwx.session

import com.corrodinggames.rts.game.PlayerTeam
import com.corrodinggames.rts.game.ai.AIController
import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.GameMode
import java.util.Collections
import java.util.WeakHashMap

internal object LocalBattleRoomRules {
    private val scriptedRooms = Collections.synchronizedMap(WeakHashMap<GameEngine, Boolean>())

    fun set(engine: GameEngine, useMapRules: Boolean) {
        scriptedRooms[engine] = useMapRules
    }

    fun appliesTo(engine: GameEngine): Boolean = scriptedRooms[engine] == true
}

internal fun GameEngine.configureLocalScenarioTeams(resetTeamGroups: Boolean = true) {
    for (teamId in 1..7) {
        val team = PlayerTeam.getTeamByIndex(teamId) ?: AIController(teamId).apply { teamName = "AI" }
        if (resetTeamGroups) team.teamColorId = teamId
        networkEngine.a(team)
    }
    networkEngine.updateAiTeamNames()
}

internal fun GameEngine.loadWithLocalBattleRoomRules(
    startGame: Boolean,
    fromSave: Boolean,
    mode: GameMode,
    load: (Boolean, GameMode) -> Unit,
) {
    val network = networkEngine
    if (fromSave || replayEngine.isReplaying() || !network.singleplayerServer || !LocalBattleRoomRules.appliesTo(this)) {
        load(startGame, mode)
        return
    }
    val settings = network.roomSettings.clone()
    configureLocalScenarioTeams(resetTeamGroups = false)
    val wasNetworkActive = network.networkGameActive
    network.networkGameActive = false
    try {
        load(false, GameMode.normalSave)
    } finally {
        if (hasLoadedLevel) settings.randomSeed = globalSeed
        network.roomSettings = settings
        network.networkGameActive = wasNetworkActive && !hasLoadedLevel
    }
    if (!hasLoadedLevel) return
    applyLoadedSinglePlayerFogRules()
    PlayerTeam.getTeams().forEach { team ->
        if (settings.startingCredits != 0) team.credits = network.k().toDouble()
        team.isTeamConnectionActive = settings.sharedControl
    }
    if (!GameEngine.isDedicatedServer() && mode != GameMode.normalSave) replayEngine.startRecordingIfEnabled(fromSave)
}
