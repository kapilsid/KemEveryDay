package uk.edbetter.kemdaily

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import uk.edbetter.kemdaily.data.LocalRepository
import java.time.LocalDate
import java.time.ZoneOffset

/** Shows the daily reminder, then schedules the following day. */
class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            -> DailyReminder.refresh(context)
            else -> {
                if (LocalRepository(context).dailyReminderEnabled && !alreadyPlayedToday(context) && canNotify(context)) {
                    notify(context)
                }
                DailyReminder.refresh(context)
            }
        }
    }

    /** The Daily board's date is UTC, so a finished board for today means there is nothing to nudge. */
    private fun alreadyPlayedToday(context: Context): Boolean =
        LocalRepository(context).dailyHistory().containsKey(LocalDate.now(ZoneOffset.UTC))

    private fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED

    private fun notify(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        // Show the reminder in the language the player chose inside the app.
        val localized = LocaleManager.wrap(context, LocalRepository(context).languageTag)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    localized.getString(R.string.reminder_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )
        }
        val launch = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val content = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(localized.getString(R.string.reminder_daily_title))
            .setContentText(localized.getString(R.string.reminder_body))
            .setStyle(NotificationCompat.BigTextStyle().bigText(localized.getString(R.string.reminder_body)))
            .setContentIntent(content)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    private companion object {
        const val CHANNEL_ID = "daily_reminder"
        const val NOTIFICATION_ID = 7401
    }
}
