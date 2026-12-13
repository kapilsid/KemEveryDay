package uk.edbetter.kemdaily

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import uk.edbetter.kemdaily.data.LocalRepository
import java.time.ZonedDateTime

/**
 * One battery-friendly reminder a day at [HOUR]:00 local time, using an inexact alarm window so no
 * exact-alarm permission is needed. The receiver schedules the next day after it fires, and a boot
 * or time-zone change also refreshes it.
 */
object DailyReminder {
    /** A friendly default: late enough that the day's puzzle has been out for hours. */
    const val HOUR = 19
    private const val REQUEST_CODE = 7401
    private const val WINDOW_MILLIS = 30 * 60 * 1000L

    /** The next occurrence of [hour]:00 strictly after [now]. Pure so it can be unit tested. */
    fun nextTrigger(now: ZonedDateTime, hour: Int = HOUR): ZonedDateTime {
        val today = now.withHour(hour).withMinute(0).withSecond(0).withNano(0)
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    /** Schedules the next reminder when the setting is on, otherwise cancels any pending one. */
    fun refresh(context: Context) {
        if (LocalRepository(context).dailyReminderEnabled) schedule(context) else cancel(context)
    }

    private fun schedule(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val at = nextTrigger(ZonedDateTime.now()).toInstant().toEpochMilli()
        alarms.setWindow(AlarmManager.RTC_WAKEUP, at, WINDOW_MILLIS, pendingIntent(context))
    }

    private fun cancel(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarms.cancel(pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, DailyReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
