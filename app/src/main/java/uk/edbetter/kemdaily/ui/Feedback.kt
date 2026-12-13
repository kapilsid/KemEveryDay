package uk.edbetter.kemdaily.ui

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** The moments that get a sound and a buzz. */
enum class Moment(val notes: List<Double>, val noteMillis: Int) {
    FOUND(listOf(659.25, 987.77), 110),                  // E5 → B5
    REPEAT(listOf(523.25), 90),                          // C5
    GOLDEN(listOf(659.25, 830.61, 987.77, 1318.5), 90),  // rising E major
    REACTION(listOf(523.25, 659.25, 783.99, 1046.5), 120),
    RANK_UP(listOf(523.25, 659.25, 783.99, 1046.5, 1318.5), 130),
    MISS(listOf(311.13), 120),
}

/**
 * Short chimes made in code (no audio files) and haptic taps, each honouring the player's Sound
 * and Vibration settings. Haptics use the view, so no vibration permission is needed.
 */
object Feedback {
    private const val RATE = 22_050

    /** [pitch] raises the chime, e.g. for each step of a combo. */
    fun play(view: View, moment: Moment, sound: Boolean, vibration: Boolean, pitch: Double = 1.0) {
        if (vibration) haptic(view, moment)
        if (sound) chime(moment, pitch)
    }

    private fun haptic(view: View, moment: Moment) {
        val constant = when {
            moment == Moment.MISS && Build.VERSION.SDK_INT >= 30 -> HapticFeedbackConstants.REJECT
            moment == Moment.MISS -> HapticFeedbackConstants.CLOCK_TICK
            moment == Moment.REPEAT -> HapticFeedbackConstants.KEYBOARD_TAP
            Build.VERSION.SDK_INT >= 30 -> HapticFeedbackConstants.CONFIRM
            else -> HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant)
    }

    private fun chime(moment: Moment, pitch: Double) = thread(name = "chime", isDaemon = true) {
        runCatching {
            val samples = synthesize(moment, pitch)
            val track = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(samples.size * 2)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(samples.size * 1000L / RATE + 60)
            track.release()
        }
    }

    /** Each note is a soft bell: a sine with a quiet octave, fading out quickly. */
    private fun synthesize(moment: Moment, pitch: Double): ShortArray {
        val noteSamples = RATE * moment.noteMillis / 1000
        val tail = RATE / 5
        val out = DoubleArray(noteSamples * moment.notes.size + tail)
        moment.notes.map { it * pitch }.forEachIndexed { index, frequency ->
            val start = index * noteSamples
            for (i in 0 until noteSamples + tail) {
                val time = i.toDouble() / RATE
                val envelope = exp(-time * 9) * minOf(1.0, i / 80.0)
                out[start + i] += envelope * (sin(2 * PI * frequency * time) + .25 * sin(4 * PI * frequency * time))
            }
        }
        return ShortArray(out.size) { (out[it] * .28 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort() }
    }
}
