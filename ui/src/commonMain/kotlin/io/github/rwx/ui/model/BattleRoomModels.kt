package io.github.rwx.ui.model

import io.github.rwx.session.BattleRoomPlayerSnapshot
import io.github.rwx.session.MultiplayerChatSnapshot
import androidx.compose.ui.graphics.Color

/** The room map/info shown in the left panel. */
data class BattleRoomInfo(
    val mapName: String,
    val mapTypeLabel: String,
    val detailLines: List<String> = emptyList(),
    val mapPreviewAssetPath: String? = null,
    val rwxModeLabel: String? = null,
    val rwxCompatibilityLabel: String? = null,
    val mapAssetPath: String? = null,
)

/** Full battle-room presentation model. */
data class BattleRoomModel(
    val info: BattleRoomInfo,
    val players: List<BattleRoomPlayerSnapshot>,
    val chatLines: List<MultiplayerChatSnapshot>,
    val isHost: Boolean,
    val revision: Long = 0,
    val mapRevision: Long = 0,
    val isAvailable: Boolean = true,
    val canInviteSteamFriends: Boolean = false,
) {
    fun canConfigurePlayer(playerId: String): Boolean = isAvailable && playerId.isNotBlank() &&
        players.any { (val id, val isLocal) -> id == playerId && (isHost || isLocal) }

    /** Background player/chat updates keep a room's identity; explicit room transitions invalidate actions. */
    internal fun resolveAction(requestRevision: Long, action: BattleRoomAction): BattleRoomAction? {
        if (requestRevision != revision) return null
        if (action == BattleRoomAction.Back) return action
        if (!isAvailable) return null
        return when (action) {
            BattleRoomAction.InviteSteamFriends -> action.takeIf { isHost && canInviteSteamFriends }
            BattleRoomAction.SelectMap, BattleRoomAction.OpenOptions, BattleRoomAction.Start, BattleRoomAction.AddAI -> action.takeIf { isHost }
            is BattleRoomAction.SelectPlayer -> action.takeIf { canConfigurePlayer(it.playerId) }
            is BattleRoomAction.ConfigurePlayers -> {
                val ids = action.playerIds.distinct()
                if (!isHost || ids.isEmpty() || ids.any { !canConfigurePlayer(it) }) null
                else {
                    val targets = ids.filter { id ->
                        action.operation != BattleRoomPlayerOperation.Remove || players.none { it.id == id && it.isLocal }
                    }
                    action.copy(playerIds = targets).takeIf { targets.isNotEmpty() }
                }
            }
            is BattleRoomAction.SendChat -> action.message.trim().takeIf { it.isNotEmpty() }?.let { BattleRoomAction.SendChat(it) }
            BattleRoomAction.Back -> action
        }
    }
}

sealed interface BattleRoomAction {
    data object InviteSteamFriends : BattleRoomAction
    data object Back : BattleRoomAction

    /** Host: open the map-select screen. */
    data object SelectMap : BattleRoomAction

    /** Host: open the game-options dialog. */
    data object OpenOptions : BattleRoomAction

    /** Host: start the game. */
    data object Start : BattleRoomAction

    /** Host: add an AI player. */
    data object AddAI : BattleRoomAction

    /** Open a specific player's config dialog (host or self). */
    data class SelectPlayer(val playerId: String) : BattleRoomAction

    /** Host: apply one operation to the selected players. */
    data class ConfigurePlayers(val playerIds: List<String>, val operation: BattleRoomPlayerOperation) : BattleRoomAction

    /** Send a chat message / command. */
    data class SendChat(val message: String) : BattleRoomAction
}

enum class BattleRoomPlayerOperation {
    Remove,
    SetTeam,
    OverrideStartingUnits,
}

sealed interface BattleRoomOutcome {
    data object InviteSteamFriends : BattleRoomOutcome
    data object Close : BattleRoomOutcome
    data object StartGame : BattleRoomOutcome
    data object OpenMapSelect : BattleRoomOutcome
    data object OpenGameOptions : BattleRoomOutcome
    data class OpenPlayerConfig(val playerId: String) : BattleRoomOutcome
    data class OpenPlayersConfig(val playerIds: List<String>, val operation: BattleRoomPlayerOperation) : BattleRoomOutcome
    data object AddAI : BattleRoomOutcome
    data class SendChat(val message: String) : BattleRoomOutcome
}


object BattleRoomNavigation {
    fun outcomeFor(action: BattleRoomAction): BattleRoomOutcome = when (action) {
        BattleRoomAction.InviteSteamFriends -> BattleRoomOutcome.InviteSteamFriends
        BattleRoomAction.Back -> BattleRoomOutcome.Close
        BattleRoomAction.SelectMap -> BattleRoomOutcome.OpenMapSelect
        BattleRoomAction.OpenOptions -> BattleRoomOutcome.OpenGameOptions
        BattleRoomAction.Start -> BattleRoomOutcome.StartGame
        BattleRoomAction.AddAI -> BattleRoomOutcome.AddAI
        is BattleRoomAction.SelectPlayer -> BattleRoomOutcome.OpenPlayerConfig(action.playerId)
        is BattleRoomAction.ConfigurePlayers -> BattleRoomOutcome.OpenPlayersConfig(action.playerIds, action.operation)
        is BattleRoomAction.SendChat -> BattleRoomOutcome.SendChat(action.message)
    }
}

/**
 * RW team-color palette (green, red, blue, yellow, cyan, white, dark, pink, orange, purple), used to
 * tint player name / spawn / team cells by index. Out-of-range or negative indices use the supplied
 * fallback so spectators and default-colored players keep the theme's text color.
 */
object BattleRoomTeamColors {
    private val palette: List<Color> = listOf(
        Color(0xFF4CAF50), Color(0xFFE64545), Color(0xFF5C8AED), Color(0xFFE2C541),
        Color(0xFF46C5C5), Color(0xFFEEF1F4), Color(0xFF8A8F96), Color(0xFFE667B0),
        Color(0xFFE8923C), Color(0xFF9B6BD0),
    )

    fun colorFor(index: Int, fallback: Color): Color = palette.getOrNull(index) ?: fallback
}

fun battleRoomChatColorIndexFor(line: MultiplayerChatSnapshot, players: List<BattleRoomPlayerSnapshot>): Int? {
    // Prefer the team color the engine attached to the message; fall back to matching the author
    // name against the current players (covers locally-echoed lines that carry no index).
    line.teamColorIndex.takeIf { it >= 0 }?.let { return it }
    val author = line.text.substringBefore(":", missingDelimiterValue = "")
        .trim()
        .takeIf { it.isNotEmpty() }
        ?: return null
    return players.firstOrNull { it.name == author }
        ?.nameColorIndex
        ?.takeIf { it >= 0 }
}
