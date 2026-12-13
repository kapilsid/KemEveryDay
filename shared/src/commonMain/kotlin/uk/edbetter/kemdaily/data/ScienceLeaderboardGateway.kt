package uk.edbetter.kemdaily.data

import uk.edbetter.kemdaily.core.time.*
import uk.edbetter.kemdaily.core.game.FEATURED_BONUS
import uk.edbetter.kemdaily.core.game.CHAIN_MAX_PAIRS
import uk.edbetter.kemdaily.core.game.CHAIN_PAIR_BONUS
import uk.edbetter.kemdaily.core.game.COMBUSTION_BONUS
import uk.edbetter.kemdaily.core.game.MAX_GOLDEN_TILES
import uk.edbetter.kemdaily.core.game.REACTION_BONUS
import kotlinx.datetime.LocalDate

/**
 * Plausibility limits for a Daily Champions entry. firestore.rules enforces the same numbers, so keep
 * the two in step: a Molecule Board find scores at most 130 (7 atoms, 7 elements, full rarity and
 * streak), a repeat at most 30, and Science Uncovered has 3 mysteries a day: 100 points plus a 25
 * perfect bonus each, plus 30 per life left at the end (up to 5), which stays within 175 per solved
 * mystery and keeps scores from the old three-life rules comparable.
 */
object ChampionLimits {
    const val BOARD_MOVES = 20
    const val MAX_FIRST_FIND = 130
    const val MAX_REPEAT_FIND = 30
    const val MAX_MYSTERY = 175
    const val MAX_MYSTERIES = 3
    /**
     * Most a themed board can add on top of its discoveries: golden tiles each double one first
     * find, plus the detective and reaction-pair bonuses, a chain reaction's H₂ and one fuel burned.
     * 2 × 130 + 25 + 50 + 6 × 5 + 40 = 405.
     */
    const val MAX_TWIST_BONUS = MAX_GOLDEN_TILES * MAX_FIRST_FIND + FEATURED_BONUS + REACTION_BONUS +
        CHAIN_MAX_PAIRS * CHAIN_PAIR_BONUS + COMBUSTION_BONUS

    /** Repeats only score once something has been found, so an empty board scores nothing. */
    fun maxMoleculeScore(uniqueDiscoveries: Int): Int =
        if (uniqueDiscoveries == 0) 0
        else uniqueDiscoveries * MAX_FIRST_FIND + (BOARD_MOVES - uniqueDiscoveries) * MAX_REPEAT_FIND + MAX_TWIST_BONUS

    fun isPlausible(submission: ScienceScoreSubmission): Boolean = with(submission) {
        uniqueDiscoveries in 0..BOARD_MOVES &&
            moleculeScore in 0..maxMoleculeScore(uniqueDiscoveries) &&
            mysteriesSolved in 0..MAX_MYSTERIES &&
            scienceScore in 0..(mysteriesSolved * MAX_MYSTERY)
    }
}

/** Boundary between the Android UI and the Firebase Daily Champions leaderboard. */
interface ScienceLeaderboardGateway {
    suspend fun submit(submission: ScienceScoreSubmission): SubmissionResult
    suspend fun rankings(date: LocalDate, limit: Int = 100): List<PublicScienceRank>
    suspend fun weeklyRankings(weekStart: LocalDate, limit: Int = 100): List<PublicScienceRank>
}

data class ScienceScoreSubmission(
    val date: LocalDate,
    val moleculeScore: Int,
    val scienceScore: Int,
    val uniqueDiscoveries: Int,
    val mysteriesSolved: Int,
    val contentVersion: Int,
) {
    val score: Int get() = moleculeScore + scienceScore
}

data class PublicScienceRank(
    val rank: Int,
    val playerId: String,
    val displayName: String,
    val score: Int,
    val moleculeScore: Int,
    val scienceScore: Int,
    val uniqueDiscoveries: Int,
    val mysteriesSolved: Int,
    val verified: Boolean,
)

sealed interface SubmissionResult {
    data class Accepted(val rank: Int?) : SubmissionResult
    data object UpToDate : SubmissionResult
    data object Offline : SubmissionResult
    data class Rejected(val reason: String) : SubmissionResult
}

data class LeaderboardPlayer(val uid: String, val displayName: String)

/** The online leaderboard with its anonymous player, implemented with Firebase on each platform. */
interface LeaderboardService : ScienceLeaderboardGateway {
    suspend fun connect(preferredName: String?): LeaderboardPlayer
    suspend fun updateDisplayName(displayName: String): LeaderboardPlayer
}
