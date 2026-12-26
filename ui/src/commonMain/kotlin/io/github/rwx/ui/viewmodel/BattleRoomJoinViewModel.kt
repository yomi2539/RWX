package io.github.rwx.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.rwx.app.BATTLE_ROOM_JOIN_POLL_INTERVAL_MS
import io.github.rwx.app.BattleRoomJoinPollResult
import io.github.rwx.app.battleRoomJoinPollResult
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.session.BattleRoomJoinState
import io.github.rwx.session.BattleRoomSnapshot
import io.github.rwx.session.GameSession
import io.github.rwx.ui.model.LoadingDialogHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration.Companion.milliseconds

class BattleRoomJoinViewModel(
    private val gameSession: GameSession,
    private val loadingDialogViewModel: LoadingDialogViewModel,
    private val onStarted: () -> Unit,
    private val onConnected: (BattleRoomSnapshot?) -> Unit,
    private val onFailed: (String) -> Unit,
    launchMonitor: ((suspend () -> Unit) -> Job)? = null,
) : ViewModel() {
    private val launchMonitor =
        launchMonitor ?: { work: suspend () -> Unit -> viewModelScope.launch(Dispatchers.IO) { work() } }
    private var pendingJoin: PendingBattleRoomJoin? = null
    private val observation = AtomicReference<JoinObservation?>(null)
    private var monitorJob: Job? = null
    private var loadingHandle: LoadingDialogHandle? = null
    var onSettled: (Boolean) -> Unit = {}

    val isPending: Boolean
        get() = pendingJoin != null

    fun start(
        address: String,
        roomLabel: String,
        failurePrefix: String,
        requestJoin: () -> Unit,
    ) {
        val trimmedAddress = address.trim()
        if (trimmedAddress.isBlank()) return
        clearPending()
        hideLoading()
        runCatching {
            val joinToken = "$trimmedAddress:${System.nanoTime()}"
            onStarted()
            observation.set(JoinObservation(joinToken))
            pendingJoin = PendingBattleRoomJoin(
                token = joinToken,
                address = trimmedAddress,
                roomLabel = roomLabel,
                failurePrefix = failurePrefix,
                startedAtNanos = System.nanoTime(),
            )
            monitorJob = launchMonitor {
                monitor(
                    token = joinToken,
                    requestJoin = requestJoin,
                    failurePrefix = failurePrefix,
                )
            }
            loadingHandle = loadingDialogViewModel.showCircular(
                title = I18n.multiplayer.joiningRoom(),
                message = I18n.multiplayer.connectingTo(roomLabel),
            ) {
                if (pendingJoin?.token == joinToken) {
                    clearPending()
                    hideLoading()
                    gameSession.cancelBattleRoomJoin()
                    onSettled(false)
                }
            }
        }.onFailure { error ->
            clearPending()
            hideLoading()
            logger.warn(error) { "Battle room join failed" }
            onFailed("$failurePrefix: ${error.message ?: error.javaClass.simpleName}")
            onSettled(false)
        }
    }

    fun drive(nowNanos: Long = System.nanoTime()) {
        val pending = pendingJoin ?: return
        val latest = observation.get()?.takeIf { it.token == pending.token }
        val latestProbe = latest?.probe
        val joinState = latestProbe?.joinState ?: BattleRoomJoinState.Connecting
        val joinError = (joinState as? BattleRoomJoinState.Failed)?.message
        when (
            battleRoomJoinPollResult(
                startedAtNanos = pending.startedAtNanos,
                nowNanos = nowNanos,
                hasBattleRoomSnapshot = latestProbe?.hasJoinedSnapshot == true,
                joinState = joinState,
            )
        ) {
            BattleRoomJoinPollResult.Connecting -> Unit
            BattleRoomJoinPollResult.Connected -> {
                clearPending()
                hideLoading()
                onConnected(latestProbe?.snapshot)
                onSettled(true)
            }

            BattleRoomJoinPollResult.Failed -> {
                fail("${pending.failurePrefix}: ${joinError ?: "connection failed"}")
            }

            BattleRoomJoinPollResult.Cancelled -> {
                clearPending()
                hideLoading()
                onSettled(false)
            }

            BattleRoomJoinPollResult.TimedOut -> {
                fail("${pending.failurePrefix}: connection timed out")
            }
        }
    }

    fun handleBattleRoomClosed() {
        if (pendingJoin == null) return
        clearPending()
        gameSession.cancelBattleRoomJoin()
        hideLoading()
        onSettled(false)
    }

    private suspend fun monitor(
        token: String,
        requestJoin: () -> Unit,
        failurePrefix: String,
    ) {
        if (observation.get()?.token != token) return
        runCatching {
            gameSession.cancelBattleRoomJoin()
            requestJoin()
        }.onFailure { error ->
            logger.warn(error) { "Battle room join request failed" }
            observation.updateAndGet { current ->
                if (current?.token == token) current.copy(probe = PendingBattleRoomJoinProbe(
                    joinState = BattleRoomJoinState.Failed("$failurePrefix: ${error.message ?: error.javaClass.simpleName}")
                )) else current
            }
            return
        }
        while (observation.get()?.token == token) {
            val snapshot = gameSession.currentBattleRoom()
            val joinState = gameSession.battleRoomJoinState
            val probe = PendingBattleRoomJoinProbe(
                snapshot = snapshot,
                joinState = joinState,
            )
            observation.updateAndGet { current ->
                if (current?.token == token) current.copy(probe = probe) else current
            }
            if (joinState is BattleRoomJoinState.Failed || joinState == BattleRoomJoinState.Cancelled ||
                (probe.hasJoinedSnapshot && joinState == BattleRoomJoinState.Connected)) {
                return
            }
            delay(BATTLE_ROOM_JOIN_POLL_INTERVAL_MS.milliseconds)
        }
    }

    private fun fail(message: String) {
        clearPending()
        gameSession.cancelBattleRoomJoin()
        hideLoading()
        onFailed(message)
        onSettled(false)
    }

    private fun hideLoading() {
        val handle = loadingHandle
        loadingHandle = null
        handle?.let(loadingDialogViewModel::hide)
    }

    override fun onCleared() {
        clearPending(); hideLoading()
    }

    private fun clearPending() {
        pendingJoin = null
        observation.set(null)
        monitorJob?.cancel()
        monitorJob = null
    }
}

private data class PendingBattleRoomJoin(
    val token: String,
    val address: String,
    val roomLabel: String,
    val failurePrefix: String,
    val startedAtNanos: Long,
)

private data class PendingBattleRoomJoinProbe(
    val snapshot: BattleRoomSnapshot? = null,
    val joinState: BattleRoomJoinState = BattleRoomJoinState.Connecting,
) {
    val hasJoinedSnapshot: Boolean get() = snapshot?.players?.isNotEmpty() == true
}

private data class JoinObservation(
    val token: String,
    val probe: PendingBattleRoomJoinProbe = PendingBattleRoomJoinProbe(),
)
