package uk.edbetter.kemdaily

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** Wraps a base [Context] with the user's selected locale so string resources resolve correctly. */
object LocaleManager {
    fun wrap(context: Context, languageTag: String?): Context {
        val language = AppLanguage.fromTag(languageTag)
        if (language == AppLanguage.SYSTEM) return context

        val locale = Locale.forLanguageTag(language.tag)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}

