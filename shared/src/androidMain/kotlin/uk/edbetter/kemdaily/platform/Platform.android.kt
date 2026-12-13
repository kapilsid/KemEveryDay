package uk.edbetter.kemdaily.platform

import android.content.SharedPreferences
import androidx.compose.ui.window.DialogProperties
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaYearMonth

actual fun currentLanguage(): String = Locale.getDefault().language

actual fun LocalDate.formatLocalized(pattern: String): String =
    toJavaLocalDate().format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))

actual fun YearMonth.formatLocalized(pattern: String): String =
    toJavaYearMonth().format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))

actual fun narrowWeekdayNames(): List<String> =
    java.time.DayOfWeek.entries.map { it.getDisplayName(TextStyle.NARROW, Locale.getDefault()) }

/** Keeps using the preferences file of earlier versions, so players keep their progress. */
class SharedPreferencesStore(private val prefs: SharedPreferences) : KeyValueStore {
    override val all: Map<String, Any?> get() = prefs.all
    override fun contains(key: String) = prefs.contains(key)
    override fun getString(key: String, default: String?): String? = prefs.getString(key, default)
    override fun getInt(key: String, default: Int) = prefs.getInt(key, default)
    override fun getBoolean(key: String, default: Boolean) = prefs.getBoolean(key, default)
    override fun edit(): KeyValueStore.Editor = object : KeyValueStore.Editor {
        private val editor = prefs.edit()
        override fun putString(key: String, value: String?) = also { editor.putString(key, value) }
        override fun putInt(key: String, value: Int) = also { editor.putInt(key, value) }
        override fun putBoolean(key: String, value: Boolean) = also { editor.putBoolean(key, value) }
        override fun remove(key: String) = also { editor.remove(key) }
        override fun apply() = editor.apply()
    }
}

actual val fullScreenDialog = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
