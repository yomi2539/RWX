package io.github.rwx.render

import com.corrodinggames.rts.gameFramework.graphics.GraphicsBackendCapabilities
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine
import com.corrodinggames.rts.gameFramework.graphics.GamePaint
import com.corrodinggames.rts.gameFramework.graphics.RenderTargetMode
import com.corrodinggames.rts.gameFramework.graphics.ShaderProgram
import com.corrodinggames.rts.gameFramework.graphics.Texture
import com.corrodinggames.rts.gameFramework.utility.AssetInputStream
import io.github.rwx.PlatformStorage
import io.github.rwx.geometry.Rect
import io.github.rwx.geometry.RectF
import io.github.rwx.render.canvas.Paint
import io.github.rwx.render.canvas.CanvasBlendMode
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.SamplingMode
import org.jetbrains.skia.Rect as SkiaRect
import java.io.File
import java.io.InputStream
import java.util.concurrent.locks.Lock
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

/**
 * Skia backend for JVM Compose hosts on Windows, Linux and macOS.
 *
 * Call [render] from the host's draw callback. The Canvas is borrowed only for that call;
 * its existing density transform and clip are preserved. Texture operations and rendering
 * must be serialized on the render thread. Closing the root engine releases its textures.
 * GLSL effects are unsupported; the game selects its CPU team-colouring path.
 */
