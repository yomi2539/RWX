package io.github.rwx.map

import com.corrodinggames.rts.game.map.MapLayer
import com.corrodinggames.rts.game.map.TileMap
import com.corrodinggames.rts.gameFramework.file.FileHelper
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.ByteArrayInputStream
import java.io.InputStream
import javax.xml.parsers.DocumentBuilderFactory

data class TileMapPreviewLayer(
    val name: String,
    val width: Int,
    val height: Int,
    val opacity: Float,
    val visible: Boolean,
    val gids: IntArray,
)

data class TileMapPreviewTileset(
    val firstGid: Int,
    val tileWidth: Int,
    val tileHeight: Int,
    val margin: Int,
    val spacing: Int,
    val columns: Int,
    val imageBytes: ByteArray?,
    val tileProperties: Map<Int, Map<String, String>> = emptyMap(),
)

data class TileMapPreview(
    val width: Int,
    val height: Int,
    val tileWidth: Int,
    val tileHeight: Int,
    val layers: List<TileMapPreviewLayer>,
    val tilesets: List<TileMapPreviewTileset>
)

object TileMapPreviewLoader {
    private const val MAX_MAP_CELLS = 9_000_000

    fun load(mapPath: String): TileMapPreview? = runCatching { parse(mapPath) }.getOrNull()

    private fun parse(mapPath: String): TileMapPreview? {
        val document = TileMap.openMapInputStreamWithMovedFallback(mapPath)?.use(::parseXml) ?: return null
        val root = document.documentElement ?: return null
        val width = root.getAttribute("width").toIntOrNull() ?: return null
        val height = root.getAttribute("height").toIntOrNull() ?: return null
        if (width <= 0 || height <= 0) return null
        if (width.toLong() * height.toLong() > MAX_MAP_CELLS) return null
        val mapTileWidth = root.getAttribute("tilewidth").toIntOrNull()?.takeIf { it > 0 } ?: 0
        val mapTileHeight = root.getAttribute("tileheight").toIntOrNull()?.takeIf { it > 0 } ?: 0
        val mapDir = mapPath.replace('\\', '/').substringBeforeLast('/', "")

        val tilesets = mutableListOf<TileMapPreviewTileset>()
        val tileNodes = root.getElementsByTagName("tileset")
        for (index in 0 until tileNodes.length) {
            val reference = tileNodes.item(index) as? Element ?: continue
            val firstGid = reference.getAttribute("firstgid").toIntOrNull() ?: continue
            val parsed = parseTileset(reference, mapDir, mapTileWidth, mapTileHeight) ?: continue
            tilesets += parsed.copy(firstGid = firstGid)
        }
        if (tilesets.isEmpty()) return null

        val layers = mutableListOf<TileMapPreviewLayer>()
        val layerNodes = root.getElementsByTagName("layer")
        for (index in 0 until layerNodes.length) {
            val layer = layerNodes.item(index) as? Element ?: continue
            val name = layer.getAttribute("name")
            if (name.equals("set", ignoreCase = true) || name.equals("set-disabled", ignoreCase = true)) continue
            val parsedLayer = parseLayer(layer, width, height) ?: continue
            if (parsedLayer.gids.none { it and GID_MASK != 0 }) continue
            layers += parsedLayer
            //if (name.equals("units",true))
        }
        if (layers.isEmpty()) return null

        return TileMapPreview(
            width = width,
            height = height,
            tileWidth = mapTileWidth,
            tileHeight = mapTileHeight,
            layers = layers,
            tilesets = tilesets
        )
    }

