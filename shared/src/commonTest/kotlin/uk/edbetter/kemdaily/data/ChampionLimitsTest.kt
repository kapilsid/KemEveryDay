package uk.edbetter.kemdaily.data

import uk.edbetter.kemdaily.core.time.*
import kotlinx.datetime.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.Test

class ChampionLimitsTest {
    private fun entry(molecule: Int, unique: Int, science: Int, solved: Int) =
        ScienceScoreSubmission(LocalDate.of(2026, 10, 16), molecule, science, unique, solved, contentVersion = 1)

    @Test fun totalIsBothGamesAdded() {
        assertEquals(1000, entry(molecule = 750, unique = 10, science = 250, solved = 3).score)
    }

    @Test fun fiveLifeRulesPreserveThePreviousMaximumBonus() {
        assertEquals(5, ScienceMysteries.STARTING_LIVES)
        assertEquals(150, ScienceMysteries.STARTING_LIVES * ScienceMysteries.LIFE_BONUS)
    }

    @Test fun realisticScoresAreAccepted() {
        assertTrue(ChampionLimits.isPlausible(entry(molecule = 750, unique = 10, science = 250, solved = 3)))
        assertTrue(ChampionLimits.isPlausible(entry(molecule = 0, unique = 0, science = 0, solved = 0)))
        assertTrue(ChampionLimits.isPlausible(entry(molecule = 20 * 130, unique = 20, science = 100, solved = 1)))
        // Themed boards: golden doubles, detective, reaction pair, chain reaction and combustion.
        assertTrue(ChampionLimits.isPlausible(entry(molecule = 20 * 130 + 405, unique = 20, science = 100, solved = 1)))
    }

    @Test fun twistBonusMatchesTheGameRules() {
        assertEquals(405, ChampionLimits.MAX_TWIST_BONUS)
        assertEquals(3005, ChampionLimits.maxMoleculeScore(20))
    }

    @Test fun impossibleScoresAreRejected() {
        assertFalse(ChampionLimits.isPlausible(entry(molecule = 20 * 130 + 406, unique = 20, science = 0, solved = 0)))
        assertFalse(ChampionLimits.isPlausible(entry(molecule = 500, unique = 0, science = 0, solved = 0)))
        assertFalse(ChampionLimits.isPlausible(entry(molecule = 100, unique = 21, science = 0, solved = 0)))
        assertTrue(ChampionLimits.isPlausible(entry(molecule = 100, unique = 2, science = 525, solved = 3)))
        assertFalse(ChampionLimits.isPlausible(entry(molecule = 100, unique = 2, science = 526, solved = 3)))
        assertFalse(ChampionLimits.isPlausible(entry(molecule = -1, unique = 2, science = 0, solved = 0)))
        assertFalse(ChampionLimits.isPlausible(entry(molecule = 100, unique = 2, science = 400, solved = 4)))
    }
}
