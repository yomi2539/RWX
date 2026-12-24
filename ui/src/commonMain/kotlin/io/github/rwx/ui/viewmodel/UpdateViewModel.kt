package io.github.rwx.ui.viewmodel

import androidx.lifecycle.viewModelScope
import io.github.rwx.AppMetadata
import io.github.rwx.i18n.I18n
import io.github.rwx.logger
import io.github.rwx.net.UpdateCheckResponse
import io.github.rwx.net.UpdateRelease
import io.github.rwx.ui.generated.resources.Res
import io.github.rwx.ui.generated.resources.github
import io.github.rwx.ui.generated.resources.version
import io.github.rwx.ui.model.Dialog
import io.github.rwx.ui.model.DialogButton
import io.github.rwx.ui.model.DialogInfoRow
import io.github.rwx.ui.model.LoadingDialogHandle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

class UpdateViewModel(
    private val appMetadata: AppMetadata,
    private val checkLatestRelease: suspend (String) -> Result<UpdateCheckResponse>,
    private val loadingDialogViewModel: LoadingDialogViewModel,
    private val dialogViewModel: DialogViewModel,
    private val openLink: (String) -> Unit,
    launchCheck: ((suspend () -> Unit) -> Unit)? = null,
) : StateViewModel<UpdateUiState>(UpdateUiState()) {
    private val launchCheck =
        launchCheck ?: { work: suspend () -> Unit -> viewModelScope.launch(Dispatchers.IO) { work() }; Unit }
    private val result = AtomicReference<UpdateCheckResult?>(null)
    private val manualRequested = AtomicBoolean(false)
    private var loadingHandle: LoadingDialogHandle? = null
    private val inProgress get() = state.value.inProgress
    private val automaticStarted get() = state.value.automaticStarted

    fun maybeRequestAutomatic(isMainMenu: Boolean) {
        if (automaticStarted || !isMainMenu) return
        publish(state.value.copy(automaticStarted = true))
        request(manual = false)
    }

    fun request(manual: Boolean) {
        if (cleared) return
        if (manual) {
            manualRequested.set(true)
            loadingHandle = loadingDialogViewModel.showCircular(
                title = I18n.update.checkingTitle(),
                message = I18n.update.checkingMessage(),
            )
        }
        if (inProgress) return

        publish(state.value.copy(inProgress = true))
        launchCheck {
            val response = try {
                checkLatestRelease(appMetadata.versionName)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                Result.failure(error)
            }
            if (cleared) return@launchCheck
            result.set(
                UpdateCheckResult(
                    manual = manual,
                    response = response.getOrNull(),
                    error = response.exceptionOrNull(),
                )
            )
            viewModelScope.launch { drive() }
        }
    }

    override fun dispose() {
        result.set(null)
    }

    fun drive() {
        if (cleared) return
        result.getAndSet(null)?.let(::handleResult)
    }

    private fun handleResult(result: UpdateCheckResult) {
        publish(state.value.copy(inProgress = false))
        // A manual request can arrive after IO has published its result but before this frame.
        val manual = manualRequested.getAndSet(false) || result.manual
        if (manual) {
            val handle = loadingHandle
            loadingHandle = null
            handle?.let(loadingDialogViewModel::hide)
        }
        val error = result.error
        if (error != null) {
            logger.warn(error) { "Unable to check GitHub releases" }
            if (manual) {
                dialogViewModel.show(
                    Dialog(
                        title = I18n.update.failedTitle(),
                        message = I18n.update.failedMessage(error.message ?: error.javaClass.simpleName),
                        buttons = listOf(DialogButton(I18n.common.ok())),
                    ),
                )
            }
            return
        }

        val response = result.response ?: return
        val latestRelease = response.latestRelease
        if (response.isUpdateAvailable && latestRelease != null) {
            showAvailableDialog(latestRelease)
        } else if (manual) {
            dialogViewModel.show(
                Dialog(
                    title = I18n.update.latestTitle(),
                    message = I18n.update.latestMessage(appMetadata.versionName),
                    buttons = listOf(DialogButton(I18n.common.ok())),
                ),
            )
        }
    }

    private fun showAvailableDialog(release: UpdateRelease) {
        val releaseNotes = release.body.trim().ifBlank { I18n.update.noReleaseNotes() }
        val rows = buildList {
            if (release.prerelease) {
                add(
                    DialogInfoRow(
                        icon = Res.drawable.version,
                        label = I18n.update.prerelease(),
                        value = release.displayVersion,
                        emphasis = true,
                    )
                )
            }
            release.publishedAt?.takeIf { it.isNotBlank() }?.let { publishedAt ->
                add(
                    DialogInfoRow(
                        icon = Res.drawable.version,
                        label = I18n.update.publishedAt(),
                        value = publishedAt,
                    )
                )
            }
            add(
                DialogInfoRow(
                    icon = Res.drawable.github,
                    label = I18n.update.releasePage(),
                    value = release.htmlUrl,
                    emphasis = true,
                    onPress = { openLink(release.htmlUrl) },
                )
            )
        }
        dialogViewModel.show(
            Dialog(
                title = I18n.update.availableTitle(),
                message = I18n.update.availableMessage(release.displayVersion, releaseNotes),
                infoRows = rows,
                scrollableMessage = true,
                buttons = listOf(
                    DialogButton(I18n.update.openRelease()) { openLink(release.htmlUrl) },
                    DialogButton(I18n.common.ok()),
                ),
            ),
        )
    }
}

data class UpdateUiState(val inProgress: Boolean = false, val automaticStarted: Boolean = false)

private data class UpdateCheckResult(
    val manual: Boolean,
    val response: UpdateCheckResponse?,
    val error: Throwable?,
)
