package io.github.rwx.i18n

import io.github.rwx.LegacyAssetBridge
import java.io.InputStreamReader
import java.util.Locale
import java.util.Properties

object I18nRuntime {
    const val defaultLocaleTag: String = "en"
    private const val ASSET_DIR = "i18n"
    private const val BASE_FILE_NAME = "ui.properties"
    private val localizedFileNameRegex = Regex("^ui_(.+)\\.properties$")

    val supportedLocaleTags: Set<String> by lazy(::discoverLocaleTags)
    val supportedLocales: List<Locale> by lazy { supportedLocaleTags.map(Locale::forLanguageTag) }

    @Volatile
    var currentLocale: Locale = Locale.getDefault()
        private set

    private val lock = Any()

    @Volatile
    private var loadedLocaleTag: String? = null

    @Volatile
    private var loadedStrings: Map<String, String> = emptyMap()

    val translations: Map<String, String>
        get() = currentStrings()

    fun setLocale(locale: Locale) {
        synchronized(lock) {
            currentLocale = locale
            val tag = matchLocaleTag(locale)
            loadedStrings = loadStrings(tag)
            loadedLocaleTag = tag
        }
    }

    fun reload() {
        setLocale(currentLocale)
    }

    internal fun text(key: String, locale: Locale): String {
        val requestedTag = matchLocaleTag(locale)
        val currentTag = matchLocaleTag(currentLocale)
        val strings = if (requestedTag == currentTag) currentStrings() else loadStrings(requestedTag)
        return strings[key] ?: key
    }

    private fun currentStrings(): Map<String, String> {
        val tag = matchLocaleTag(currentLocale)
        if (loadedLocaleTag == tag) return loadedStrings
        synchronized(lock) {
            if (loadedLocaleTag != tag) {
                loadedStrings = loadStrings(tag)
                loadedLocaleTag = tag
            }
            return loadedStrings
        }
    }

    private fun discoverLocaleTags(): Set<String> {
        val tags = linkedSetOf(defaultLocaleTag)
        val fileNames = runCatching { LegacyAssetBridge.listAssets(ASSET_DIR).toList() }
            .getOrDefault(emptyList())
            .sorted()
        fileNames.forEach { fileName ->
            val suffix = localizedFileNameRegex.matchEntire(fileName)?.groupValues?.get(1) ?: return@forEach
            if (suffix.isNotBlank()) {
                tags += suffix.replace('_', '-')
            }
        }
        return tags
    }

    private fun matchLocaleTag(locale: Locale): String {
        val supported = supportedLocaleTags
        val exactTag = locale.toLanguageTag()
        supported.firstOrNull { it.equals(exactTag, ignoreCase = true) }?.let { return it }
        val language = locale.language
        if (language.isNotBlank()) {
            supported.firstOrNull { it.equals(language, ignoreCase = true) }?.let { return it }
            supported.firstOrNull { it.startsWith("$language-", ignoreCase = true) }?.let { return it }
        }
        return defaultLocaleTag.takeIf { it in supported } ?: supported.firstOrNull() ?: defaultLocaleTag
    }

    private fun loadStrings(localeTag: String): Map<String, String> {
        val result = LinkedHashMap<String, String>()
        result.putAll(loadProperties(BASE_FILE_NAME))
        if (!localeTag.equals(defaultLocaleTag, ignoreCase = true)) {
            result.putAll(loadProperties("ui_${localeTag.replace('-', '_')}.properties"))
        }
        return result
    }

    private fun loadProperties(fileName: String): Map<String, String> {
        val stream = runCatching { LegacyAssetBridge.openAsset("$ASSET_DIR/$fileName") }.getOrNull()
            ?: return emptyMap()
        return stream.use { input ->
            val properties = Properties()
            InputStreamReader(input, Charsets.UTF_8).use(properties::load)
            properties.stringPropertyNames().associateWith { key -> properties.getProperty(key) }
        }
    }
}

open class I18nCatalog {
    val defaultLocaleTag: String get() = I18nRuntime.defaultLocaleTag
    val supportedLocaleTags: Set<String> get() = I18nRuntime.supportedLocaleTags
    val supportedLocales: List<Locale> get() = I18nRuntime.supportedLocales
    val currentLocale: Locale get() = I18nRuntime.currentLocale
    val translations: Map<String, String> get() = I18nRuntime.translations

    fun setLocale(locale: Locale) = I18nRuntime.setLocale(locale)
    fun reloadTranslations() = I18nRuntime.reload()
}
