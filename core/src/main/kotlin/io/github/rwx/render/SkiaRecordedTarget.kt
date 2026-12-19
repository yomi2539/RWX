package io.github.rwx.render

import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Picture
import org.jetbrains.skia.PictureRecorder
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Shader

/** An immutable snapshot between batches; Skia materializes its shader on the drawing backend. */
internal class SkiaRecordedTarget(
    width: Int, height: Int, seed: Image?, private val sharedAtlas: Lazy<SkiaAtlasBatch>,
) : AutoCloseable {
    private val bounds = Rect.makeWH(width.toFloat(), height.toFloat())
    private val recorder = PictureRecorder()
    private val snapshotRecorder = lazy(LazyThreadSafetyMode.NONE) { PictureRecorder() }
    private var canvas: Canvas? = recorder.beginRecording(bounds).apply {
        clipRect(bounds, false)
        if (seed != null) drawImage(seed, 0f, 0f)
    }
    private var picture: Picture? = null
    private var delta: Picture? = null
    private var nearestShader: Shader? = null
    private var linearShader: Shader? = null
    private var atlas: SkiaAtlasBatch? = null
    var generations = 0
        private set

    fun canvas(): Canvas {
        val current = recordingCanvas()
        atlas?.flush(current)
        return current
    }

    fun addImage(
        image: Image, paint: Paint, version: Long, sl: Float, st: Float, sr: Float, sb: Float,
        dl: Float, dt: Float, dr: Float, db: Float,
    ) {
        val batch = atlas ?: sharedAtlas.value.also { atlas = it }
        batch.add(recordingCanvas(), image, paint, version, sl, st, sr, sb, dl, dt, dr, db)
    }

    private fun recordingCanvas(): Canvas {
        canvas?.let { return it }
        checkNotNull(picture)
        if (delta !== picture) delta?.close()
        delta = null
        val next = recorder.beginRecording(bounds)
        next.clipRect(bounds, false)
        closeShaders()
        generations++
        canvas = next
        return next
    }

    fun snapshot(): Picture {
        if (canvas == null) return checkNotNull(picture)
        atlas?.flush(checkNotNull(canvas))
        val changes = recorder.finishRecordingAsPicture()
        canvas = null
        delta = changes
        val previous = picture
        if (previous == null) {
            picture = changes
            return changes
        }
        val snapshots = snapshotRecorder.value
        val next = snapshots.beginRecording(bounds)
        next.clipRect(bounds, false)
        // Drawing a picture directly would let its CLEAR/SRC operations modify the
        // destination. A picture shader isolates it just like an image snapshot.
        previous.makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, FilterMode.NEAREST).use { shader ->
            Paint().use { paint ->
                paint.shader = shader
                paint.blendMode = BlendMode.SRC
                next.drawRect(bounds, paint)
            }
        }
        next.drawPicture(changes)
        val result = snapshots.finishRecordingAsPicture()
        previous.close()
        picture = result
        return result
    }

    /** A matching GPU surface already contains the previous batch, including its blend results. */
    fun drawTo(canvas: Canvas, previousGeneration: Int?): Int {
        val current = snapshot()
        if (previousGeneration != null && previousGeneration == generations - 1) {
            canvas.drawPicture(checkNotNull(delta))
        } else {
            canvas.clear(0)
            canvas.drawPicture(current)
        }
        return generations
    }

    /** Borrowed until the next write; native draws retain their own references. */
    fun shader(linear: Boolean): Shader {
        val current = snapshot()
        return if (linear) {
            linearShader ?: current.makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, FilterMode.LINEAR)
                .also { linearShader = it }
        } else {
            nearestShader ?: current.makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, FilterMode.NEAREST)
                .also { nearestShader = it }
        }
    }

    private fun closeShaders() {
        nearestShader?.close()
        nearestShader = null
        linearShader?.close()
        linearShader = null
    }

    override fun close() {
        atlas?.close()
        closeShaders()
        if (delta !== picture) delta?.close()
        delta = null
        picture?.close()
        picture = null
        canvas = null
        recorder.close()
        if (snapshotRecorder.isInitialized()) snapshotRecorder.value.close()
    }
}
