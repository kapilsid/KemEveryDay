package uk.edbetter.kemdaily.core.game

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale
import uk.edbetter.kemdaily.data.ChampionLimits

/**
 * Friend challenge codes such as "EM261110-245-8-312": the Daily Molecule Board (M) of
 * 10 November 2026 (UTC), score 245, 8 molecules found, in 312 seconds of play.
 * "ES261110-310-3-95" is the same for Science Uncovered (S): score 310, 3 mysteries solved.
 *
 * The date fixes the content: the board comes from [DailySeed] and the mysteries from
 * ScienceMysteries.forDay, so both players face the same puzzle. The time is optional
 * ("EM261110-245-8" still works). The "E" prefix keeps these apart from Kemistri's "K" codes.
 * Pure logic (no Android types) so it can be unit tested.
 */
data class ChallengeCode(
    val mode: Mode,
    val date: LocalDate,
    val score: Int,
    /** Unique molecules found (board) or mysteries solved (science). */
    val count: Int,
    /** Seconds of play, or 0 when unknown. */
    val seconds: Int,
) {
    enum class Mode(val letter: Char, val maxScore: Int, val maxCount: Int) {
        BOARD('M', ChampionLimits.maxMoleculeScore(ChampionLimits.BOARD_MOVES), ChampionLimits.BOARD_MOVES),
        SCIENCE('S', ChampionLimits.MAX_MYSTERIES * ChampionLimits.MAX_MYSTERY, ChampionLimits.MAX_MYSTERIES),
    }

    /** Result of comparing a player's attempt with the challenge. */
    enum class Outcome { BEATEN, TIED, NOT_YET }

    val code: String get() = "E${mode.letter}" + date.format(DATE) + "-$score-$count" + if (seconds > 0) "-$seconds" else ""

    val url: String get() = WEB_URL + code

    val hasTime: Boolean get() = seconds > 0

    /** The Daily Molecule Board seed for this date. */
    val seed: Long get() = DailySeed.forDate(date.toString())

    /** Content can be played once its UTC date has started. */
    fun isPlayableOn(todayUtc: LocalDate): Boolean = !date.isAfter(todayUtc)

    /** How an attempt (score, count, seconds) compares with this challenge. */
    fun compare(score: Int, count: Int, seconds: Int): Outcome =
        compare(score, count, seconds, this.score, this.count, this.seconds)

    /**
     * Whether an attempt with [outcome] ends the challenge. A win always does. A tie ends it only
     * when nothing could still beat it: the maximum score and count, and no time to beat on speed.
     */
    fun isFinishedBy(outcome: Outcome): Boolean = when (outcome) {
        Outcome.BEATEN -> true
        Outcome.TIED -> !hasTime && score == mode.maxScore && count == mode.maxCount
        Outcome.NOT_YET -> false
    }

    companion object {
        const val WEB_URL = "https://www.edbetter.uk/everyday/challenge/?c="
        const val MAX_SECONDS = 99_999

        private val DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("uuMMdd", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT)
        private val PATTERN = Regex(
            """E\s*([MS])\s*(\d{6})\s*[-–]\s*(\d{1,4})\s*[-–]\s*(\d{1,2})(?:\s*[-–]\s*(\d{1,5}))?""",
        )

        /** Returns null for anything that is not a valid code (also finds a code inside a link or message). */
        fun parse(input: String?): ChallengeCode? {
            val match = PATTERN.find(input?.uppercase(Locale.ROOT) ?: return null) ?: return null
            val (letter, dateText, scoreText, countText, secondsText) = match.destructured
            val mode = Mode.entries.first { it.letter == letter[0] }
            val date = runCatching { LocalDate.parse(dateText, DATE) }.getOrNull() ?: return null
            val score = scoreText.toIntOrNull() ?: return null
            val count = countText.toIntOrNull() ?: return null
            if (score !in 0..mode.maxScore || count !in 0..mode.maxCount) return null
            return ChallengeCode(mode, date, score, count, secondsText.toIntOrNull() ?: 0)
        }

        /** [seconds] of 0 or less means the time was not recorded. */
        fun of(mode: Mode, date: LocalDate, score: Int, count: Int, seconds: Int): ChallengeCode = ChallengeCode(
            mode, date, score.coerceIn(0, mode.maxScore), count.coerceIn(0, mode.maxCount), seconds.coerceIn(0, MAX_SECONDS),
        )

        /**
         * Higher score wins. On an equal score, the higher count (molecules found / mysteries solved)
         * wins; if that is equal too, the faster time wins. A time of 0 is unknown and never wins on speed.
         */
        fun compare(score: Int, count: Int, seconds: Int, targetScore: Int, targetCount: Int, targetSeconds: Int): Outcome = when {
            score != targetScore -> if (score > targetScore) Outcome.BEATEN else Outcome.NOT_YET
            count != targetCount -> if (count > targetCount) Outcome.BEATEN else Outcome.NOT_YET
            targetSeconds > 0 && seconds > 0 && seconds < targetSeconds -> Outcome.BEATEN
            else -> Outcome.TIED
        }

        /** "5:12" style time. */
        fun formatTime(seconds: Int): String = "${seconds / 60}:" + String.format(Locale.ROOT, "%02d", seconds % 60)
    }
}
