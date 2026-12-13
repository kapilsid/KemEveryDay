package uk.edbetter.kemdaily

/**
 * App language options. "system" follows the device language; every other entry maps to a
 * values-xx resource folder that ships translated strings.
 */
enum class AppLanguage(val tag: String, val displayName: String) {
    SYSTEM("system", "System default"),
    ENGLISH("en", "English"),
    SPANISH("es", "Español"),
    FRENCH("fr", "Français"),
    GERMAN("de", "Deutsch"),
    PORTUGUESE("pt", "Português"),
    HINDI("hi", "हिन्दी"),
    CHINESE("zh", "中文"),
    JAPANESE("ja", "日本語"),
    RUSSIAN("ru", "Русский"),
    INDONESIAN("id", "Bahasa Indonesia"),
    TURKISH("tr", "Türkçe"),
    PERSIAN("fa", "فارسی"),
    YORUBA("yo", "Yorùbá");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: SYSTEM
    }
}
