package io.github.rwx.mod.impl

import com.corrodinggames.rts.game.map.MapObject
import com.corrodinggames.rts.game.map.MapObjectLayer
import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.file.FileHelper
import io.github.rwx.mod.api.GameModeMapData
import io.github.rwx.mod.api.MapObjectData
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.ByteArrayInputStream
import java.util.Properties
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

internal object MapObjectBridge {
    fun objects(): List<MapObjectData> = GameEngine.getInstance()?.tileMap?.objectsLayer?.mapObjects.orEmpty()
        .mapIndexed { index, native ->
            MapObjectData(
                native.properties?.getProperty("id")?.takeIf(String::isNotBlank)
                    ?: native.name?.takeIf(String::isNotBlank) ?: "object-$index",
                native.type.orEmpty(), native.x, native.y, native.width, native.height, native.properties.toStrings()
            )
        }

    fun properties(): Map<String, String> = GameEngine.getInstance()?.tileMap?.objectsLayer
        ?.findObjectByName("map_info")?.properties.toStrings()

    fun update(types: Set<String>, data: GameModeMapData) {
        val engine = checkNotNull(GameEngine.getInstance()) { "No game loaded" }
        val map = checkNotNull(engine.tileMap) { "No map loaded" }
        val document = newDocument()
        val layer = map.objectsLayer ?: MapObjectLayer(document.createElement("objectgroup").apply {
            setAttribute("name", "Triggers")
        }, map).also { map.objectsLayer = it }
        val replacements = data.objects.map { objectData ->
            require("unit" !in objectData.properties && "customUnit" !in objectData.properties) {
                "Use the unit spawn API to create units"
            }
            MapObject(objectElement(document, objectData), map, layer).apply {
                x = objectData.x; y = objectData.y; width = objectData.width; height = objectData.height
                tileRect.a(x, y, x + width, y + height)
            }
        }
        layer.mapObjects.removeIf { native -> types.any { it.equals(native.type, true) } }
        layer.mapObjects.addAll(replacements)
        val info = layer.findObjectByName("map_info") ?: MapObject(document.createElement("object").apply {
            setAttribute("name", "map_info"); setAttribute("x", "0"); setAttribute("y", "0")
        }, map, layer).also { layer.mapObjects.add(it) }
        if (info.properties == null) info.properties = Properties()
        data.properties.forEach { (name, value) ->
            removePropertyIgnoreCase(info.properties, name)
            if (value != null) info.properties.setProperty(name, value)
        }
    }

    fun export(path: String, types: Set<String>, data: GameModeMapData) {
        val builder = DocumentBuilderFactory.newInstance().apply { isValidating = false }.newDocumentBuilder()
        builder.setEntityResolver { _, _ -> InputSource(ByteArrayInputStream(ByteArray(0))) }
        val document = checkNotNull(FileHelper.openFileByPath(path)) { "Exported map could not be opened" }
            .use(builder::parse)
        val root = document.documentElement
        val groups = root.getElementsByTagName("objectgroup")
        val triggers = (0 until groups.length).map { groups.item(it) as Element }
            .firstOrNull { it.getAttribute("name").equals("Triggers", true) }
            ?: document.createElement("objectgroup").apply { setAttribute("name", "Triggers"); root.appendChild(this) }
        val objects = triggers.getElementsByTagName("object")
        for (index in objects.length - 1 downTo 0) {
            val objectData = objects.item(index) as Element
            if (types.any { it.equals(objectData.getAttribute("type"), true) }) triggers.removeChild(objectData)
        }
        val info = (0 until objects.length).map { objects.item(it) as Element }
            .firstOrNull { it.getAttribute("name").equals("map_info", true) }
            ?: document.createElement("object").apply {
                setAttribute("name", "map_info"); setAttribute("x", "0"); setAttribute("y", "0"); triggers.appendChild(
                this
            )
            }
        val properties = info.getElementsByTagName("properties").item(0) as? Element
            ?: document.createElement("properties").also(info::appendChild)
        data.properties.forEach { (name, value) ->
            val entries = properties.getElementsByTagName("property")
            for (index in entries.length - 1 downTo 0) {
                val entry = entries.item(index) as Element
                if (entry.getAttribute("name").equals(name, ignoreCase = true)) properties.removeChild(entry)
            }
            if (value != null) properties.appendChild(propertyElement(document, name, value))
        }
        var nextId = (root.getAttribute("nextobjectid").toIntOrNull() ?: 1).coerceAtLeast(1)
        val existing = root.getElementsByTagName("object")
        for (index in 0 until existing.length) {
            nextId = maxOf(nextId, ((existing.item(index) as Element).getAttribute("id").toIntOrNull() ?: 0) + 1)
        }
        if (info.getAttribute("id").isBlank()) info.setAttribute("id", (nextId++).toString())
        data.objects.forEach { objectData ->
            triggers.appendChild(objectElement(document, objectData).apply {
                setAttribute(
                    "id",
                    (nextId++).toString()
                )
            })
        }
        root.setAttribute("nextobjectid", nextId.toString())
        checkNotNull(
            FileHelper.openOutputStreamByPath(
                FileHelper.convertAbstractPath(path),
                false
            )
        ) { "Exported map could not be written" }.use {
            TransformerFactory.newInstance().newTransformer().transform(DOMSource(document), StreamResult(it))
        }
    }

    private fun objectElement(document: Document, data: MapObjectData): Element =
        document.createElement("object").apply {
            setAttribute("name", data.id); setAttribute("type", data.type)
            setAttribute("x", data.x.toString()); setAttribute("y", data.y.toString())
            setAttribute("width", data.width.toString()); setAttribute("height", data.height.toString())
            appendChild(document.createElement("properties").apply {
                data.properties.forEach { (name, value) -> appendChild(propertyElement(document, name, value)) }
            })
        }

    private fun propertyElement(document: Document, name: String, value: String) =
        document.createElement("property").apply {
            setAttribute("name", name); setAttribute("value", value)
        }

    private fun removePropertyIgnoreCase(properties: Properties, name: String) {
        properties.stringPropertyNames().filter { it.equals(name, ignoreCase = true) }
            .forEach(properties::remove)
    }

    private fun Properties?.toStrings(): Map<String, String> {
        val result = java.util.TreeMap<String, String>(String.CASE_INSENSITIVE_ORDER)
        this?.stringPropertyNames()?.forEach { result[it] = getProperty(it) }
        return result
    }

    private fun newDocument() = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
}
