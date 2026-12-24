package io.github.rwx.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.rwx.PlatformStorage
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.p2p.P2PLobbyService
import io.github.rwx.p2p.PreparedP2PPeer
import io.github.rwx.p2p.transfer.*
import io.github.rwx.session.GameSession
import io.github.rwx.session.launchOnIO
import io.github.rwx.ui.model.Dialog
import io.github.rwx.ui.model.DialogButton
import io.github.rwx.ui.model.DialogTextInput
import io.github.rwx.ui.model.LoadingDialogHandle
import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

private const val STALE_JOIN_GRACE_NANOS = 60_000_000_000L

class P2PJoinPreparationViewModel(
    private val game: GameSession,
    private val storage: () -> PlatformStorage,
    private val joining: BattleRoomJoinViewModel,
    private val loading: LoadingDialogViewModel,
    private val dialogs: DialogViewModel,
    private val showError: (String) -> Unit,
) : ViewModel() {
    @Volatile
    private var closed = false

    private class Attempt(val roomId: String, val label: String) {
        @Volatile
        var peer: PreparedP2PPeer? = null

        @Volatile
        var transfer: RoomModTransfer.Join? = null

        @Volatile
        var job: Job? = null

        @Volatile
        var handedOff = false
        var joined = false

        @Volatile
        var joinedAtNanos = 0L
        var error: String? = null
        val cancelled = AtomicBoolean()
        val cleaning = AtomicBoolean()
        var deadline = System.nanoTime() + 1_800_000_000_000L
    }

    private data class Progress(val message: String, val fraction: Float? = null)

    private val lobby by lazy { P2PLobbyService.getInstance() }
    private val transfersDelegate = lazy { RoomModTransfer(game, storage, lobby) }
    private val transfers by transfersDelegate
    private var hosting = false
    private var hostingJob: Job? = null
    private var active: Attempt? = null
    private var loadingHandle: LoadingDialogHandle? = null
    private val progress = AtomicReference<Progress?>()
    private val events = ConcurrentLinkedQueue<() -> Unit>()

    fun join(roomId: String, label: String) {
        if (closed) return
        if (active != null || joining.isPending || game.isNetworkMultiplayerActive() || !TransferOperation.acquire()) {
            showError(I18n.multiplayer.modTransfer.busy())
            return
        }
        val attempt = Attempt(roomId, label)
        active = attempt
        loadingHandle =
            loading.showCircular(I18n.multiplayer.modTransfer.title(), I18n.multiplayer.modTransfer.connecting()) {
                cancel(attempt)
            }
        attempt.job = viewModelScope.launch(Dispatchers.IO) {
            try {
                val peer = lobby.preparePeer(roomId)
                attempt.peer = peer
                ensureActive()
                if (peer.room.hasMods) prepareTransfer(attempt, peer)
                ensureActive()
                val address = lobby.connectPreparedPeer(peer)
                attempt.handedOff = true
                events += {
                    if (active === attempt && !attempt.cancelled.get()) {
                        loadingHandle?.let(loading::hide)
                        loadingHandle = null
                        joining.start(address, label, I18n.multiplayer.unableToJoinP2pRoom()) {
                            check(game.joinBattleRoom(address, null, p2pSession = true))
                        }
                    }
                }
            } catch (error: Exception) {
                if (error !is CancellationException || error is TimeoutCancellationException) {
                    logger.warn(error) { "P2P room join failed for $roomId: ${error.javaClass.simpleName}: ${error.message}" }
                    val code = (error as? TransferException)?.code?.name ?: "CONNECTION_FAILED"
                    val detail = error.message?.takeIf { it.isNotBlank() && it != code }?.take(200)
                    attempt.error = I18n.multiplayer.modTransfer.failed(if (detail == null) code else "$code: $detail")
                }
            } finally {
                if (!attempt.handedOff) cleanup(attempt)
            }
        }
    }

    private suspend fun prepareTransfer(attempt: Attempt, peer: PreparedP2PPeer) {
        val transfer = transfers.beginJoin(attempt.roomId)
        attempt.transfer = transfer
        transfer.prepare(peer, object : ModTransferPreparationCallbacks {
            override fun checkActive() = checkDeadline(attempt)

            override suspend fun confirmManualJoin(): Boolean =
                ask(attempt, I18n.multiplayer.modTransfer.manual(), I18n.multiplayer.modTransfer.joinPrepared())

            override suspend fun confirmHost(fingerprint: String): Boolean =
                ask(
                    attempt,
                    I18n.multiplayer.modTransfer.trust(fingerprint.chunked(8).joinToString(" ")),
                    I18n.common.ok()
                )

            override suspend fun requestPassword(): String? = askPassword(attempt)

            override fun updateProgress(progress: ModTransferPreparationProgress) {
                val update = when (progress) {
                    ModTransferPreparationProgress.Checking -> Progress(I18n.multiplayer.modTransfer.checking())
                    ModTransferPreparationProgress.Waiting -> Progress(I18n.multiplayer.modTransfer.waiting())
                    is ModTransferPreparationProgress.Downloading -> Progress(
                        "${I18n.multiplayer.modTransfer.downloading()} ${progress.completedBytes / 1024} / ${progress.totalBytes / 1024} KiB",
                        if (progress.totalBytes == 0L) null else progress.completedBytes.toFloat() / progress.totalBytes,
                    )

                    is ModTransferPreparationProgress.Loading -> Progress(
                        progress.status?.text?.ifBlank { null } ?: I18n.multiplayer.modTransfer.loading(),
                        progress.status?.progress,
                    )
                }
                this@P2PJoinPreparationViewModel.progress.set(update)
            }
        })
    }

    private suspend fun ask(attempt: Attempt, message: String, confirm: String): Boolean {
        val answer = CompletableDeferred<Boolean>()
        val started = System.nanoTime()
        events += {
            if (active !== attempt || attempt.cancelled.get()) answer.complete(false)
            else {
                val suspension = loading.suspendCurrent()
                dialogs.show(
                    Dialog(
                        I18n.multiplayer.modTransfer.trustTitle(), message,
                        buttons = listOf(
                            DialogButton(I18n.common.cancel(), onPress = { answer.complete(false) }),
                            DialogButton(confirm, onPress = { answer.complete(true) })
                        ), dismissButtonIndex = 0
                    ),
                    isValid = { active === attempt && !attempt.cancelled.get() })
                answer.invokeOnCompletion { events += { suspension?.let(loading::resume) } }
            }
        }
        return answer.await().also { attempt.deadline += System.nanoTime() - started }
    }

    private suspend fun askPassword(attempt: Attempt): String? {
        val answer = CompletableDeferred<String?>()
        val started = System.nanoTime()
        events += {
            if (active !== attempt || attempt.cancelled.get()) answer.complete(null)
            else {
                val suspension = loading.suspendCurrent()
                dialogs.show(
                    Dialog(
                        I18n.multiplayer.hostPassword(), I18n.multiplayer.modTransfer.password(),
                        textInput = DialogTextInput(password = true),
                        buttons = listOf(
                            DialogButton(I18n.common.cancel(), onPress = { answer.complete(null) }),
                            DialogButton(I18n.common.ok(), onInputPress = { answer.complete(it) })
                        ), dismissButtonIndex = 0
                    ),
                    isValid = { active === attempt && !attempt.cancelled.get() })
                answer.invokeOnCompletion { events += { suspension?.let(loading::resume) } }
            }
        }
        return answer.await().also { attempt.deadline += System.nanoTime() - started }
    }

    private fun checkDeadline(attempt: Attempt) {
        if (attempt.cancelled.get()) throw CancellationException()
        if (System.nanoTime() > attempt.deadline) throw TransferException(TransferErrorCode.TIMED_OUT)
    }

    private fun cancel(attempt: Attempt) {
        if (active !== attempt) return
        attempt.cancelled.set(true)
        attempt.job?.cancel()
        showRestoring()
        if (attempt.handedOff) launchOnIO("cancel-room-preparation") { cleanup(attempt) }
    }

    fun onGameJoinFinished(success: Boolean) {
        val attempt = active ?: return
        if (success) {
            attempt.joined = true
            attempt.joinedAtNanos = System.nanoTime()
        } else {
            showRestoring()
            launchOnIO("restore-room-mods") { cleanup(attempt) }
        }
    }

    fun recordJoinError(message: String): Boolean {
        val attempt = active ?: return false
        attempt.error = message
        return true
    }

    private suspend fun cleanup(attempt: Attempt) = withContext(NonCancellable) {
        if (!attempt.cleaning.compareAndSet(false, true)) return@withContext
        var restored = true
        try {
            attempt.transfer?.restore()
        } catch (_: Exception) {
            restored = false
        }
        attempt.peer?.let(lobby::cancelPeer)
        if (restored) TransferOperation.release()
        if (closed) return@withContext
        events += {
            if (active === attempt) {
                loadingHandle?.let(loading::hide)
                loadingHandle = null
                if (restored) active = null
                if (!restored) showError(I18n.multiplayer.modTransfer.recovery())
                else attempt.error?.let(showError)
            }
        }
    }

    private fun showRestoring() {
        loadingHandle?.let(loading::hide)
        loadingHandle =
            loading.showCircular(I18n.multiplayer.modTransfer.title(), I18n.multiplayer.modTransfer.restoring()) {
                loadingHandle = null
            }
    }

    fun drive() {
        if (closed) return
        if (hosting) transfers.refreshHost()
        healStaleJoin()
        while (true) (events.poll() ?: break).invoke()
        progress.getAndSet(null)
            ?.let { value -> loadingHandle?.let { loading.updateProgress(value.message, value.fraction, it) } }
    }

    private fun healStaleJoin() {
        val stale = active ?: return
        if (!stale.joined || stale.job?.isCompleted == false) return
        if (System.nanoTime() - stale.joinedAtNanos < STALE_JOIN_GRACE_NANOS) return
        if (game.isNetworkMultiplayerActive()) return
        launchOnIO("heal-stale-p2p-attempt") { cleanup(stale) }
    }

    fun hostRoom(share: Boolean, ready: () -> Unit) {
        if (closed) return
        if (hostingJob != null) return
        val handle = loading.showCircular(I18n.multiplayer.hostGame(), I18n.multiplayer.modTransfer.hosting())
        loading.disableCancellation(handle)
        hostingJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                lobby.hostCurrentServer(share)
                ensureActive()
                events += {
                    hostingJob = null
                    loading.hide(handle)
                    startHosting(share)
                    ready()
                }
            } catch (error: Exception) {
                lobby.stopSession()
                game.leaveBattleRoom()
                events += {
                    hostingJob = null
                    loading.hide(handle)
                    if (error !is CancellationException) showError(
                        I18n.multiplayer.modTransfer.failed(
                            (error as? TransferException)?.code?.name ?: "HOST_FAILED"
                        )
                    )
                }
            }
        }
    }

    private fun startHosting(share: Boolean) {
        val roomId = lobby.hostedRoomId() ?: return
        hosting = true
        transfers.startHost(roomId, share)
    }

    fun onRoomClosed() {
        if (hosting) {
            transfers.stopHost(); hosting = false; lobby.stopSession()
        }
        active?.let { attempt ->
            attempt.cancelled.set(true)
            attempt.job?.cancel()
            if (!closed) showRestoring()
            launchOnIO("restore-closed-room") { cleanup(attempt) }
        }
    }

    override fun onCleared() {
        close()
    }

    fun close() {
        if (closed) return
        closed = true
        hostingJob?.cancel()
        onRoomClosed()
        active?.job?.cancel()
        events.clear()
        if (transfersDelegate.isInitialized()) transfers.close()
    }
}
