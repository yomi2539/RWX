package io.github.rwx.app

import io.github.rwx.session.SessionEventQueue
import io.github.rwx.ui.AppNavigator

internal class AppFrameLoop(
    models: AppModels,
    navigator: AppNavigator,
    host: AppHost,
    private val game: AppGame,
    multiplayer: AppMultiplayer,
    updates: AppUpdates,
    onFrame: () -> Unit,
    clock: FrameClock = SystemNanoFrameClock(),
) : AutoCloseable {
    private val driver = FrameDriver(
        modsViewModel = models.mods,
        navigator = navigator,
        host = host,
        game = game,
        multiplayer = multiplayer,
        updateViewModel = updates.viewModel,
        coreEventDispatcher = CoreEventDispatcher(models, navigator, game, multiplayer),
        gameFrameRenderer = GameFrameRenderer(game.gameSession, game.surface, game.preparation, host.presenter),
    )
    private val loop = OwnedFrameLoop(host.scheduler, clock) { delta ->
        driver.drive(delta, isRenderLoopFrame = true)
        onFrame()
    }
    private var started = false
    private var closed = false

    fun start() {
        check(!closed) { "The frame loop has been closed" }
        if (started) return
        started = true
        SessionEventQueue.setEventObserver(game.dialogs::requestOverlayForQueuedEvent)
        loop.start()
    }

    override fun close() {
        if (closed) return
        closed = true
        try {
            loop.close()
        } finally {
            SessionEventQueue.setEventObserver(null)
        }
    }
}
