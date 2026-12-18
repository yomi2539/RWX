package io.github.rwx.ui.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import io.github.rwx.map.TileMapPreview
import io.github.rwx.map.TileMapPreviewLoader
import io.github.rwx.map.TileMapPreviewTileset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.math.max

private const val GENERATED_PREVIEW_MAX_SIZE = 500
private const val GENERATED_PREVIEW_CACHE_SIZE = 24
private const val GID_MASK = 0x1FFFFFFF

private val generatedPreviewLock = Any()
private val generatedPreviewCache = object : LinkedHashMap<String, ImageBitmap?>(16, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap?>?): Boolean =
        size > GENERATED_PREVIEW_CACHE_SIZE
}

internal suspend fun generateMapPreview(mapPath: String, revision: Long): ImageBitmap? = withContext(Dispatchers.IO) {
    if (!mapPath.endsWith(".tmx", ignoreCase = true)) return@withContext null
    val key = "$revision\u0000$mapPath"
    synchronized(generatedPreviewLock) {
        if (generatedPreviewCache.containsKey(key)) return@withContext generatedPreviewCache[key]
    }
    val bitmap = runCatching { buildMapPreview(mapPath) }.getOrNull()
    synchronized(generatedPreviewLock) { generatedPreviewCache[key] = bitmap }
    bitmap
}