    private fun parseTileset(
        reference: Element,
        mapDir: String,
        mapTileWidth: Int,
        mapTileHeight: Int,
    ): TileMapPreviewTileset? {
        val source = reference.getAttribute("source").trim()
        val element: Element
        val tilesetDir: String
        if (source.isNotEmpty()) {
            val sourceCandidates = buildList {
                add(source)
                add(joinPath(mapDir, source))
                add("tilesets/$source")
                addAll(suffixCandidates("tilesets/", source))
            }
            val tsx = readFirst(sourceCandidates) ?: return null
            element = tsx.bytes.inputStream().use(::parseXml).documentElement ?: return null
            tilesetDir = tsx.path.substringBeforeLast('/', "")
        } else {
            element = reference
            tilesetDir = mapDir
        }

        val tileWidth = element.getAttribute("tilewidth").toIntOrNull()?.takeIf { it > 0 }
            ?: mapTileWidth.takeIf { it > 0 } ?: return null
        val tileHeight = element.getAttribute("tileheight").toIntOrNull()?.takeIf { it > 0 }
            ?: mapTileHeight.takeIf { it > 0 } ?: return null
        val margin = element.getAttribute("margin").toIntOrNull()?.coerceAtLeast(0) ?: 0
        val spacing = element.getAttribute("spacing").toIntOrNull()?.coerceAtLeast(0) ?: 0
        val columns = element.getAttribute("columns").toIntOrNull()?.coerceAtLeast(0) ?: 0

        val embedded = findProperty(element, "embedded_png")
        val imageElement = element.getElementsByTagName("image").item(0) as? Element
        val imageSource = imageElement?.getAttribute("source")?.trim().orEmpty()
        val imageBytes = when {
            embedded != null -> decodeEmbedded(embedded)
            imageSource.isNotEmpty() -> {
                val baseName = imageSource.substringAfterLast('/').substringAfterLast('\\')
                val candidates = buildList {
                    add(imageSource)
                    add(joinPath(tilesetDir, imageSource))
                    if (tilesetDir != mapDir) add(joinPath(mapDir, imageSource))
                    add("tilesets/$imageSource")
                    add("tilesets/bitmaps/$baseName")
                    add(joinPath(mapDir, "tilesets/bitmaps/$baseName"))
                    addAll(suffixCandidates("tilesets/bitmaps/", imageSource))
                }
                readFirst(candidates)?.bytes
            }
            else -> null
        }
        if (imageBytes == null) return null
        return TileMapPreviewTileset(
            firstGid = 0,
            tileWidth = tileWidth,
            tileHeight = tileHeight,
            margin = margin,
            spacing = spacing,
            columns = columns,
            imageBytes = imageBytes,
            tileProperties = parseTileProperties(element),
        )
    }

    private fun parseTileProperties(tileset: Element): Map<Int, Map<String, String>> {
        val result = HashMap<Int, Map<String, String>>()
        val children = tileset.childNodes
        for (index in 0 until children.length) {
            val tile = children.item(index) as? Element ?: continue
            if (!tile.tagName.equals("tile", ignoreCase = true)) continue
            val id = tile.getAttribute("id").toIntOrNull() ?: continue
            val properties = directChild(tile, "properties") ?: continue
            val values = HashMap<String, String>()
            val propertyNodes = properties.childNodes
            for (propertyIndex in 0 until propertyNodes.length) {
                val property = propertyNodes.item(propertyIndex) as? Element ?: continue
                if (!property.tagName.equals("property", ignoreCase = true)) continue
                val name = property.getAttribute("name").trim().lowercase()
                if (name.isEmpty()) continue
                val value = property.getAttribute("value").ifEmpty { property.textContent.orEmpty().trim() }
                values[name] = value
            }
            if (values.isNotEmpty()) result[id] = values
        }
        return result
    }

    private fun parseLayer(layer: Element, mapWidth: Int, mapHeight: Int): TileMapPreviewLayer? {
        val name = layer.getAttribute("name")
        val width = layer.getAttribute("width").toIntOrNull()?.takeIf { it > 0 } ?: mapWidth
        val height = layer.getAttribute("height").toIntOrNull()?.takeIf { it > 0 } ?: mapHeight
        val count = width.toLong() * height.toLong()
        if (count !in 1..MAX_MAP_CELLS) return null
        val opacity = layer.getAttribute("opacity").toFloatOrNull()?.coerceIn(0f, 1f) ?: 1f
        val visibleAttr = layer.getAttribute("visible")
        val visible = visibleAttr != "0" && !visibleAttr.equals("false", ignoreCase = true)
        val data = layer.getElementsByTagName("data").item(0) as? Element ?: return null
        val encoding = data.getAttribute("encoding").trim().lowercase()
        val compression = data.getAttribute("compression").trim().lowercase()
        val gids = when (encoding) {
            "base64" -> decodeBase64Layer(data.textContent.orEmpty(), compression, count.toInt())
            "", "csv" -> parseCsvLayer(data.textContent.orEmpty(), count.toInt())
            "xml" -> parseXmlLayer(data, count.toInt())
            else -> if (data.getElementsByTagName("tile").length > 0) {
                parseXmlLayer(data, count.toInt())
            } else {
                null
            }
        } ?: return null
        return TileMapPreviewLayer(
            name = name,
            width = width,
            height = height,
            opacity = opacity,
            visible = visible,
            gids = gids,
        )
    }

