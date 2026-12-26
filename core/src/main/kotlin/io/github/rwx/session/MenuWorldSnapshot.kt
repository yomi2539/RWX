package io.github.rwx.session

import com.corrodinggames.rts.game.GameLogic
import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine
import com.corrodinggames.rts.gameFramework.graphics.RenderTargetMode
import com.corrodinggames.rts.gameFramework.graphics.Texture
import io.github.rwx.geometry.Rect
import kotlin.math.min
import kotlin.math.roundToInt

/** Captured and released by the renderer that owns the texture. */
internal class MenuWorldSnapshot {
    private data class Request(val visible: Boolean = false, val generation: Long = 0)

    @Volatile
    private var request = Request()
    private var capturedGeneration = -1L
    private var texture: Texture? = null

    val visible: Boolean get() = request.visible

    @Synchronized
    fun setVisible(visible: Boolean) {
        val current = request
        if (current.visible != visible) request = Request(visible, current.generation + 1)
    }

    fun render(engine: GameEngine, graphics: GraphicsEngine, width: Int, height: Int): Boolean {
        val current = request
        if (!current.visible) {
            releaseTexture()
            return false
        }
        if (!engine.hasLoadedLevel || engine.isMenuBackgroundMap) return true
        if (texture == null || capturedGeneration != current.generation) {
            releaseTexture()
            texture = capture(engine, graphics, width, height)
            capturedGeneration = current.generation
        }
        val image = checkNotNull(texture)
        // Crop to fill after a window resize, keeping the captured view's aspect ratio.
        val scale = maxOf(width.toFloat() / image.width(), height.toFloat() / image.height())
        val sourceWidth = (width / scale).roundToInt().coerceIn(1, image.width())
        val sourceHeight = (height / scale).roundToInt().coerceIn(1, image.height())
        val left = (image.width() - sourceWidth) / 2
        val top = (image.height() - sourceHeight) / 2
        graphics.a(image, Rect(left, top, left + sourceWidth, top + sourceHeight), Rect(0, 0, width, height), null)
        return true
    }

    private fun capture(engine: GameEngine, graphics: GraphicsEngine, width: Int, height: Int): Texture {
        // Older HUD layouts reserve a strip beside the world; exclude that empty strip.
        val worldWidth = (engine.currentScreenWidthPixels * engine.renderSurfaceScale).roundToInt()
        val worldHeight = (engine.currentScreenHeightPixels * engine.renderSurfaceScale).roundToInt()
        val image = graphics.b(min(width, worldWidth).coerceAtLeast(1), min(height, worldHeight).coerceAtLeast(1), false)
        val previous = engine.renderGraphicsEngine
        try {
            val target = graphics.b(image, RenderTargetMode.IMMEDIATE)
            try {
                engine.renderGraphicsEngine = target
                target.b(0xFF000000.toInt())
                (engine as GameLogic).drawWorldOnlyThreadSafe(0f)
                target.p()
                return image
            } finally {
                engine.renderGraphicsEngine = previous
                target.q()
            }
        } catch (error: Throwable) {
            image.o()
            throw error
        } finally {
            engine.renderGraphicsEngine = previous
        }
    }

    fun clear() {
        setVisible(false)
        releaseTexture()
    }

    private fun releaseTexture() {
        texture?.o()
        texture = null
        capturedGeneration = -1L
    }
}
