package uk.edbetter.kemdaily

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

/** Connects the shared [KemistriAnalytics] events to Firebase, and turns on crash reports. */
object AndroidAnalytics {
    fun init(context: Context) {
        val analytics = runCatching { FirebaseAnalytics.getInstance(context) }.getOrNull()
        KemistriAnalytics.sink = { event, params ->
            analytics?.logEvent(
                event,
                Bundle().apply {
                    params.forEach { (key, value) -> if (value is Long) putLong(key, value) else putString(key, value.toString()) }
                },
            )
        }
        runCatching {
            FirebaseCrashlytics.getInstance().also {
                it.setCrashlyticsCollectionEnabled(true)
                it.setCustomKey("version_name", BuildConfig.VERSION_NAME)
            }
        }
    }
}
