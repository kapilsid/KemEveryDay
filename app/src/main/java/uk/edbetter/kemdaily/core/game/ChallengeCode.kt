package uk.edbetter.kemdaily.core.game

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale
import uk.edbetter.kemdaily.data.ChampionLimits

/**
 * Friend challenge codes for the Daily Molecule Board, such as "E261110-245-312":
 * the board of 10 November 2026 (UTC), score 245, in 312 seconds of play.
 *
 * The date picks the board through [DailySeed], so both players face the same starting board and
 * the same refills for the same moves. The time is optional ("E261110-245" still works) and only
 * breaks ties on score. The "E" prefix keeps these apart from Kemistri's "K" codes.
 * Pure logic (no Android types) so it can be unit tested.
 */
data class ChallengeCode(val date: LocalDate, val score: Int, val seconds: Int) {

    /** Result of comparing a player's attempt with the challenge. */
    enum class Outcome { BEATEN, TIED, NOT_YET }

    /** "E261110-245-312", or "E261110-245" when no time was recorded. */
    val code: String get() = "E" + date.format(DATE) + "-" + score + if (seconds > 0) "-$seconds" else ""

    val url: String get() = WEB_URL + code

    val hasTime: Boolean get() = seconds > 0

    /** The board seed both players share. */
    val seed: Long get() = DailySeed.forDate(date.toString())

    /** A board can be played once its UTC date has started. */
    fun isPlayableOn(todayUtc: LocalDate): Boolean = !date.isAfter(todayUtc)

    companion object {
        const val WEB_URL = "https://www.edbetter.uk/everyday/challenge/?c="
        const val MAX_SECONDS = 99_999

        /** The highest score a 20-move board allows (the same bound Daily Champions uses). */
        val MAX_SCORE: Int = ChampionLimits.maxMoleculeScore(ChampionLimits.BOARD_MOVES)

        private val DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("uuMMdd", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT)
        private val PATTERN = Regex("""E\s*(\d{6})\s*[-–]\s*(\d{1,4})(?:\s*[-–]\s*(\d{1,5}))?""")

        /** Returns null for anything that is not a valid code (also finds a code inside a link or message). */
        fun parse(input: String?): ChallengeCode? {
            val match = PATTERN.find(input?.uppercase(Locale.ROOT) ?: return null) ?: return null
            val date = runCatching { LocalDate.parse(match.groupValues[1], DATE) }.getOrNull() ?: return null
            val score = match.groupValues[2].toIntOrNull() ?: return null
            if (score !in 0..MAX_SCORE) return null
            val seconds = match.groupValues[3].takeIf(String::isNotEmpty)?.toIntOrNull() ?: 0
            return ChallengeCode(date, score, seconds)
        }

        /** [seconds] of 0 or less means the game did not record a time. */
        fun of(date: LocalDate, score: Int, seconds: Int): ChallengeCode =
            ChallengeCode(date, score.coerceIn(0, MAX_SCORE), seconds.coerceIn(0, MAX_SECONDS))

        /** Higher score wins; on equal scores, a faster time wins. A time of 0 is unknown and never wins on speed. */
        fun compare(score: Int, seconds: Int, targetScore: Int, targetSeconds: Int): Outcome = when {
            score > targetScore -> Outcome.BEATEN
            score < targetScore -> Outcome.NOT_YET
            targetSeconds > 0 && seconds > 0 && seconds < targetSeconds -> Outcome.BEATEN
            else -> Outcome.TIED
        }

        /** "5:12" style time. */
        fun formatTime(seconds: Int): String = "${seconds / 60}:" + String.format(Locale.ROOT, "%02d", seconds % 60)
    }
}