    private fun decodeBase64Layer(text: String, compression: String, count: Int): IntArray? {
        val raw = runCatching {
            MapLayer.decodeCompressedBase64Stream(text, "base64", compression).use { it.readBytes() }
        }.getOrNull() ?: return null
        val gids = IntArray(count)
        var offset = 0
        var index = 0
        while (index < count && offset + 3 < raw.size) {
            gids[index++] = (raw[offset].toInt() and 0xFF) or
                ((raw[offset + 1].toInt() and 0xFF) shl 8) or
                ((raw[offset + 2].toInt() and 0xFF) shl 16) or
                ((raw[offset + 3].toInt() and 0xFF) shl 24)
            offset += 4
        }
        return gids
    }

    private fun parseCsvLayer(text: String, count: Int): IntArray {
        val gids = IntArray(count)
        var index = 0
        for (token in text.split(',')) {
            if (index >= count) break
            val value = token.trim().toLongOrNull() ?: continue
            gids[index++] = value.toInt()
        }
        return gids
    }

    private fun parseXmlLayer(data: Element, count: Int): IntArray {
        val gids = IntArray(count)
        val tiles = data.getElementsByTagName("tile")
        val limit = minOf(count, tiles.length)
        for (index in 0 until limit) {
            val tile = tiles.item(index) as? Element ?: continue
            val value = tile.getAttribute("gid").toLongOrNull() ?: continue
            gids[index] = value.toInt()
        }
        return gids
    }

    private fun parseXml(input: InputStream): Document {
        val factory = DocumentBuilderFactory.newInstance()
        factory.isValidating = false
        val builder = factory.newDocumentBuilder()
        builder.setEntityResolver { _, _ -> InputSource(ByteArrayInputStream(ByteArray(0))) }
        return builder.parse(input)
    }

    private fun findProperty(element: Element, name: String): String? {
        val properties = directChild(element, "properties") ?: return null
        val children = properties.childNodes
        for (index in 0 until children.length) {
            val property = children.item(index) as? Element ?: continue
            if (!property.tagName.equals("property", ignoreCase = true)) continue
            if (!property.getAttribute("name").equals(name, ignoreCase = true)) continue
            val value = property.getAttribute("value")
            if (value.isNotEmpty()) return value
            val text = property.textContent?.trim()
            if (!text.isNullOrEmpty()) return text
        }
        return null
    }

    private fun directChild(element: Element, tagName: String): Element? {
        val children = element.childNodes
        for (index in 0 until children.length) {
            val child = children.item(index) as? Element ?: continue
            if (child.tagName.equals(tagName, ignoreCase = true)) return child
        }
        return null
    }

    private fun decodeEmbedded(encoded: String): ByteArray? = runCatching {
        MapLayer.decodeCompressedBase64Stream(encoded, "base64", "").use { it.readBytes() }
    }.getOrNull()

    private data class LoadedBytes(val path: String, val bytes: ByteArray)

    private fun readFirst(candidates: List<String>): LoadedBytes? {
        for (candidate in candidates.asSequence().map { it.trim() }.filter { it.isNotEmpty() }.distinct()) {
            val bytes = runCatching {
                FileHelper.openFileByPath(FileHelper.convertAbstractPath(candidate))?.use { it.readBytes() }
            }.getOrNull()
            if (bytes != null && bytes.isNotEmpty()) return LoadedBytes(candidate, bytes)
        }
        return null
    }

    private fun suffixCandidates(prefix: String, path: String): List<String> {
        val parts = path.replace('\\', '/').split('/').filter { it.isNotEmpty() }
        val result = mutableListOf<String>()
        for (take in listOf(3, 2, 1)) {
            if (parts.size >= take) {
                result += prefix + parts.takeLast(take).joinToString("/")
            }
        }
        return result
    }

    private fun joinPath(base: String, child: String): String {
        if (base.isEmpty()) return child.trimStart('/', '\\')
        return base.trimEnd('/', '\\') + "/" + child.trimStart('/', '\\')
    }

    private const val GID_MASK = 0x1FFFFFFF
}
