package io.github.rwx.app

import io.github.rwx.AppMetadata
import io.github.rwx.PlatformBridge
import io.github.rwx.net.UpdateRepository
import io.github.rwx.ui.viewmodel.UpdateViewModel
import org.koin.mp.KoinPlatform.getKoin

internal class AppUpdates(models: AppModels) {
    private val koin = getKoin()
    private val platformBridge = runCatching { koin.get<PlatformBridge>() }.getOrNull()
    private val appMetadata = platformBridge?.appMetadata
        ?: runCatching { koin.get<AppMetadata>() }.getOrDefault(AppMetadata())
    private val updateRepository = koin.get<UpdateRepository>()
    val aboutDialog: AboutDialog = AboutDialog(
        platformBridge = platformBridge,
        appMetadata = appMetadata,
        dialogViewModel = models.dialog,
        requestManualUpdateCheck = ::requestManualCheck,
    )
    val viewModel: UpdateViewModel = models.owner.get(UpdateViewModel::class) {
        UpdateViewModel(
            appMetadata = appMetadata,
            checkLatestRelease = updateRepository::checkLatestRelease,
            loadingDialogViewModel = models.loadingDialog,
            dialogViewModel = models.dialog,
            openLink = aboutDialog::openLink,
        )
    }

    private fun requestManualCheck(): Unit = viewModel.request(manual = true)
}
