package uk.edbetter.kemdaily.platform

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.DialogProperties
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.number
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSTimeZone
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages
import platform.Foundation.timeZoneForSecondsFromGMT

/** The app's own language choice replaces the system list, so this covers both. */
private fun localeTag(): String = NSLocale.preferredLanguages.firstOrNull() as? String ?: "en"

actual fun currentLanguage(): String = localeTag().substringBefore('-').substringBefore('_')

private fun formatter(pattern: String) = NSDateFormatter().apply {
    calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    locale = NSLocale(localeIdentifier = localeTag())
    timeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)
    dateFormat = pattern
}

actual fun LocalDate.formatLocalized(pattern: String): String {
    val calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    calendar.timeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)
    val parts = NSDateComponents()
    parts.year = year.toLong()
    parts.month = month.number.toLong()
    parts.day = day.toLong()
    return calendar.dateFromComponents(parts)?.let(formatter(pattern)::stringFromDate) ?: toString()
}

actual fun YearMonth.formatLocalized(pattern: String): String = firstDay.formatLocalized(pattern)

actual fun narrowWeekdayNames(): List<String> {
    // Foundation starts the week on Sunday.
    val names = formatter("d").veryShortStandaloneWeekdaySymbols.map { it.toString() }
    return names.drop(1) + names.first()
}

class UserDefaultsStore(private val defaults: NSUserDefaults) : KeyValueStore {
    override val all: Map<String, Any?>
        get() = defaults.dictionaryRepresentation().entries.associate { (key, value) -> key.toString() to value }
    override fun contains(key: String) = defaults.objectForKey(key) != null
    override fun getString(key: String, default: String?): String? = defaults.stringForKey(key) ?: default
    override fun getInt(key: String, default: Int) = (defaults.objectForKey(key) as? NSNumber)?.intValue ?: default
    override fun getBoolean(key: String, default: Boolean) = (defaults.objectForKey(key) as? NSNumber)?.boolValue ?: default
    override fun edit(): KeyValueStore.Editor = object : KeyValueStore.Editor {
        override fun putString(key: String, value: String?) = also {
            if (value == null) defaults.removeObjectForKey(key) else defaults.setObject(value, key)
        }
        override fun putInt(key: String, value: Int) = also { defaults.setInteger(value.toLong(), key) }
        override fun putBoolean(key: String, value: Boolean) = also { defaults.setBool(value, key) }
        override fun remove(key: String) = also { defaults.removeObjectForKey(key) }
        override fun apply() = Unit
    }
}

@OptIn(ExperimentalComposeUiApi::class)
actual val fullScreenDialog =
    DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false, usePlatformInsets = false)
