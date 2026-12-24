package io.github.rwx.app

import io.github.rwx.AppMetadata
import io.github.rwx.PlatformBridge
import io.github.rwx.i18n.I18n
import io.github.rwx.ui.model.Dialog
import io.github.rwx.ui.model.DialogButton
import io.github.rwx.ui.viewmodel.DialogViewModel

internal class AppDialogCommands(
    private val platformBridge: PlatformBridge?,
    private val appMetadata: AppMetadata,
    private val dialogViewModel: DialogViewModel,
    private val requestManualUpdateCheck: () -> Unit,
) {
    fun showUnavailable(message: String) {
        dialogViewModel.show(
            Dialog(
                title = I18n.common.actionUnavailable(),
                message = message,
                buttons = listOf(DialogButton(I18n.common.ok())),
            ),
        )
    }

    fun openLink(url: String) {
        if (platformBridge?.openUrl(url) != true) {
            showUnavailable(I18n.mainmenu.about.openLinkFailed(url))
        }
    }

    fun showAboutDialog() {
        dialogViewModel.show(
            AboutDialog(
                appMetadata = appMetadata,
                onVersionPress = {
                    dialogViewModel.hide()
                    requestManualUpdateCheck()
                },
                onOpenLink = ::openLink,
            ),
        )
    }

}
