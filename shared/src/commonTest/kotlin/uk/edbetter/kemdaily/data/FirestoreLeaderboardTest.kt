package uk.edbetter.kemdaily.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate

class FirestoreLeaderboardTest {
    private fun entry(molecule: Int, science: Int) = ScienceScoreSubmission(
        date = LocalDate(2026, 12, 13), moleculeScore = molecule, scienceScore = science, uniqueDiscoveries = 8, mysteriesSolved = 2, contentVersion = 1,
    )

    @Test
    fun firstGameOfTheWeekStartsBothEntries() {
        val write = FirestoreLeaderboard.combine("Ada", entry(200, 0), null, null)!!
        assertEquals(200, write.daily["score"])
        assertEquals(200, write.weekly["score"])
        assertEquals(1, write.weekly["daysPlayed"])
    }

    @Test
    fun secondGameAddsOnlyTheImprovementToTheWeek() {
        // Firestore returns whole numbers as Long.
        val day = mapOf("score" to 200L, "moleculeScore" to 200L, "scienceScore" to 0L, "uniqueDiscoveries" to 8L)
        val week = mapOf("score" to 900L, "moleculeScore" to 700L, "scienceScore" to 200L, "daysPlayed" to 4L, "uniqueDiscoveries" to 30L)
        val write = FirestoreLeaderboard.combine("Ada", entry(200, 150), day, week)!!
        assertEquals(350, write.daily["score"])
        assertEquals(1050, write.weekly["score"])
        assertEquals(4, write.weekly["daysPlayed"])
        assertEquals(30, write.weekly["uniqueDiscoveries"])
    }

    @Test
    fun aWorseOrEqualTotalWritesNothing() {
        val day = mapOf("score" to 350L, "moleculeScore" to 200L, "scienceScore" to 150L)
        assertNull(FirestoreLeaderboard.combine("Ada", entry(200, 150), day, null))
        assertFailsWith<IllegalArgumentException> { FirestoreLeaderboard.combine("Ada", entry(100, 400), day, null) }
    }
}
