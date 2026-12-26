package io.github.rwx.app

import com.corrodinggames.rts.gameFramework.network.GameRoomSettings
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.session.BattleRoomPlayerSnapshot
import io.github.rwx.session.GameSession
import io.github.rwx.session.resolveBattleRoomPlayerSnapshot
import io.github.rwx.ui.viewmodel.DialogViewModel
import io.github.rwx.ui.model.*

internal class BattleRoomAdminController(
    private val currentRoomRevision: () -> Long,
    private val gameSession: GameSession,
    private val dialogViewModel: DialogViewModel,
    private val updateBattleRoomFromNetwork: () -> Unit,
    private val showUnavailableDialog: (String) -> Unit,
) {
    fun inviteSteamFriends() {
        if (!gameSession.inviteSteamFriends()) showUnavailableDialog(I18n.steam.inviteRequiresHost())
    }

    fun addAiToBattleRoom() {
        if (gameSession.currentBattleRoom() == null) {
            showUnavailableDialog(I18n.battleroom.admin.addAiRequires())
            return
        }
        runCatching {
            check(gameSession.addBattleRoomAi(1)) { "Game session rejected add AI request" }
            updateBattleRoomFromNetwork()
        }.onFailure { error ->
            logger.warn(error) { "Add AI failed" }
            showUnavailableDialog(I18n.battleroom.admin.addAiFailed(error.message ?: error.javaClass.simpleName))
        }
    }

    fun showBattleRoomOptionsDialog() {
        val snapshot = gameSession.currentBattleRoom()
        val initialOptions = snapshot?.room?.options
        if (initialOptions == null || !snapshot.isHost) {
            showUnavailableDialog(I18n.battleroom.admin.optionsRequires())
            return
        }
        val revision = currentRoomRevision()
        dialogViewModel.show(
            Dialog(
                title = I18n.battleroom.options(),
                message = I18n.battleroom.admin.optionsHint(),
                form = battleRoomOptionsForm(
                    initialOptions,
                    maxPlayers = gameSession.currentBattleRoom()?.maxPlayers ?: DEFAULT_MAX_PLAYERS,
                    useMapRules = gameSession.loadState.activeRendererBattleRoomConfig?.useMapRules == true,
                ),
                buttons = listOf(
                    DialogButton(I18n.mods.apply(), onFormPress = ::applyBattleRoomOptionsForm),
                    DialogButton(I18n.common.cancel()),
                ),
                scrollableForm = true,
                compactOnAndroid = true,
            ),
            isValid = { currentRoomRevision() == revision && gameSession.currentBattleRoom(refreshNetworkStatus = false)?.isHost == true },
        )
    }

    fun showPlayerConfigDialog(playerId: String) {
        val snapshot = gameSession.currentBattleRoom()
        val player = snapshot?.players
            ?.let { players -> resolveBattleRoomPlayerSnapshot(playerId, players) }
        if (player == null || (!snapshot.isHost && !player.isLocal)) {
            showUnavailableDialog(I18n.battleroom.admin.playerRequires())
            return
        }
        val revision = currentRoomRevision()
        val canKick = snapshot.isHost && !player.isLocal
        val buttons = buildList {
            add(
                DialogButton(
                    I18n.mods.apply(),
                    onFormPress = { values ->
                        runCatching {
                            val spawn = values["spawn"]?.toIntOrNull()
                            val team = values["team"]?.toIntOrNull()
                            val startingUnits = values["startingUnits"]?.toIntOrNull()
                            val aiDifficulty = values["aiDifficulty"]?.toIntOrNull()
                            check(
                                gameSession.configureBattleRoomPlayer(
                                    player.id, spawn, team, startingUnits, aiDifficulty,
                                )
                            ) {
                                "Game session rejected player config request"
                            }
                            updateBattleRoomFromNetwork()
                        }.onFailure { error ->
                            logger.warn(error) { "Apply player config failed" }
                            showUnavailableDialog(
                                I18n.battleroom.admin.applyPlayerFailed(error.message ?: error.javaClass.simpleName),
                            )
                        }
                    },
                ),
            )
            if (canKick) {
                add(DialogButton(if (player.isAI) I18n.battleroom.admin.removeAi() else I18n.battleroom.admin.kick()) { kickBattleRoomPlayer(player.id) })
            }
            add(DialogButton(I18n.common.cancel()))
        }
        dialogViewModel.show(
            Dialog(
                title = I18n.battleroom.admin.playerTitle(),
                message = I18n.battleroom.admin.playerHint(),
                form = playerConfigForm(player, snapshot.room.options, isHost = snapshot.isHost),
                buttons = buttons,
                compactOnAndroid = true,
            ),
            isValid = {
                val current = gameSession.currentBattleRoom(refreshNetworkStatus = false)
                val member = current?.players?.let { resolveBattleRoomPlayerSnapshot(player.id, it) }
                currentRoomRevision() == revision && current?.isHost == snapshot.isHost && member != null &&
                    member.isLocal == player.isLocal && (current.isHost || member.isLocal)
            },
        )
    }

    fun showPlayersConfigDialog(playerIds: List<String>, operation: BattleRoomPlayerOperation) {
        val snapshot = gameSession.currentBattleRoom()
        val ids = playerIds.distinct()
        val members = snapshot?.players?.associateBy { it.id }.orEmpty()
        if (snapshot?.isHost != true || ids.isEmpty() || ids.any { it !in members }) {
            showUnavailableDialog(I18n.battleroom.batch.requiresHost())
            return
        }
        val players = ids.map { members.getValue(it) }
            .filter { operation != BattleRoomPlayerOperation.Remove || !it.isLocal }
        if (players.isEmpty()) return
        val revision = currentRoomRevision()
        val title = when (operation) {
            BattleRoomPlayerOperation.Remove -> I18n.battleroom.batch.remove()
            BattleRoomPlayerOperation.SetTeam -> I18n.battleroom.batch.setTeam()
            BattleRoomPlayerOperation.OverrideStartingUnits -> I18n.battleroom.options.overrideStartingUnits()
        }
        fun targetsAreValid(): Boolean {
            val current = gameSession.currentBattleRoom(refreshNetworkStatus = false)
            return currentRoomRevision() == revision && current?.isHost == true && players.all { player ->
                current.players.any { it.id == player.id && it.isLocal == player.isLocal }
            }
        }
        dialogViewModel.show(
            Dialog(
                title = title,
                message = if (operation == BattleRoomPlayerOperation.Remove) {
                    I18n.battleroom.batch.removeHint(players.size)
                } else I18n.battleroom.batch.selected(players.size),
                listItems = players.map { DialogListItem(it.name, it.nameColorIndex) },
                form = batchPlayerConfigForm(players, operation),
                buttons = listOf(
                    DialogButton(
                        if (operation == BattleRoomPlayerOperation.Remove) title else I18n.mods.apply(),
                        onFormPress = { values ->
                            if (targetsAreValid()) applyPlayersConfig(players, operation, values, revision)
                        },
                    ),
                    DialogButton(I18n.common.cancel()),
                ),
                scrollableMessage = true,
                dismissButtonIndex = 1,
            ),
            isValid = ::targetsAreValid,
        )
    }

    private fun applyPlayersConfig(
        players: List<BattleRoomPlayerSnapshot>,
        operation: BattleRoomPlayerOperation,
        values: Map<String, String>,
        revision: Long,
    ) {
        val failures = players.filter { player ->
            !runCatching {
                val current = gameSession.currentBattleRoom(refreshNetworkStatus = false)
                check(currentRoomRevision() == revision && current?.isHost == true) { "Player operation requires room host" }
                val member = current.players.firstOrNull { it.id == player.id }
                check(member != null && member.isLocal == player.isLocal) { "Selected player is no longer available" }
                val applied = when (operation) {
                    BattleRoomPlayerOperation.Remove -> !member.isLocal && gameSession.kickBattleRoomPlayer(player.id)
                    BattleRoomPlayerOperation.SetTeam -> gameSession.configureBattleRoomPlayer(
                        player.id, spawn = null, team = values.getValue("team").toInt(),
                    )
                    BattleRoomPlayerOperation.OverrideStartingUnits -> gameSession.configureBattleRoomPlayer(
                        player.id, spawn = null, team = null, startingUnits = values.getValue("startingUnits").toInt(),
                    )
                }
                check(applied) { "Game session rejected selected player operation" }
                true
            }.onFailure { error ->
                logger.warn(error) { "Apply selected player operation failed: $operation" }
            }.getOrDefault(false)
        }
        updateBattleRoomFromNetwork()
        if (failures.isNotEmpty()) {
            showUnavailableDialog(I18n.battleroom.batch.failed(failures.joinToString { it.name }))
        }
    }

    private fun kickBattleRoomPlayer(playerId: String) {
        runCatching {
            check(gameSession.kickBattleRoomPlayer(playerId)) { "Game session rejected kick request" }
            updateBattleRoomFromNetwork()
        }.onFailure { error ->
            logger.warn(error) { "Kick player failed" }
            showUnavailableDialog(I18n.battleroom.admin.kickFailed(error.message ?: error.javaClass.simpleName))
        }
    }

    fun sendBattleRoomChatMessage(message: String) {
        val text = message.trim()
        if (text.isBlank()) return
        if (gameSession.currentBattleRoom() == null) {
            showUnavailableDialog(I18n.battleroom.admin.chatRequires())
            return
        }
        runCatching {
            check(gameSession.sendBattleRoomMessage(text)) { "Game session rejected chat request" }
        }.onFailure { error ->
            logger.warn(error) { "Send battle room chat failed" }
            showUnavailableDialog(I18n.battleroom.admin.chatFailed(error.message ?: error.javaClass.simpleName))
        }
    }

    private fun applyBattleRoomOptionsForm(values: Map<String, String>) {
        val base = gameSession.currentBattleRoom()?.room?.options ?: GameRoomSettings()
        val options = values.toGameRoomSettings(base)
        val layout = values["teamLayout"]?.toBattleRoomTeamLayoutOrNull()
        if (gameSession.currentBattleRoom() == null) {
            showUnavailableDialog(I18n.battleroom.admin.optionsRequires())
            return
        }
        runCatching {
            check(gameSession.applyBattleRoomOptions(options)) {
                "Game session rejected battle room options"
            }
            values["maxPlayers"]?.toIntOrNull()?.let { maxPlayers ->
                gameSession.setBattleRoomMaxPlayers(maxPlayers)
            }
            layout?.let {
                check(gameSession.applyBattleRoomTeamLayout(it)) {
                    "Game session rejected team layout request"
                }
            }
            updateBattleRoomFromNetwork()
        }.onFailure { error ->
            logger.warn(error) { "Apply battle room options failed" }
            showUnavailableDialog(I18n.battleroom.admin.applyOptionsFailed(error.message ?: error.javaClass.simpleName))
        }
    }
}
