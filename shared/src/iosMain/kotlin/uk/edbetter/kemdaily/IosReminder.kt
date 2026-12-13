package uk.edbetter.kemdaily

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import uk.edbetter.kemdaily.core.time.todayUtcDate
import uk.edbetter.kemdaily.data.LocalRepository
import uk.edbetter.kemdaily.platform.textNow
import uk.edbetter.kemdaily.resources.*

/**
 * One reminder a day at 7pm. iOS cannot check at that moment whether the player has played, so the
 * next [DAYS] evenings are scheduled ahead and refreshed whenever the app opens or closes: today's is
 * left out once today's board is finished, and they stop by themselves for someone who never returns.
 */
internal object IosReminder {
    private const val HOUR = 19
    private const val DAYS = 14
    private val center get() = UNUserNotificationCenter.currentNotificationCenter()
    private val ids = (0 until DAYS).map { "daily_reminder_$it" }

    fun requestPermission(onResult: (Boolean) -> Unit) {
        center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { granted, _ ->
            dispatch_async(dispatch_get_main_queue()) { onResult(granted) }
        }
    }

    fun refresh(repository: LocalRepository) {
        center.removePendingNotificationRequestsWithIdentifiers(ids)
        if (!repository.dailyReminderEnabled) return
        val zone = TimeZone.currentSystemDefault()
        val now = Clock.System.now()
        val playedToday = todayUtcDate() in repository.dailyHistory()
        val today = Clock.System.todayIn(zone)
        ids.forEachIndexed { index, id ->
            val at: LocalDateTime = today.plus(index, DateTimeUnit.DAY).atTime(LocalTime(HOUR, 0))
            if (at.toInstant(zone) <= now || (index == 0 && playedToday)) return@forEachIndexed
            val content = UNMutableNotificationContent().apply {
                setTitle(textNow(Res.string.reminder_daily_title))
                setBody(textNow(Res.string.reminder_body))
                setSound(UNNotificationSound.defaultSound)
            }
            val components = NSDateComponents().apply {
                year = at.year.toLong(); month = at.month.number.toLong(); day = at.day.toLong(); hour = HOUR.toLong(); minute = 0
            }
            center.addNotificationRequest(
                UNNotificationRequest.requestWithIdentifier(
                    id, content, UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false),
                ),
                withCompletionHandler = null,
            )
        }
    }
}
