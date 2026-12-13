@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package uk.edbetter.kemdaily

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance
import platform.AVFAudio.AVSpeechUtteranceDefaultSpeechRate
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.Foundation.create
import platform.Foundation.writeToURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController
import uk.edbetter.kemdaily.platform.Haptic
import uk.edbetter.kemdaily.platform.PlatformUi
import uk.edbetter.kemdaily.platform.Voice
import uk.edbetter.kemdaily.platform.VoiceActor
import uk.edbetter.kemdaily.platform.textNow
import uk.edbetter.kemdaily.resources.*

/** The iPhone's side of everything the shared screens ask of the phone. */
internal class IosPlatformUi(private val bridge: IosBridge) : PlatformUi {
    /** The window's controller, for presenting the share sheet. */
    var controller: UIViewController? = null

    /** The short message to show; iOS has no system toast, so the app draws it. */
    var toastText by mutableStateOf<String?>(null)
    /** Counts language changes so the whole screen is drawn again. */
    var languageVersion by mutableStateOf(0)
    private val players = mutableListOf<AVAudioPlayer>()

    init {
        // Ambient: chimes mix with the player's own music and respect the silent switch.
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryAmbient, null)
    }

    override val versionName = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""
    override val storeName = "App Store"
    override val kemistriAppLinks = listOf("https://apps.apple.com/app/id6757977295")

    override fun haptic(haptic: Haptic) = when (haptic) {
        Haptic.SUCCESS -> UINotificationFeedbackGenerator().notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeSuccess)
        Haptic.ERROR -> UINotificationFeedbackGenerator().notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeError)
        Haptic.LIGHT -> UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight).impactOccurred()
    }

    override fun playSound(samples: ShortArray, sampleRate: Int) {
        players.removeAll { !it.playing }
        val player = AVAudioPlayer(wav(samples, sampleRate).toNSData(), null)
        players += player
        player.play()
    }

    override fun createVoice(): Voice = IosVoice()

    override fun toast(text: String) { toastText = text }

    override fun openUrl(url: String): Boolean {
        val target = NSURL.URLWithString(url) ?: return false
        if (!UIApplication.sharedApplication.canOpenURL(target)) return false
        UIApplication.sharedApplication.openURL(target, emptyMap<Any?, Any>(), null)
        return true
    }

    override fun shareText(text: String, title: String): Boolean = share(listOf(text))

    override fun shareImage(image: ImageBitmap, fileName: String, text: String, title: String): Boolean {
        val png = Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes ?: return false
        val file = NSURL.fileURLWithPath(NSTemporaryDirectory() + fileName)
        if (!png.toNSData().writeToURL(file, atomically = true)) return false
        return share(listOf(file, text))
    }

    private fun share(items: List<Any>): Boolean {
        var top = controller ?: return false
        while (true) top = top.presentedViewController ?: break
        val sheet = UIActivityViewController(items, null)
        // Needed when the iPhone app runs on an iPad.
        sheet.popoverPresentationController?.sourceView = top.view
        top.presentViewController(sheet, animated = true, completion = null)
        return true
    }

    override fun requestReminderPermission(onResult: (Boolean) -> Unit) = IosReminder.requestPermission(onResult)

    override fun applyLanguage(tag: String) {
        useLanguage(tag)
        languageVersion++
    }

    override fun showAdThen(next: () -> Unit) = bridge.showAdThen(next)
    override val adPrivacyOptionsRequired: Boolean get() = bridge.adPrivacyOptionsRequired
    override fun showAdPrivacyOptions() = bridge.showAdPrivacyOptions { toast(textNow(Res.string.settings_ad_privacy_unavailable)) }

    companion object {
        /** iOS keeps an app's own language under this key; text and dates both follow it. */
        fun useLanguage(tag: String) {
            val defaults = NSUserDefaults.standardUserDefaults
            if (AppLanguage.fromTag(tag) == AppLanguage.SYSTEM) defaults.removeObjectForKey("AppleLanguages")
            else defaults.setObject(listOf(tag), "AppleLanguages")
        }
    }
}

private class IosVoice : Voice {
    private val synthesizer = AVSpeechSynthesizer()

    override fun say(text: String, actor: VoiceActor) {
        stop()
        val utterance = AVSpeechUtterance(string = text)
        when (actor) {
            VoiceActor.MENDELEEV -> {
                utterance.voice = AVSpeechSynthesisVoice.voiceWithLanguage("en-GB")
                utterance.pitchMultiplier = .78f
                utterance.rate = AVSpeechUtteranceDefaultSpeechRate * .95f
            }
            VoiceActor.AGENT_M -> {
                utterance.voice = AVSpeechSynthesisVoice.voiceWithLanguage("en-US")
                utterance.pitchMultiplier = 1.35f
                utterance.rate = AVSpeechUtteranceDefaultSpeechRate * 1.08f
            }
        }
        synthesizer.speakUtterance(utterance)
    }

    override fun stop() { synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate) }
    override fun shutdown() = stop()
}

private fun ByteArray.toNSData(): NSData =
    if (isEmpty()) NSData() else usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()) }

/** A mono 16-bit WAV file in memory. */
internal fun wav(samples: ShortArray, sampleRate: Int): ByteArray {
    val out = ByteArray(44 + samples.size * 2)
    fun text(at: Int, value: String) = value.encodeToByteArray().copyInto(out, at)
    fun number(at: Int, value: Int, bytes: Int) { for (i in 0 until bytes) out[at + i] = (value shr (8 * i)).toByte() }
    text(0, "RIFF"); number(4, out.size - 8, 4); text(8, "WAVEfmt "); number(16, 16, 4)
    number(20, 1, 2); number(22, 1, 2); number(24, sampleRate, 4); number(28, sampleRate * 2, 4); number(32, 2, 2); number(34, 16, 2)
    text(36, "data"); number(40, samples.size * 2, 4)
    samples.forEachIndexed { index, sample -> number(44 + index * 2, sample.toInt(), 2) }
    return out
}
