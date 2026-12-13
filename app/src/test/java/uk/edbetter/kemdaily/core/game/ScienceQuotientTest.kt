package uk.edbetter.kemdaily.core.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScienceQuotientTest {
    @Test fun learningRaisesTheQuotient() {
        assertEquals(0, ScienceQuotient.of(0, 0, 0))
        assertEquals(10 * 12 + 25 * 2 + 50, ScienceQuotient.of(pages = 12, reactions = 2, weeks = 1))
    }

    @Test fun ranksClimbInOrder() {
        assertEquals(ScienceRank.CURIOUS_MIND, ScienceRank.of(0))
        assertEquals(ScienceRank.LAB_ASSISTANT, ScienceRank.of(50))
        assertEquals(ScienceRank.LAB_ASSISTANT, ScienceRank.of(149))
        assertEquals(ScienceRank.NOBEL_LAUREATE, ScienceRank.of(99_999))
        assertNull(ScienceRank.NOBEL_LAUREATE.next)
        ScienceRank.entries.zipWithNext().forEach { (a, b) -> assertTrue(a.minSq < b.minSq) }
    }

    @Test fun theTopRankNeedsBothGames() {
        // The Molecule Board alone is not enough for the top rank; Science Uncovered matters too.
        val board = ScienceQuotient.of(DiscoveryBook.entries.size, Reactions.all.size, 0)
        assertTrue("$board", board < ScienceRank.NOBEL_LAUREATE.minSq)
        val everything = ScienceQuotient.of(DiscoveryBook.entries.size, Reactions.all.size, 0, mysteries = uk.edbetter.kemdaily.data.ScienceMysteries.expanded.size)
        assertTrue("$everything", everything >= ScienceRank.NOBEL_LAUREATE.minSq)
    }
}
