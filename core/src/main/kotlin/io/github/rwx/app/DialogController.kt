package io.github.rwx.app

import io.github.rwx.AppMetadata
import io.github.rwx.PlatformBridge
import io.github.rwx.i18n.I18n
import io.github.rwx.ui.model.Dialog
import io.github.rwx.ui.model.DialogButton
import io.github.rwx.ui.host.DialogSceneHost

internal class DialogController(
    private val platformBridge: PlatformBridge?,
    private val appMetadata: AppMetadata,
    private val dialogSceneHost: DialogSceneHost,
    private val requestManualUpdateCheck: () -> Unit,
) {
    fun showUnavailable(message: String) {
        dialogSceneHost.show(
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
        dialogSceneHost.show(
            AboutDialog(
                appMetadata = appMetadata,
                onVersionPress = {
                    dialogSceneHost.hide()
                    requestManualUpdateCheck()
                },
                onOpenLink = ::openLink,
            ),
        )
    }

    /**
     * 提示用户"可以开启电脑模式键鼠操作"。
     *
     * 仅在平板 + 外接键鼠时由平台层调用一次。选择后立即生效并持久化。
     */
    fun showKeyboardMouseModePrompt(
        onEnable: () -> Unit,
        onKeepTouch: () -> Unit,
    ) {
        dialogSceneHost.show(
            Dialog(
                title = I18n.dialog.keyboardMouseMode.title(),
                message = I18n.dialog.keyboardMouseMode.message(),
                buttons = listOf(
                    DialogButton(I18n.dialog.keyboardMouseMode.enable()) {
                        dialogSceneHost.hide()
                        onEnable()
                    },
                    DialogButton(I18n.dialog.keyboardMouseMode.keepTouch()) {
                        dialogSceneHost.hide()
                        onKeepTouch()
                    },
                ),
            ),
        )
    }

}
