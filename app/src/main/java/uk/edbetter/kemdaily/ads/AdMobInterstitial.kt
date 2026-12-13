package uk.edbetter.kemdaily.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.ConsentInformation
import com.google.android.ump.UserMessagingPlatform
import uk.edbetter.kemdaily.BuildConfig
import uk.edbetter.kemdaily.R

/** Loads one interstitial ahead of time and shows it only between Daily boards, never during play. */
object AdMobInterstitial {
    private const val TAG = "AdMobInterstitial"
    private var interstitial: InterstitialAd? = null
    private var isLoading = false
    private var retryAttempt = 0
    private var lastShownAt = 0L

    /** Leaving and re-opening a finished board should not show a second ad straight away. */
    private const val MIN_INTERVAL_MS = 30 * 1000L

    fun initialize(activity: Activity) {
        val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
        val requestParameters = ConsentRequestParameters.Builder().build()
        consentInformation.requestConsentInfoUpdate(
            activity,
            requestParameters,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    if (consentInformation.canRequestAds()) initializeAds(activity)
                }
            },
            {
                if (consentInformation.canRequestAds()) initializeAds(activity)
            },
        )
    }

    /**
     * The ads SDK and its mediation adapters (Unity, InMobi, Pangle) do heavy set-up. Google
     * recommends a background thread for it; on the main thread it held the first screen for
     * several seconds on slower phones. Loading the first ad goes back to the main thread.
     */
    private fun initializeAds(activity: Activity) {
        val context = activity.applicationContext
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        Thread({
            MobileAds.initialize(context) { main.post { load(activity) } }
        }, "ads-init").start()
    }

    private fun load(activity: Activity) {
        if (activity.isFinishing || activity.isDestroyed || isLoading || interstitial != null) return
        isLoading = true
        InterstitialAd.load(
            // Unity bidding requires an Activity context for interstitial loads.
            activity,
            BuildConfig.ADMOB_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitial = ad
                    isLoading = false
                    retryAttempt = 0
                    Log.d(TAG, "Interstitial loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitial = null
                    isLoading = false
                    Log.d(TAG, "Interstitial failed to load: ${error.message}")
                    scheduleRetry(activity)
                }
            },
        )
    }

    /** A transient no-fill or network error should not leave the app without an ad for the session. */
    private fun scheduleRetry(activity: Activity) {
        retryAttempt = (retryAttempt + 1).coerceAtMost(5)
        val delayMs = (5_000L shl (retryAttempt - 1)).coerceAtMost(60_000L)
        activity.window.decorView.postDelayed({ load(activity) }, delayMs)
    }

    /** True when the user is in a region (such as the UK or EEA) where Google requires a privacy options entry point. */
    fun privacyOptionsRequired(context: Context): Boolean =
        UserMessagingPlatform.getConsentInformation(context).privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
            if (error != null) {
                Log.d(TAG, "Privacy options unavailable: ${error.message}")
                Toast.makeText(activity, activity.getString(R.string.settings_ad_privacy_unavailable), Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Continues immediately when no ad is ready, so the player is never blocked. */
    fun show(activity: Activity, onFinished: () -> Unit) {
        val ad = interstitial
        if (ad == null || System.currentTimeMillis() - lastShownAt < MIN_INTERVAL_MS) {
            load(activity)
            onFinished()
            return
        }

        interstitial = null
        lastShownAt = System.currentTimeMillis()
        var continued = false
        fun continueOnce() {
            if (continued) return
            continued = true
            load(activity)
            onFinished()
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = continueOnce()
            override fun onAdFailedToShowFullScreenContent(error: AdError) = continueOnce()
        }
        ad.show(activity)
    }
}