class SkiaGraphicsEngine private constructor(
    private val resources: SkiaResources,
    private val target: SkiaTexture? = null,
    private val foreignTarget: Texture? = null,
    private val ownsResources: Boolean = false,
) : GraphicsEngine, AutoCloseable {
    constructor(readAsset: (String) -> ByteArray? = { null }) : this(SkiaResources(readAsset), ownsResources = true)
    constructor(storage: PlatformStorage) : this(storage::readAssetBytes)

    private val paints = SkiaPaintAdapter()
    private var borrowedCanvas: Canvas? = null
    private var width = target?.width() ?: 1
    private var height = target?.height() ?: 1
    private var state = INITIAL_STATE
    private var appliedState: CanvasState? = null
    private var frameBaseMatrix = Matrix33.IDENTITY
    private var frameStateRestoreCount = 0
    private val states = ArrayDeque<CanvasState>()
    private var foreignRevision = foreignTarget?.getPixelRevision()
    private var closed = false

    override fun backendCapabilities() = BACKEND_CAPABILITIES

    /** Coordinates are relative to the borrowed canvas; pass the Compose DrawScope size in pixels. */
    fun render(canvas: Canvas, width: Int, height: Int, draw: (GraphicsEngine) -> Unit) {
        checkOpen()
        check(target == null && borrowedCanvas == null) { "A frame is already active or this engine has a texture target" }
        require(width > 0 && height > 0) { "Viewport dimensions must be positive" }
        this.width = width
        this.height = height
        state = INITIAL_STATE
        appliedState = null
        states.clear()
        val restoreCount = canvas.save()
        borrowedCanvas = canvas
        val previousContext = resources.recordingContext
        try {
            resources.recordingContext = canvas.recordingContext
            // Compose drawing nodes do not clip to their bounds by default. Keep clear/fill
            // operations inside this viewport without changing the caller's persistent clip.
            canvas.clipRect(SkiaRect.makeWH(width.toFloat(), height.toFloat()), false)
            frameBaseMatrix = canvas.localToDeviceAsMatrix33
            frameStateRestoreCount = canvas.save()
            draw(this)
        } finally {
            resources.recordingContext = previousContext
            canvas.restoreToCount(restoreCount)
            borrowedCanvas = null
            state = INITIAL_STATE
            appliedState = null
            states.clear()
        }
    }

    override fun b(texture: Texture?): SkiaGraphicsEngine {
        checkOpen()
        if (texture == null) return SkiaGraphicsEngine(resources)
        if (texture is SkiaTexture) {
            check(!texture.isClosed) { "Texture is closed" }
            return SkiaGraphicsEngine(resources, texture)
        }
        val native = resources.create(texture.width(), texture.height(), texture.m)
        texture.argbPixelsCopy?.let(native::setCommittedArgbPixels)
        native.setPremultipliedAlpha(texture.usesPremultipliedAlpha())
        return SkiaGraphicsEngine(resources, native, texture)
    }

    override fun b(texture: Texture?, mode: RenderTargetMode): SkiaGraphicsEngine {
        val graphics = b(texture)
        // The engine marks retained layer buffers with b(true). Atlases and the
        // minimap keep raster storage, where their CPU pixel access remains cheap.
        if (mode == RenderTargetMode.IMMEDIATE && texture is SkiaTexture && texture.d()) texture.enableRecording()
        return graphics
    }

    override fun a(lock: Lock?) {
        lock?.lock()
    }

    override fun b(lock: Lock?) {
        lock?.unlock()
    }

    override fun a(i: Int): Texture = a(i, true)
    override fun a(i: Int, z: Boolean): Texture {
        checkOpen(); return resources.drawable(i)
    }

    override fun a(inputStream: InputStream?, z: Boolean): Texture {
        checkOpen()
        // The caller owns the stream, matching the other GraphicsEngine implementations.
        return inputStream?.let { resources.decode(it.readBytes(), (it as? AssetInputStream)?.path) } ?: r()
    }

    override fun a(i: Int, i2: Int, z: Boolean): SkiaTexture = b(i, i2, z)
    override fun b(i: Int, i2: Int, z: Boolean): SkiaTexture {
        checkOpen()
        return resources.create(i, i2, z)
    }

    override fun a(texture: Texture?, f: Float, f2: Float, f3: Float, paint: Paint?) {
        texture ?: return
        transformed(rotationMatrix(f3 + 90f, f, f2)) { a(texture, f, f2, paint) }
    }

    override fun a(texture: Texture?, rect: Rect?, f: Float, f2: Float, f3: Float, paint: Paint?) {
        if (texture == null || rect == null) return
        transformed(rotationMatrix(f3 + 90f, f, f2)) {
            a(
                texture, rect, RectF(
                    f - rect.width() / 2f, f2 - rect.height() / 2f,
                    f + rect.width() / 2f, f2 + rect.height() / 2f
                ), paint
            )
        }
    }

    override fun a(texture: Texture?, rect: Rect?, rect2: Rect?, paint: Paint?) {
        if (texture == null || rect2 == null) return
        drawImage(texture, rect, rect2.a.toFloat(), rect2.b.toFloat(), rect2.c.toFloat(), rect2.d.toFloat(), paint)
    }

    override fun a(texture: Texture?, rect: Rect?, rectF: RectF?, paint: Paint?) {
        if (texture == null || rectF == null) return
        drawImage(texture, rect, rectF.a, rectF.b, rectF.c, rectF.d, paint)
    }

    override fun a(texture: Texture?, f: Float, f2: Float, paint: Paint?) {
        texture ?: return
        b(texture, f - texture.t, f2 - texture.u, paint)
    }

    override fun a(texture: Texture?, f: Float, f2: Float, paint: Paint?, f3: Float, f4: Float) {
        texture ?: return
        transformed(rotationMatrix(if (f3 == 0f) 0f else f3 + 90f, f, f2)) {
            a(f4, f4, f, f2)
            b(texture, f, f2, paint)
        }
    }

    override fun b(texture: Texture?, f: Float, f2: Float, paint: Paint?) {
        texture ?: return
        drawImage(texture, null, f, f2, f + texture.width(), f2 + texture.height(), paint)
    }

    override fun b(texture: Texture?, rect: Rect?, rect2: Rect?, paint: Paint?) = a(texture, rect, rect2, paint)

    override fun a(rect: Rect?, paint: Paint?) {
        rect?.let { drawRect(it.toSkia(), paint) }
    }

    override fun b(rect: Rect?, paint: Paint?) = a(rect, paint)
    override fun a(rectF: RectF?, paint: Paint?) {
        rectF?.let { drawRect(it.toSkia(), paint) }
    }

    override fun c(rect: Rect?, paint: Paint?) {
        rect ?: return
        drawRect(SkiaRect.makeXYWH(rect.a.toFloat(), rect.b.toFloat(), rect.c.toFloat(), rect.d.toFloat()), paint)
    }

    override fun a(texture: Texture?, rect: Rect?, paint: Paint?) = a(texture, rect, paint, 0, 0, 0, 0)
    override fun a(texture: Texture?, rect: Rect?, paint: Paint?, i: Int, i2: Int, i3: Int, i4: Int) {
        if (texture != null && rect != null) tile(texture, rect.toSkia(), paint, i.toFloat(), i2.toFloat(), i3, i4)
    }

    override fun a(texture: Texture?, rectF: RectF?, paint: Paint?, f: Float, f2: Float, i: Int, i2: Int) {
        if (texture != null && rectF != null) tile(texture, rectF.toSkia(), paint, f, f2, i, i2)
    }

    override fun b(i: Int) = a(i, CanvasBlendMode.SourceOver)
    override fun a(i: Int, mode: CanvasBlendMode?) {
        val replaces = state == INITIAL_STATE && (mode == CanvasBlendMode.Clear ||
                mode == CanvasBlendMode.ClearAlpha || mode == CanvasBlendMode.Source ||
                (mode == null || mode == CanvasBlendMode.SourceOver) && i ushr 24 == 255)
        withCanvas(replaceContents = replaces) { canvas ->
            val paint = paints.configure(
                null, colorOverride = i,
                blendOverride = (mode ?: CanvasBlendMode.SourceOver).toSkia()
            )
            canvas.drawPaint(paint)
        }
        if (replaces && (mode == CanvasBlendMode.Clear || mode == CanvasBlendMode.ClearAlpha ||
                    mode == CanvasBlendMode.Source && i ushr 24 == 0)
        ) target?.markCleared()
    }

    override fun a(str: String?, f: Float, f2: Float, paint: Paint?, paint2: Paint?, f3: Float) {
        str ?: return
        if (str.isEmpty() || '\n' !in str) {
            val shaped = resources.fonts.line(str, paint)
            val left = alignedX(f, shaped.width, paint)
            drawRect(SkiaRect(left - f3, f2 - f3, left + shaped.width + f3, f2 + shaped.height + f3), paint2)
            a(str, f, f2 + ceil(shaped.height), paint)
            return
        }
        val rows = resources.fonts.shapedLines(str, paint)
        val width = rows.maxOf { it?.width ?: 0f }
        val spacing = resources.fonts.lineSpacing(str, paint)
        val ascent = rows.firstOrNull()?.ascent ?: 0f
        val rowCount = str.count { it == '\n' } + 1
        val left = alignedX(f, width, paint)
        drawRect(
            SkiaRect(left - f3, f2 - f3, left + width + f3, f2 + spacing * rowCount + f3),
            paint2,
        )
        drawTextRows(rows, left, f2 - ascent, spacing, paint)
    }

    override fun a(str: String?, f: Float, f2: Float, paint: Paint?) {
        if (str.isNullOrEmpty()) return
        checkOpen()
        if ('\n' !in str) {
            val shaped = resources.fonts.line(str, paint)
            withCanvas { canvas ->
                shaped.blob?.let {
                    canvas.drawTextBlob(
                        it,
                        alignedX(f, shaped.width, paint),
                        // Legacy desktop callers position text by the bottom of its first line box.
                        f2 - ceil(shaped.height) - shaped.ascent,
                        paints.configure(paint)
                    )
                }
            }
            return
        }
        val rows = resources.fonts.shapedLines(str, paint)
        val width = rows.maxOf { it?.width ?: 0f }
        val left = alignedX(f, width, paint)
        val firstRow = rows.firstOrNull() ?: resources.fonts.line("", paint)
        val firstBaseline = f2 - ceil(firstRow.height) - firstRow.ascent
        drawTextRows(rows, left, firstBaseline, spacing = resources.fonts.lineSpacing(str, paint), paint)
    }

    override fun a(str: String?, paint: Paint?): Int {
        checkOpen()
        val text = str.orEmpty()
        val firstRow = if ('\n' in text) text.substringBefore('\n') else text
        return ceil(resources.fonts.line(firstRow, paint).height).toInt()
    }

    override fun b(str: String?, paint: Paint?): Int {
        checkOpen()
        val text = str.orEmpty()
        if ('\n' !in text) return ceil(resources.fonts.line(text, paint).width).toInt()
        return ceil(resources.fonts.shapedLines(text, paint).maxOf { it?.width ?: 0f }).toInt()
    }

    private fun drawTextRows(
        rows: Sequence<ShapedText?>,
        left: Float,
        firstBaseline: Float,
        spacing: Float,
        paint: Paint?,
    ) {
        withCanvas { canvas ->
            val nativePaint = paints.configure(paint)
            rows.forEachIndexed { index, row ->
                row?.blob?.let { canvas.drawTextBlob(it, left, firstBaseline + spacing * index, nativePaint) }
            }
        }
    }

    // Raster targets already provide immediate drawing; no separate CPU batch is necessary.
    override fun a(z: Boolean) {
        checkOpen()
    }

    override fun f() = p()
    override fun a(rect: Rect?) = clip(rect?.toSkia())
    override fun a(rectF: RectF?) = clip(rectF?.toSkia())
    override fun a(f: Float, f2: Float, f3: Float, paint: Paint?) {
        require(f3 >= 0f && f3.isFinite()) { "Circle radius must be finite and non-negative" }
        withCanvas { it.drawCircle(f, f2, f3, paints.configure(paint)) }
    }

    override fun b(f: Float, f2: Float, f3: Float, paint: Paint?) = a(f, f2, f3, paint)
    override fun a(fArr: FloatArray?, i: Int, i2: Int, paint: Paint?) {
        fArr ?: return
        require(i >= 0 && i2 >= 0 && i <= fArr.size - i2 && i % 2 == 0 && i2 % 2 == 0) { "Invalid point range" }
        if (i2 == 0) return
        withCanvas { canvas ->
            val nativePaint = paints.configure(paint)
            if (nativePaint.blendMode.ordinal <= org.jetbrains.skia.BlendMode.SCREEN.ordinal) {
                canvas.drawPoints(if (i == 0 && i2 == fArr.size) fArr else fArr.copyOfRange(i, i + i2), nativePaint)
            } else {
                for (offset in i until i + i2 step 2) canvas.drawPoint(fArr[offset], fArr[offset + 1], nativePaint)
            }
        }
    }

    override fun i() {
        checkOpen(); states.addLast(state)
    }

    override fun j() {
        checkOpen(); if (states.isNotEmpty()) state = states.removeLast()
    }

    override fun k() = i()
    override fun l() = j()
    override fun a(f: Float, f2: Float, f3: Float) = concat(rotationMatrix(f, f2, f3))
    override fun a(f: Float, f2: Float) {
        checkOpen()
        if (f != 1f || f2 != 1f) concat(Matrix33.makeScale(f, f2))
    }
    override fun a(f: Float, f2: Float, f3: Float, f4: Float) {
        checkOpen()
        if (f == 1f && f2 == 1f && f3.isFinite() && f4.isFinite()) return
        concat(Matrix33(f, 0f, f3 - f * f3, 0f, f2, f4 - f2 * f4, 0f, 0f, 1f))
    }

    override fun b(f: Float, f2: Float) {
        checkOpen()
        if (f != 0f || f2 != 0f) concat(Matrix33.makeTranslate(f, f2))
    }
    override fun a(f: Float, f2: Float, f3: Float, f4: Float, paint: Paint?) {
        withCanvas { it.drawLine(f, f2, f3, f4, paints.configure(paint)) }
    }

    override fun m(): Int = width
    override fun n(): Int = height
    override fun a(i: Int, i2: Int) {
        checkOpen()
        require(i > 0 && i2 > 0) { "Viewport dimensions must be positive" }
        if (target == null) {
            width = i; height = i2
        }
    }

    override fun o() = a(0, CanvasBlendMode.Clear)
    override fun p() {
        checkOpen(); target?.flush()
    }

    override fun q() = close()
    override fun a(shaderProgram: ShaderProgram?) {
        checkOpen()
        if (shaderProgram != null) resources.shaderEffects.effectFor(shaderProgram)
    }

    override fun r(): Texture {
        checkOpen(); return resources.fallback
    }

    override fun a(texture: Texture?, file: File?) {
        if (texture == null || file == null) return
        checkOpen()
        val image = resources.resolve(texture).image()
        checkNotNull(image.encodeToData(EncodedImageFormat.PNG)).use { file.writeBytes(it.bytes) }
    }

    override fun close() {
        if (closed) return
        check(borrowedCanvas == null) { "Cannot close the renderer during a frame" }
        closed = true
        paints.close()
        states.clear()
        if (foreignTarget != null) target?.close()
        if (ownsResources) resources.close()
    }

    private fun drawRect(rect: SkiaRect, paint: Paint?) = withCanvas { it.drawRect(rect, paints.configure(paint)) }
    private fun drawImage(
        texture: Texture, source: Rect?, left: Float, top: Float, right: Float, bottom: Float, paint: Paint?,
    ) {
        checkOpen()
        // Resolve the source before touching the destination: self-blits require copy-on-write.
        val resolved = resources.resolve(texture)
        val srcLeft = source?.a?.toFloat() ?: 0f
        val srcTop = source?.b?.toFloat() ?: 0f
        val srcRight = source?.c?.toFloat() ?: resolved.width().toFloat()
        val srcBottom = source?.d?.toFloat() ?: resolved.height().toFloat()
        if (srcLeft >= srcRight || srcTop >= srcBottom || left >= right || top >= bottom) return
        // GPU snapshots must stay on the host canvas. A texture target records portable
        // inputs so it remains usable outside the frame and after context recreation.
        val gpuImage = if (target == null) resolved.gpuImage(resources.recordingContext) else null
        val recorded = if (gpuImage == null) resolved.recordedPicture() else null
        if (recorded != null && (paint as? GamePaint)?.shaderProgram() == null && texture.B() == null) {
            if (paint == null && state === INITIAL_STATE && target != null && target !== resolved &&
                srcLeft == 0f && srcTop == 0f && srcRight == resolved.width().toFloat() &&
                srcBottom == resolved.height().toFloat() && left == 0f && top == 0f &&
                right == srcRight && bottom == srcBottom && right == target.width().toFloat() &&
                bottom == target.height().toFloat() && target.canReplaceRecording()
            ) {
                // Replay a full copy into an empty layer without another GPU
                // surface between the recorded tiles and their display cache.
                withCanvas { it.drawPicture(recorded) }
                return
            }
            val clippedLeft = maxOf(0f, srcLeft)
            val clippedTop = maxOf(0f, srcTop)
            val clippedRight = minOf(resolved.width().toFloat(), srcRight)
            val clippedBottom = minOf(resolved.height().toFloat(), srcBottom)
            if (clippedLeft >= clippedRight || clippedTop >= clippedBottom) return
            val scaleX = (right - left) / (srcRight - srcLeft)
            val scaleY = (bottom - top) / (srcBottom - srcTop)
            val destination = SkiaRect(
                left + (clippedLeft - srcLeft) * scaleX, top + (clippedTop - srcTop) * scaleY,
                right - (srcRight - clippedRight) * scaleX, bottom - (srcBottom - clippedBottom) * scaleY,
            )
            resources.pictureSampler.makeShader(
                checkNotNull(resolved.recordedShader(paint?.isFilterBitmap() == true || texture.o)),
                SkiaRect(clippedLeft, clippedTop, clippedRight, clippedBottom), destination,
            ).use { shader ->
                withCanvas { canvas ->
                    val nativePaint = paints.configure(paint, image = true)
                    nativePaint.shader = shader
                    try {
                        canvas.drawRect(destination, nativePaint)
                    } finally {
                        nativePaint.shader = null
                    }
                }
            }
            return
        }
        val image = gpuImage ?: resolved.image()
        val sampling = if (paint?.isFilterBitmap() == true || texture.o) SamplingMode.LINEAR else SamplingMode.DEFAULT
        val hasShader = (paint as? GamePaint)?.shaderProgram() != null || texture.B() != null
        if (!hasShader && sampling == SamplingMode.DEFAULT && state === INITIAL_STATE &&
            target?.recordingEnabled == true && target !== resolved &&
            srcLeft >= 0f && srcTop >= 0f && srcRight <= image.width && srcBottom <= image.height &&
            unambiguousSampling(left, right, srcRight - srcLeft) &&
            unambiguousSampling(top, bottom, srcBottom - srcTop) && target.recordImage(
                image, paints.configure(paint, image = true), paints.version, paints.canBatchImages,
                srcLeft, srcTop, srcRight, srcBottom,
                left, top, right, bottom,
            )
        ) return
        // Resolve every shader input before beginning a destination batch. A sampler
        // may read this same target; finishing its picture while its canvas is in use
        // would drop the draw and could close the source image underneath the shader.
        val shader = if (hasShader) {
            resources.shaderEffects.shaderForDraw(
                paint, texture, image,
                SkiaRect(srcLeft, srcTop, srcRight, srcBottom),
                SkiaRect(left, top, right, bottom), sampling,
            ) {
                runCatching {
                    val input = resources.resolve(it)
                    (if (target == null) input.gpuImage(resources.recordingContext) else null) ?: input.image()
                }.getOrNull()
            }
        } else {
            null
        }
        shader.use { effect ->
            withCanvas(sourceImage = image) { canvas ->
                val nativePaint = paints.configure(paint, image = true)
                if (effect == null) {
                    // Ordinary atlas draws need no rectangle wrappers or shader resolver.
                    canvas.drawImageRect(
                        image,
                        srcLeft,
                        srcTop,
                        srcRight,
                        srcBottom,
                        left,
                        top,
                        right,
                        bottom,
                        sampling,
                        nativePaint,
                        true,
                    )
                } else {
                    nativePaint.shader = effect
                    try {
                        canvas.drawRect(SkiaRect(left, top, right, bottom), nativePaint)
                    } finally {
                        nativePaint.shader = null
                    }
                }
            }
        }
    }

    private fun unambiguousSampling(start: Float, end: Float, texels: Float): Boolean =
        resources.samplingGuard.allowsBatch(start, end, texels)

    private fun tile(
        texture: Texture,
        rect: SkiaRect,
        paint: Paint?,
        offsetX: Float,
        offsetY: Float,
        overlapX: Int,
        overlapY: Int
    ) {
        if (rect.isEmpty) return
        require(offsetX.isFinite() && offsetY.isFinite()) { "Tile offsets must be finite" }
        val tw = texture.width().toFloat()
        val th = texture.height().toFloat()
        val stepX = tw - overlapX
        val stepY = th - overlapY
        if (tw <= 0f || th <= 0f || stepX <= 0f || stepY <= 0f) return
        val startX = rect.left - ((offsetX % tw + tw) % tw)
        val startY = rect.top - ((offsetY % th + th) % th)
        i()
        try {
            clip(rect)
            val columns = ceil((rect.right - startX) / stepX).toInt()
            val rows = ceil((rect.bottom - startY) / stepY).toInt()
            for (x in 0 until columns) for (y in 0 until rows) {
                val left = startX + x * stepX
                val top = startY + y * stepY
                drawImage(texture, null, left, top, left + tw, top + th, paint)
            }
        } finally {
            j()
        }
    }

    private fun clip(rect: SkiaRect?) {
        checkOpen()
        state = state.copy(clips = if (rect == null) emptyList() else state.clips + Clip(rect, state.matrix))
    }

    private fun concat(matrix: Matrix33) {
        checkOpen()
        if (matrix.mat === Matrix33.IDENTITY.mat) return
        state = state.copy(
            matrix = if (state.matrix.mat === Matrix33.IDENTITY.mat) matrix else state.matrix.makeConcat(matrix)
        )
    }

    private inline fun transformed(matrix: Matrix33, draw: () -> Unit) {
        i()
        try {
            concat(matrix); draw()
        } finally {
            j()
        }
    }

    private inline fun withCanvas(
        sourceImage: Image? = null,
        replaceContents: Boolean = false,
        draw: (Canvas) -> Unit
    ) {
        checkOpen()
        if (foreignTarget != null && (foreignRevision != foreignTarget.getPixelRevision() ||
                    target!!.usesPremultipliedAlpha() != foreignTarget.usesPremultipliedAlpha())
        ) {
            foreignTarget.argbPixelsCopy?.let { target!!.setCommittedArgbPixels(it) }
            target!!.setPremultipliedAlpha(foreignTarget.usesPremultipliedAlpha())
        }
        val canvas = target?.canvasForDrawing(sourceImage, replaceContents)
            ?: checkNotNull(borrowedCanvas) { "Drawing requires render() or a texture target" }
        // The borrowed frame owns a save level. Keep its native state until the
        // logical state changes; reading and rebuilding it for every sprite allocates
        // several matrix arrays and repeats JNI calls for the same clip.
        val restoreCount = if (target == null) {
            if (appliedState !== state) {
                if (appliedState?.clips === state.clips) {
                    // Clips are already in device space. Moving/rotating the next
                    // sprite only needs a matrix update, including a return to identity.
                    canvas.setMatrix(frameBaseMatrix.makeConcat(state.matrix))
                } else {
                    canvas.restoreToCount(frameStateRestoreCount)
                    canvas.save()
                    applyState(canvas, frameBaseMatrix)
                }
                appliedState = state
            }
            null
        } else if (state === INITIAL_STATE) {
            // The common terrain batch has no transforms or clips to install.
            null
        } else {
            canvas.save().also { applyState(canvas, canvas.localToDeviceAsMatrix33) }
        }
        try {
            draw(canvas)
        } finally {
            if (restoreCount != null) canvas.restoreToCount(restoreCount)
            target?.rendered()
            if (foreignTarget != null) {
                foreignTarget.setCommittedArgbPixels(checkNotNull(target!!.argbPixelsCopy))
                foreignTarget.setPremultipliedAlpha(false)
                foreignRevision = foreignTarget.getPixelRevision()
            }
        }
    }

    private fun applyState(canvas: Canvas, base: Matrix33) {
        for ((rect, matrix) in state.clips) {
            canvas.setMatrix(base.makeConcat(matrix))
            canvas.clipRect(rect, false)
        }
        if (state !== INITIAL_STATE) canvas.setMatrix(base.makeConcat(state.matrix))
    }

    private fun checkOpen() {
        check(!closed && !resources.isClosed) { "Renderer is closed" }
    }

    private fun alignedX(x: Float, width: Float, paint: Paint?): Float = when (paint?.textAlign()) {
        Paint.Align.CENTER -> x - width / 2f
        Paint.Align.RIGHT -> x - width
        else -> x
    }

    private data class Clip(val rect: SkiaRect, val matrix: Matrix33)
    private data class CanvasState(val matrix: Matrix33 = Matrix33.IDENTITY, val clips: List<Clip> = emptyList())

    private companion object {
        val INITIAL_STATE = CanvasState()
        val BACKEND_CAPABILITIES = GraphicsBackendCapabilities(
            clearLayerBuffersBeforeCopy = true,
            requiresImageTintColorFilter = false,
            supportsSmoothFogLayerBuffers = false,
        )
    }
}

private fun Rect.toSkia() = SkiaRect(a.toFloat(), b.toFloat(), c.toFloat(), d.toFloat())
private fun RectF.toSkia() = SkiaRect(a, b, c, d)

private fun rotationMatrix(degrees: Float, pivotX: Float, pivotY: Float): Matrix33 {
    if (degrees == 0f && pivotX.isFinite() && pivotY.isFinite()) return Matrix33.IDENTITY
    val radians = Math.toRadians(degrees.toDouble())
    val cosine = cos(radians).toFloat()
    val sine = sin(radians).toFloat()
    return Matrix33(
        cosine, -sine, pivotX - pivotX * cosine + pivotY * sine,
        sine, cosine, pivotY - pivotY * cosine - pivotX * sine,
        0f, 0f, 1f,
    )
}
