package uk.edbetter.kemdaily.core.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ChallengeCodeTest {
    private val nov10 = LocalDate.of(2026, 11, 10)

    @Test
    fun parsesCodeWithTime() {
        val code = ChallengeCode.parse("E261110-245-312")!!
        assertEquals(nov10, code.date)
        assertEquals(245, code.score)
        assertEquals(312, code.seconds)
        assertTrue(code.hasTime)
        assertEquals("E261110-245-312", code.code)
    }

    @Test
    fun parsesCodeWithoutTime() {
        val code = ChallengeCode.parse("E261110-245")!!
        assertEquals(0, code.seconds)
        assertFalse(code.hasTime)
        assertEquals("E261110-245", code.code)
    }

    @Test
    fun parsesLooseTypedInput() {
        val code = ChallengeCode.parse("  e 261110 – 80 - 95 ")!!
        assertEquals(nov10, code.date)
        assertEquals(80, code.score)
        assertEquals(95, code.seconds)
    }

    @Test
    fun findsCodeInsideLinksAndMessages() {
        val web = ChallengeCode.parse("https://www.edbetter.uk/everyday/challenge/?c=E261110-245-312")!!
        assertEquals("https://www.edbetter.uk/everyday/challenge/?c=E261110-245-312", web.url)
        assertEquals(245, ChallengeCode.parse("kemdaily://challenge?c=E261110-245")!!.score)
        assertEquals(nov10, ChallengeCode.parse("Or enter code E261110-245-312 in the app")!!.date)
    }

    @Test
    fun rejectsInvalidCodes() {
        assertNull(ChallengeCode.parse(null))
        assertNull(ChallengeCode.parse("hello"))
        assertNull(ChallengeCode.parse("K1-92-45")) // Kemistri's code, not a Kemistri Everyday one
        assertNull(ChallengeCode.parse("E261131-100")) // 31 November
        assertNull(ChallengeCode.parse("E260229-100")) // 2026 is not a leap year
        assertNull(ChallengeCode.parse("E261110-2601")) // above the 20-move maximum
    }

    @Test
    fun acceptsLeapDay() {
        assertEquals(LocalDate.of(2028, 2, 29), ChallengeCode.parse("E280229-100")!!.date)
    }

    @Test
    fun usesTheDailyBoardSeedForItsDate() {
        assertEquals(DailySeed.forDate("2026-11-10"), ChallengeCode.parse("E261110-1")!!.seed)
        val first = GameEngine(ChallengeCode.parse("E261110-1")!!.seed, GameMode.CHALLENGE).state.board
        val daily = GameEngine(DailySeed.forDate("2026-11-10"), GameMode.DAILY).state.board
        assertEquals(daily, first)
    }

    @Test
    fun futureBoardsAreNotPlayable() {
        val code = ChallengeCode.of(nov10, 100, 60)
        assertTrue(code.isPlayableOn(nov10))
        assertTrue(code.isPlayableOn(nov10.plusDays(30)))
        assertFalse(code.isPlayableOn(nov10.minusDays(1)))
    }

    @Test
    fun ofClampsValuesAndDropsMissingTime() {
        assertEquals("E261110-120", ChallengeCode.of(nov10, 120, 0).code)
        assertEquals("E261110-120", ChallengeCode.of(nov10, 120, -5).code)
        assertEquals(ChallengeCode.MAX_SCORE, ChallengeCode.of(nov10, 99_999, 10).score)
    }

    @Test
    fun higherScoreWins() {
        assertEquals(ChallengeCode.Outcome.BEATEN, ChallengeCode.compare(250, 900, 245, 312))
        assertEquals(ChallengeCode.Outcome.NOT_YET, ChallengeCode.compare(240, 10, 245, 312))
    }

    @Test
    fun equalScoreFasterTimeWins() {
        assertEquals(ChallengeCode.Outcome.BEATEN, ChallengeCode.compare(245, 300, 245, 312))
        assertEquals(ChallengeCode.Outcome.TIED, ChallengeCode.compare(245, 312, 245, 312))
        assertEquals(ChallengeCode.Outcome.TIED, ChallengeCode.compare(245, 400, 245, 312))
    }

    @Test
    fun unknownTimeNeverWinsOnSpeed() {
        assertEquals(ChallengeCode.Outcome.TIED, ChallengeCode.compare(245, 0, 245, 312))
        assertEquals(ChallengeCode.Outcome.TIED, ChallengeCode.compare(245, 10, 245, 0))
    }

    @Test
    fun formatsTime() {
        assertEquals("0:45", ChallengeCode.formatTime(45))
        assertEquals("5:12", ChallengeCode.formatTime(312))
    }
}
