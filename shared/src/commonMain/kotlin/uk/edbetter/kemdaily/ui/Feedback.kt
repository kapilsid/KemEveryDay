package uk.edbetter.kemdaily.ui

import uk.edbetter.kemdaily.platform.Haptic
import uk.edbetter.kemdaily.platform.PlatformUi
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
 * and Vibration settings. No vibration permission is needed.
 */
object Feedback {
    private const val RATE = 22_050

    /** [pitch] raises the chime, e.g. for each step of a combo. */
    fun play(platform: PlatformUi, moment: Moment, sound: Boolean, vibration: Boolean, pitch: Double = 1.0) {
        if (vibration) {
            platform.haptic(
                when (moment) {
                    Moment.MISS -> Haptic.ERROR
                    Moment.REPEAT -> Haptic.LIGHT
                    else -> Haptic.SUCCESS
                },
            )
        }
        if (sound) platform.playSound(synthesize(moment, pitch), RATE)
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
