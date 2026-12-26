package io.github.rwx.i18n

import java.text.MessageFormat
import java.util.*

open class I18nText(
    val key: String,
) {
    private var formatter: MessageFormat? = null
    private var cachedLocale: Locale? = null
    private var cachedPattern: String? = null

    fun text(locale: Locale = I18nRuntime.currentLocale): String = I18nRuntime.text(key, locale)

    fun format(locale: Locale = I18nRuntime.currentLocale, vararg args: Any?): String {
        val pattern = text(locale)
        if (args.isEmpty()) return pattern
        val cached = formatter
        val messageFormat = if (cached == null || cachedLocale != locale || cachedPattern != pattern) {
            MessageFormat(pattern, locale).also {
                formatter = it
                cachedLocale = locale
                cachedPattern = pattern
            }
        } else cached
        return messageFormat.format(args)
    }

    operator fun invoke(vararg args: Any?): String = format(I18nRuntime.currentLocale, *args)

    override fun toString(): String = text()
}

open class I18nNode(key: String) : I18nText(key)
