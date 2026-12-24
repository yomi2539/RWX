package io.github.rwx

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.InputController
import com.corrodinggames.rts.gameFramework.SettingsEngine
import io.github.rwx.app.AppOptions
import io.github.rwx.app.GameFramePresenter
import io.github.rwx.app.installApp
import io.github.rwx.di.coreModule
import io.github.rwx.ui.di.uiModule
import io.github.rwx.di.desktopModule
import io.github.rwx.headless.HeadlessDesktopRunner
import io.github.rwx.i18n.LocaleSettings
import io.github.rwx.mod.registry.ModFrontendBridge
import io.github.rwx.render.canvas.GameFontMetrics
import io.github.rwx.ui.settings.GameSettingsRepository
import io.github.rwx.skia.SkiaGameSession
import io.github.rwx.skia.SkiaGameView
import io.github.rwx.steam.SteamBridge
import io.github.rwx.ui.model.LoadingUiState
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.ColorSchemeRegistry
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.viewmodel.LoadingViewModel
import io.github.rwx.ui.model.SettingsModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.context.GlobalContext
import org.koin.dsl.module
import javax.swing.SwingUtilities

object DesktopMain : KoinComponent {
    @JvmStatic
    fun main(args: Array<String>) {
        configureDesktopLogging()
        val options = AppOptions.parseArgs(args, isDesktop = true)
        if (options.headless) {
            val exitCode = try {
                HeadlessDesktopRunner.run(options)
                0
            } catch (error: Throwable) {
                error.printStackTrace()
                1
            }
            kotlin.system.exitProcess(exitCode)
        }
        GameEngine.isMenuBackgroundDisabled = true
        GameEngine.isNonAndroidVersion = true
        GameEngine.isDesktopInitialized = true
        GameEngine.isJavaDesktopVersion = true
        GameEngine.isPCOrIOSVersion = true
        ModFrontendBridge.install(UiRegistry)
        InputController.b = DesktopInputHandler()
        ensureDesktopOpenAlMusicFactory()
        GlobalContext.startKoin { modules(coreModule, uiModule, desktopModule, module { single { options } }) }
        val storedBackendId =
            get<PreferenceStorage>().preference(PREFERENCE_NAME).getString("desktopRenderBackend", "slick")
        val renderBackend = DesktopRenderBackend.selectedId(options.backendId, storedBackendId)
        (get<CrashReporter>() as? FileCrashReporter)?.installAsDefaultUncaughtExceptionHandler()
        GameFontMetrics.install(DesktopFontMetrics(get<PlatformStorage>()))
        SettingsEngine.getInstance().save()
        val settings = SettingsModel().also {
            get<GameSettingsRepository>().loadInto(it)
            get<GameSettingsRepository>().saveFrom(it)
        }
        LocaleSettings.initialize()
        if (options.colorSchemeId != ColorSchemeRegistry.defaultSchemeId) {
            settings.selectedColorSchemeId.value = options.colorSchemeId
        }
        val bridge = get<PlatformBridge>()
        val steamBridge = SteamBridge()
        if (steamBridge.init(options.noSteam)) {
            GameEngine.isSteamModeEnabled = true
            logger.info { "Steam initialized; playtime and overlay enabled" }
        } else {
            logger.info { "Steam unavailable; running without Steam features" }
        }
        Runtime.getRuntime().addShutdownHook(Thread { steamBridge.shutdown() })
        SwingUtilities.invokeLater {
            val host = when (renderBackend) {
                DesktopRenderBackend.Skia -> SwingAppHost.create(
                    fullscreen = SettingsEngine.getInstance().slick2dFullScreen,
                    shutdownRenderer = { get<SkiaGameSession>().close() },
                    skiaGameContent = { inputEnabled, pointerInside ->
                        SkiaGameView(session = get<SkiaGameSession>(), inputEnabled = inputEnabled, pointerInside = pointerInside)
                    },
                )

                DesktopRenderBackend.Slick -> SwingAppHost.create(
                    fullscreen = SettingsEngine.getInstance().slick2dFullScreen
                )
                DesktopRenderBackend.Headless -> error("Headless mode does not create a desktop host")
            }
            bridge.filePickerHost = host
            host.closed.whenComplete { _, error ->
                if (error != null) {
                    logger.error(error) { "Desktop shutdown failed; native frame was not disposed" }
                } else {
                    bridge.filePickerHost = null
                    GlobalContext.stopKoin()
                    kotlin.system.exitProcess(0)
                }
            }
            host.installComposeStartupUi(AppUiState(
                composeEnabled = true,
                colorSchemeId = settings.selectedColorSchemeId.value,
                overlayOpacity = settings.overlayOpacity.value,
                loading = LoadingUiState(),
            ))
            try {
                val presenter: GameFramePresenter = when (renderBackend) {
                    DesktopRenderBackend.Skia -> GameFramePresenter { }
                    DesktopRenderBackend.Slick -> GameFramePresenter { }
                    DesktopRenderBackend.Headless -> error("Headless mode does not create a frame presenter")
                }
                val session = installApp(
                    viewportProvider = { host.viewport },
                    scheduler = SwingFrameScheduler(framePump = steamBridge::pump),
                    presenter = presenter,
                    options = options,
                    onQuit = host::requestClose,
                )
                host.installComposeUi(session)
            } catch (error: Throwable) {
                bridge.filePickerHost = null
                host.dispose()
                throw error
            }
        }
    }
}
