package io.github.rwx.build

import java.io.File
import java.util.*

object I18nFileParsers {
    fun parseProperties(file: File): LinkedHashMap<String, String> {
        val properties = Properties()
        file.reader(Charsets.UTF_8).use(properties::load)
        return properties.stringPropertyNames()
            .sorted().associateWithTo(linkedMapOf()) { key -> properties.getProperty(key) }
    }
}
