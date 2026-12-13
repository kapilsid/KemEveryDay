package uk.edbetter.kemdaily.core.game

import uk.edbetter.kemdaily.core.time.*
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test
import kotlinx.datetime.LocalDate
import uk.edbetter.kemdaily.core.game.ChallengeCode.Mode
import uk.edbetter.kemdaily.core.game.ChallengeCode.Outcome
import uk.edbetter.kemdaily.data.ScienceMysteries

class ChallengeCodeTest {
    private val nov10 = LocalDate.of(2026, 11, 10)

    @Test
    fun parsesBoardCodeWithTime() {
        val code = ChallengeCode.parse("EM261110-245-8-312")!!
        assertEquals(Mode.BOARD, code.mode)
        assertEquals(nov10, code.date)
        assertEquals(245, code.score)
        assertEquals(8, code.count)
        assertEquals(312, code.seconds)
        assertTrue(code.hasTime)
        assertEquals("EM261110-245-8-312", code.code)
    }

    @Test
    fun parsesScienceCodeWithoutTime() {
        val code = ChallengeCode.parse("ES261110-310-3")!!
        assertEquals(Mode.SCIENCE, code.mode)
        assertEquals(3, code.count)
        assertEquals(0, code.seconds)
        assertFalse(code.hasTime)
        assertEquals("ES261110-310-3", code.code)
    }

    @Test
    fun parsesLooseTypedInput() {
        val code = ChallengeCode.parse("  e m 261110 – 80 - 4 - 95 ")!!
        assertEquals(Mode.BOARD, code.mode)
        assertEquals(80, code.score)
        assertEquals(4, code.count)
        assertEquals(95, code.seconds)
    }

    @Test
    fun findsCodeInsideLinksAndMessages() {
        val web = ChallengeCode.parse("https://www.edbetter.uk/everyday/challenge/?c=EM261110-245-8-312")!!
        assertEquals("https://www.edbetter.uk/everyday/challenge/?c=EM261110-245-8-312", web.url)
        assertEquals(245, ChallengeCode.parse("kemdaily://challenge?c=EM261110-245-8")!!.score)
        assertEquals(Mode.SCIENCE, ChallengeCode.parse("Or enter code ES261110-310-3-95 in the app")!!.mode)
    }

    @Test
    fun rejectsInvalidCodes() {
        assertNull(ChallengeCode.parse(null))
        assertNull(ChallengeCode.parse("hello"))
        assertNull(ChallengeCode.parse("K1-92-45")) // Kemistri's code, not a Kemistri Everyday one
        assertNull(ChallengeCode.parse("E261110-245-8")) // no mode letter
        assertNull(ChallengeCode.parse("EX261110-245-8")) // unknown mode
        assertNull(ChallengeCode.parse("EM261110-245")) // count missing
        assertNull(ChallengeCode.parse("EM261131-100-2")) // 31 November
        assertNull(ChallengeCode.parse("EM260229-100-2")) // 2026 is not a leap year
        assertNull(ChallengeCode.parse("EM261110-3006-8")) // above the 20-move maximum with every twist bonus
        assertNull(ChallengeCode.parse("EM261110-200-21")) // more molecules than moves
        assertNull(ChallengeCode.parse("ES261110-526-3")) // above three perfect mysteries
        assertNull(ChallengeCode.parse("ES261110-300-4")) // only three mysteries a day
    }

    @Test
    fun acceptsLeapDay() {
        assertEquals(LocalDate.of(2028, 2, 29), ChallengeCode.parse("EM280229-100-2")!!.date)
    }

    @Test
    fun boardCodeUsesTheDailyBoardForItsDate() {
        val code = ChallengeCode.parse("EM261110-1-1")!!
        assertEquals(DailySeed.forDate("2026-11-10"), code.seed)
        val challenge = GameEngine(code.seed, GameMode.CHALLENGE).state.board
        val daily = GameEngine(DailySeed.forDate("2026-11-10"), GameMode.DAILY).state.board
        assertEquals(daily, challenge)
    }

    @Test
    fun scienceCodeDateGivesThatDaysMysteries() {
        val code = ChallengeCode.parse("ES261110-100-1")!!
        assertEquals(ScienceMysteries.forDay(nov10).map { it.id }, ScienceMysteries.forDay(code.date).map { it.id })
    }

    @Test
    fun futureContentIsNotPlayable() {
        val code = ChallengeCode.of(Mode.BOARD, nov10, 100, 3, 60)
        assertTrue(code.isPlayableOn(nov10))
        assertTrue(code.isPlayableOn(nov10.plusDays(30)))
        assertFalse(code.isPlayableOn(nov10.minusDays(1)))
    }

    @Test
    fun ofClampsValuesAndDropsMissingTime() {
        assertEquals("EM261110-120-5", ChallengeCode.of(Mode.BOARD, nov10, 120, 5, 0).code)
        assertEquals("EM261110-120-5", ChallengeCode.of(Mode.BOARD, nov10, 120, 5, -5).code)
        assertEquals(Mode.BOARD.maxScore, ChallengeCode.of(Mode.BOARD, nov10, 99_999, 10, 10).score)
        assertEquals(3, ChallengeCode.of(Mode.SCIENCE, nov10, 100, 9, 10).count)
    }

    @Test
    fun higherScoreWinsWhateverTheCount() {
        assertEquals(Outcome.BEATEN, ChallengeCode.compare(250, 1, 900, 245, 8, 312))
        assertEquals(Outcome.NOT_YET, ChallengeCode.compare(240, 20, 10, 245, 8, 312))
    }

    @Test
    fun equalScoreHigherCountWins() {
        assertEquals(Outcome.BEATEN, ChallengeCode.compare(245, 9, 900, 245, 8, 312))
        assertEquals(Outcome.NOT_YET, ChallengeCode.compare(245, 7, 10, 245, 8, 312))
    }

    @Test
    fun equalScoreAndCountFasterTimeWins() {
        assertEquals(Outcome.BEATEN, ChallengeCode.compare(245, 8, 300, 245, 8, 312))
        assertEquals(Outcome.TIED, ChallengeCode.compare(245, 8, 312, 245, 8, 312))
        assertEquals(Outcome.TIED, ChallengeCode.compare(245, 8, 400, 245, 8, 312))
    }

    @Test
    fun unknownTimeNeverWinsOnSpeed() {
        assertEquals(Outcome.TIED, ChallengeCode.compare(245, 8, 0, 245, 8, 312))
        assertEquals(Outcome.TIED, ChallengeCode.compare(245, 8, 10, 245, 8, 0))
    }

    @Test
    fun onlyAnUnbeatableTieEndsTheChallenge() {
        val ordinary = ChallengeCode.of(Mode.BOARD, nov10, 245, 8, 0)
        assertTrue(ordinary.isFinishedBy(Outcome.BEATEN))
        assertFalse(ordinary.isFinishedBy(Outcome.NOT_YET))
        assertFalse(ordinary.isFinishedBy(Outcome.TIED)) // a higher score or count can still win
        val perfect = ChallengeCode.of(Mode.SCIENCE, nov10, Mode.SCIENCE.maxScore, 3, 0)
        assertTrue(perfect.isFinishedBy(Outcome.TIED))
        val perfectTimed = ChallengeCode.of(Mode.SCIENCE, nov10, Mode.SCIENCE.maxScore, 3, 200)
        assertFalse(perfectTimed.isFinishedBy(Outcome.TIED)) // still beatable on speed
    }

    @Test
    fun formatsTime() {
        assertEquals("0:45", ChallengeCode.formatTime(45))
        assertEquals("5:12", ChallengeCode.formatTime(312))
    }
}
