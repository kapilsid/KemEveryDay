package uk.edbetter.kemdaily.platform

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import uk.edbetter.kemdaily.data.LeaderboardService

/** Small values saved on the device: SharedPreferences on Android, NSUserDefaults on iOS. */
interface KeyValueStore {
    val all: Map<String, Any?>
    fun contains(key: String): Boolean
    fun getString(key: String, default: String?): String?
    fun getInt(key: String, default: Int): Int
    fun getBoolean(key: String, default: Boolean): Boolean
    fun edit(): Editor

    interface Editor {
        fun putString(key: String, value: String?): Editor
        fun putInt(key: String, value: Int): Editor
        fun putBoolean(key: String, value: Boolean): Editor
        fun remove(key: String): Editor
        fun apply()
    }
}

/** What the view model needs from the phone; lives as long as the app. */
interface AppServices {
    val store: KeyValueStore
    val leaderboard: LeaderboardService
    /** Low-memory phones get calmer effects. */
    val lowRam: Boolean
    /** The daily reminder setting changed, or may need scheduling again. */
    fun refreshReminder()
}

enum class Haptic { SUCCESS, LIGHT, ERROR }
enum class VoiceActor { MENDELEEV, AGENT_M }

/** Reads the intro aloud. */
interface Voice {
    fun say(text: String, actor: VoiceActor)
    fun stop()
    fun shutdown()
}

/** What the screens need from the phone; tied to the visible window. */
interface PlatformUi {
    val versionName: String
    /** Store addresses of the Kemistri app, best first. Empty hides the card (no iPhone version to link to). */
    val kemistriAppLinks: List<String>
    fun haptic(haptic: Haptic)
    /** Plays mono 16-bit sound without blocking the caller. */
    fun playSound(samples: ShortArray, sampleRate: Int)
    fun createVoice(): Voice
    fun toast(text: String)
    /** Returns false when nothing on the phone can open [url]. */
    fun openUrl(url: String): Boolean
    /** Both return false when the share sheet could not open. */
    fun shareText(text: String, title: String): Boolean
    fun shareImage(image: ImageBitmap, fileName: String, text: String, title: String): Boolean
    /** Asks for notification permission if needed, then reports whether reminders may be shown. */
    fun requestReminderPermission(onResult: (Boolean) -> Unit)
    /** Applies the saved in-app language to the running app. */
    fun applyLanguage(tag: String)
    /** Shows an ad when one is ready, then always calls [next]. */
    fun showAdThen(next: () -> Unit)
    val adPrivacyOptionsRequired: Boolean
    fun showAdPrivacyOptions()
}

val LocalPlatformUi = staticCompositionLocalOf<PlatformUi> { error("No PlatformUi provided") }

/** A dialog that covers the whole screen, behind the status bar too. */
expect val fullScreenDialog: DialogProperties

/** The language now in use for text and dates, such as "en". */
expect fun currentLanguage(): String

/** Formats with a date pattern such as "d MMMM yyyy" in the current language. */
expect fun LocalDate.formatLocalized(pattern: String): String
expect fun YearMonth.formatLocalized(pattern: String): String

/** One-letter weekday names, Monday first, in the current language. */
expect fun narrowWeekdayNames(): List<String>

/** Text for code that is not a composable, such as share messages. The result is read from the app package. */
fun textNow(resource: StringResource, vararg args: Any): String = runBlocking { getString(resource, *args) }
fun pluralTextNow(resource: PluralStringResource, quantity: Int, vararg args: Any): String =
    runBlocking { getPluralString(resource, quantity, *args) }