private fun buildMapPreview(mapPath: String): ImageBitmap? {
    val source = TileMapPreviewLoader.load(mapPath) ?: return null
    val outW = scaledDimension(source.width, source)
    val outH = scaledDimension(source.height, source)
    if (outW <= 0 || outH <= 0) return null

    val output = ImageBitmap(outW, outH)
    val canvas = Canvas(output)
    val decodedTilesets = HashMap<Int, ImageBitmap?>()
    CanvasDrawScope().draw(
        density = Density(1f),
        layoutDirection = LayoutDirection.Ltr,
        canvas = canvas,
        size = Size(outW.toFloat(), outH.toFloat()),
    ) {
        for (layer in source.layers) {
            if (!layer.visible || layer.opacity <= 0f) continue
            for (row in 0 until layer.height) {
                val dstTop = row * outH / source.height
                val dstBottom = (row + 1) * outH / source.height
                if (dstBottom <= dstTop) continue
                for (col in 0 until layer.width) {
                    val gid = layer.gids[row * layer.width + col]
                    val tileId = gid and GID_MASK
                    if (tileId == 0) continue
                    val dstLeft = col * outW / source.width
                    val dstRight = (col + 1) * outW / source.width
                    if (dstRight <= dstLeft) continue

                    val tilesetIndex = findTilesetIndex(source, tileId) ?: continue
                    val tileset = source.tilesets[tilesetIndex]
                    val image = decodedTilesets.getOrPut(tilesetIndex) { decodeTileset(tileset) } ?: continue
                    val strideX = tileset.tileWidth + tileset.spacing
                    val strideY = tileset.tileHeight + tileset.spacing
                    if (strideX <= 0 || strideY <= 0 || tileset.tileWidth <= 0 || tileset.tileHeight <= 0) continue
                    val columns = if (tileset.columns > 0) {
                        tileset.columns
                    } else {
                        max(1, (image.width - 2 * tileset.margin + tileset.spacing) / strideX)
                    }
                    val localId = tileId - tileset.firstGid
                    if (localId < 0) continue
                    val srcLeft = tileset.margin + (localId % columns) * strideX
                    val srcTop = tileset.margin + (localId / columns) * strideY
                    if (srcLeft < 0 || srcTop < 0) continue
                    if (srcLeft + tileset.tileWidth > image.width || srcTop + tileset.tileHeight > image.height) continue

                    val flipH = (gid and 0x80000000.toInt()) != 0
                    val flipV = (gid and 0x40000000) != 0
                    val flipD = (gid and 0x20000000) != 0
                    if (flipH || flipV || flipD) {
                        val centerX = (dstLeft + dstRight) / 2f
                        val centerY = (dstTop + dstBottom) / 2f
                        withTransform({
                            translate(centerX, centerY)
                            if (flipD) {
                                scale(1f, -1f, Offset.Zero)
                                rotate(90f, Offset.Zero)
                            }
                            if (flipV) scale(1f, -1f, Offset.Zero)
                            if (flipH) scale(-1f, 1f, Offset.Zero)
                            translate(-centerX, -centerY)
                        }) {
                            drawTile(
                                image = image,
                                tileset = tileset,
                                srcLeft = srcLeft,
                                srcTop = srcTop,
                                dstLeft = dstLeft,
                                dstTop = dstTop,
                                dstWidth = dstRight - dstLeft,
                                dstHeight = dstBottom - dstTop,
                                alpha = layer.opacity,
                            )
                        }
                    } else {
                        drawTile(
                            image = image,
                            tileset = tileset,
                            srcLeft = srcLeft,
                            srcTop = srcTop,
                            dstLeft = dstLeft,
                            dstTop = dstTop,
                            dstWidth = dstRight - dstLeft,
                            dstHeight = dstBottom - dstTop,
                            alpha = layer.opacity,
                        )
                    }
                }
            }
        }
        drawSpawnMarkers(source, outW, outH)
    }
    return output
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSpawnMarkers(
    source: TileMapPreview,
    outW: Int,
    outH: Int,
) {
    for (layer in source.layers) {
        if (!layer.name.equals("units", ignoreCase = true)) continue
        for (row in 0 until layer.height) {
            for (col in 0 until layer.width) {
                val gid = layer.gids[row * layer.width + col]
                val tileId = gid and GID_MASK
                if (tileId == 0) continue
                val tilesetIndex = findTilesetIndex(source, tileId) ?: continue
                val tileset = source.tilesets[tilesetIndex]
                val properties = tileset.tileProperties[tileId - tileset.firstGid] ?: continue
                val unit = properties["unit"] ?: properties["customunit"] ?: continue
                if (!unit.equals("commandCenter", ignoreCase = true)) continue
                val team = properties["team"]?.trim()?.toIntOrNull() ?: continue
                if (team < 0) continue
                val centerX = (col + 0.5f) * outW / source.width
                val centerY = (row + 0.5f) * outH / source.height
                drawSpawnMarker(centerX, centerY, team, outW, outH)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSpawnMarker(
    centerX: Float,
    centerY: Float,
    team: Int,
    outW: Int,
    outH: Int,
) {
    val diameter = max(12f, minOf(outW, outH) * 0.15f)
    val radius = max(2f, diameter * 0.44f)
    drawCircle(Color(0f, 0f, 0f, 0.55f), radius, Offset(centerX, centerY))
    drawPixelLabel((team + 1).toString(), centerX, centerY, radius * 1.2f, teamColor(team))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPixelLabel(
    label: String,
    centerX: Float,
    centerY: Float,
    maxHeight: Float,
    color: Color,
) {
    val glyphWidth = 3
    val glyphHeight = 5
    val gap = 1
    val totalColumns = label.length * glyphWidth + (label.length - 1) * gap
    val scale = max(1f, maxHeight / glyphHeight)
    val startX = centerX - totalColumns * scale / 2f
    val startY = centerY - glyphHeight * scale / 2f
    label.forEachIndexed { index, char ->
        val rows = DIGIT_ROWS[char - '0']
        val glyphX = startX + index * (glyphWidth + gap) * scale
        for (row in 0 until glyphHeight) {
            val bits = rows[row]
            for (col in 0 until glyphWidth) {
                if ((bits shr (glyphWidth - 1 - col)) and 1 == 1) {
                    drawRect(
                        color = color,
                        topLeft = Offset(glyphX + col * scale, startY + row * scale),
                        size = Size(scale, scale),
                    )
                }
            }
        }
    }
}

private fun teamColor(team: Int): Color {
    val color = TEAM_COLORS.getOrNull(team) ?: return Color.White
    return Color(color[0] / 255f, color[1] / 255f, color[2] / 255f, 1f)
}

private val TEAM_COLORS = arrayOf(
    intArrayOf(1, 255, 1),
    intArrayOf(247, 8, 9),
    intArrayOf(45, 50, 170),
    intArrayOf(255, 255, 4),
    intArrayOf(4, 254, 255),
    intArrayOf(233, 233, 234),
    intArrayOf(1, 2, 1),
    intArrayOf(255, 1, 255),
    intArrayOf(255, 139, 20),
    intArrayOf(163, 110, 221),
)

private val DIGIT_ROWS = arrayOf(
    intArrayOf(0b111, 0b101, 0b101, 0b101, 0b111),
    intArrayOf(0b010, 0b110, 0b010, 0b010, 0b111),
    intArrayOf(0b111, 0b001, 0b111, 0b100, 0b111),
    intArrayOf(0b111, 0b001, 0b111, 0b001, 0b111),
    intArrayOf(0b101, 0b101, 0b111, 0b001, 0b001),
    intArrayOf(0b111, 0b100, 0b111, 0b001, 0b111),
    intArrayOf(0b111, 0b100, 0b111, 0b101, 0b111),
    intArrayOf(0b111, 0b001, 0b010, 0b010, 0b010),
    intArrayOf(0b111, 0b101, 0b111, 0b101, 0b111),
    intArrayOf(0b111, 0b101, 0b111, 0b001, 0b111),
)

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTile(
    image: ImageBitmap,
    tileset: TileMapPreviewTileset,
    srcLeft: Int,
    srcTop: Int,
    dstLeft: Int,
    dstTop: Int,
    dstWidth: Int,
    dstHeight: Int,
    alpha: Float,
) {
    drawImage(
        image = image,
        srcOffset = IntOffset(srcLeft, srcTop),
        srcSize = IntSize(tileset.tileWidth, tileset.tileHeight),
        dstOffset = IntOffset(dstLeft, dstTop),
        dstSize = IntSize(dstWidth, dstHeight),
        alpha = alpha,
        filterQuality = FilterQuality.Low,
    )
}

private fun findTilesetIndex(source: TileMapPreview, tileId: Int): Int? {
    var best = -1
    for (index in source.tilesets.indices) {
        val firstGid = source.tilesets[index].firstGid
        if (firstGid <= tileId && (best < 0 || firstGid > source.tilesets[best].firstGid)) {
            best = index
        }
    }
    return best.takeIf { it >= 0 }
}

private fun scaledDimension(dimension: Int, source: TileMapPreview): Int {
    val longest = max(source.width, source.height)
    if (longest <= 0) return 0
    return max(1, ((dimension.toLong() * GENERATED_PREVIEW_MAX_SIZE + longest / 2) / longest).toInt())
}

private fun decodeTileset(tileset: TileMapPreviewTileset): ImageBitmap? =
    tileset.imageBytes?.let { bytes ->
        runCatching { bytes.decodeToImageBitmap() }.getOrNull()
    }
