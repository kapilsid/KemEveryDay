package uk.edbetter.kemdaily

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.os.Build
import android.speech.tts.TextToSpeech
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.concurrent.thread
import uk.edbetter.kemdaily.ads.AdMobInterstitial
import uk.edbetter.kemdaily.data.AndroidFirestoreClient
import uk.edbetter.kemdaily.data.FirestoreLeaderboard
import uk.edbetter.kemdaily.data.LocalRepository
import uk.edbetter.kemdaily.platform.AppServices
import uk.edbetter.kemdaily.platform.Haptic
import uk.edbetter.kemdaily.platform.KeyValueStore
import uk.edbetter.kemdaily.platform.PlatformUi
import uk.edbetter.kemdaily.platform.SharedPreferencesStore
import uk.edbetter.kemdaily.platform.Voice
import uk.edbetter.kemdaily.platform.VoiceActor

const val PREFERENCES = "kemistri_everyday"

fun localStore(context: Context): KeyValueStore =
    SharedPreferencesStore(context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE))

fun localRepository(context: Context) = LocalRepository(localStore(context))

class AndroidServices(private val context: Context) : AppServices {
    override val store = localStore(context)
    override val leaderboard by lazy { FirestoreLeaderboard(AndroidFirestoreClient()) }
    override val lowRam: Boolean
        get() = (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.isLowRamDevice == true
    override fun refreshReminder() = DailyReminder.refresh(context)
}

/** Android's side of everything the shared screens ask of the phone. Create it before the activity starts. */
class AndroidPlatformUi(private val activity: ComponentActivity) : PlatformUi {
    private var permissionResult: ((Boolean) -> Unit)? = null
    private val askPermission = activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionResult?.invoke(granted)
        permissionResult = null
    }

    override val versionName = BuildConfig.VERSION_NAME
    override val storeName = "Google Play"
    override val kemistriAppLinks = listOf(
        "market://details?id=com.siddbetter.mendleev",
        "https://play.google.com/store/apps/details?id=com.siddbetter.mendleev",
    )

    /** Uses the view, so no vibration permission is needed. */
    override fun haptic(haptic: Haptic) {
        val constant = when {
            haptic == Haptic.ERROR && Build.VERSION.SDK_INT >= 30 -> HapticFeedbackConstants.REJECT
            haptic == Haptic.ERROR -> HapticFeedbackConstants.CLOCK_TICK
            haptic == Haptic.LIGHT -> HapticFeedbackConstants.KEYBOARD_TAP
            Build.VERSION.SDK_INT >= 30 -> HapticFeedbackConstants.CONFIRM
            else -> HapticFeedbackConstants.LONG_PRESS
        }
        activity.window.decorView.performHapticFeedback(constant)
    }

    override fun playSound(samples: ShortArray, sampleRate: Int) {
        thread(name = "chime", isDaemon = true) {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(samples.size * 2)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep(samples.size * 1000L / sampleRate + 60)
                track.release()
            }
        }
    }

    override fun createVoice(): Voice = AndroidVoice(activity)

    override fun toast(text: String) = Toast.makeText(activity, text, Toast.LENGTH_SHORT).show()

    override fun openUrl(url: String): Boolean = runCatching {
        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess

    override fun shareText(text: String, title: String): Boolean = share(
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        },
        title,
    )

    override fun shareImage(image: ImageBitmap, fileName: String, text: String, title: String): Boolean {
        val directory = File(activity.cacheDir, "share").apply { mkdirs() }
        directory.listFiles()?.forEach { it.delete() }
        val file = File(directory, fileName)
        FileOutputStream(file).use { image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.fileprovider", file)
        return share(
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, text)
                clipData = ClipData.newRawUri("result", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            },
            title,
        )
    }

    private fun share(intent: Intent, title: String): Boolean =
        runCatching { activity.startActivity(Intent.createChooser(intent, title)) }.isSuccess

    /** Android 13+ needs runtime permission; earlier versions allow notifications from install. */
    override fun requestReminderPermission(onResult: (Boolean) -> Unit) {
        if (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            onResult(true)
        } else {
            permissionResult = onResult
            askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun applyLanguage(tag: String) = activity.recreate()
    override fun showAdThen(next: () -> Unit) = AdMobInterstitial.show(activity, next)
    override val adPrivacyOptionsRequired: Boolean get() = AdMobInterstitial.privacyOptionsRequired(activity)
    override fun showAdPrivacyOptions() = AdMobInterstitial.showPrivacyOptions(activity)
}

private class AndroidVoice(activity: Activity) : Voice {
    private var ready = false
    private val engine: TextToSpeech = TextToSpeech(activity.applicationContext) { status -> ready = status == TextToSpeech.SUCCESS }
    private var count = 0

    override fun say(text: String, actor: VoiceActor) {
        if (!ready) return
        when (actor) {
            VoiceActor.MENDELEEV -> {
                val british = Locale.UK
                engine.language = british
                engine.voices?.firstOrNull { it.locale == british && !it.isNetworkConnectionRequired && it.name.contains("gbd") }
                    ?.let { engine.voice = it }
                engine.setPitch(.78f); engine.setSpeechRate(.93f)
            }
            VoiceActor.AGENT_M -> {
                engine.language = Locale.US
                engine.setPitch(1.35f); engine.setSpeechRate(1.12f)
            }
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "intro_${count++}")
    }

    override fun stop() { engine.stop() }
    override fun shutdown() { engine.stop(); engine.shutdown() }
}
