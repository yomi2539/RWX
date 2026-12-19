package io.github.rwx.session

/** A single player slot row in the battle-room table. */
data class BattleRoomPlayerSnapshot(
    val id: String,
    val name: String,
    /** Spawn point label, e.g. "1".."10", or the spectator marker. */
    val spawnLabel: String,
    /** Ally-team label, e.g. "A".."J". */
    val teamLabel: String,
    /** Ping text, e.g. "50"; blank for local player and AIs. */
    val pingLabel: String = "",
    /** Player color index (RW team palette); -1 uses the default text color. */
    val nameColorIndex: Int = -1,
    /** Spawn-point index used only to tint the spawn cell; -1 for spectators. */
    val spawnColorIndex: Int = -1,
    /** Team index used only to tint the team cell; -1 uses the default color. */
    val teamColorIndex: Int = -1,
    val isSpectator: Boolean = false,
    /** A not-ready player is shown dimmed. */
    val isReady: Boolean = true,
    val isAI: Boolean = false,
    val isLocal: Boolean = false,
    /** Per-player starting-units override; null = use room default. */
    val startingUnitsOverride: Int? = null,
    /** Per-player AI-difficulty override; null = use room default. */
    val aiDifficultyOverride: Int? = null,
)

