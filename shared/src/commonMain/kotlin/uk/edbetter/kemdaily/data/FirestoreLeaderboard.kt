package uk.edbetter.kemdaily.data

import kotlinx.datetime.LocalDate
import uk.edbetter.kemdaily.core.time.startOfWeek

typealias Fields = Map<String, Any?>

/**
 * The few Firebase calls the leaderboard needs. Each platform wraps its own Firebase SDK, so the
 * rules about what is written live once, in [FirestoreLeaderboard], and must match firestore.rules.
 */
interface FirestoreClient {
    /** The anonymous player's id, or null before the first sign-in. */
    val userId: String?
    suspend fun signIn(): String
    suspend fun read(path: String): Fields?
    /** Writes the whole document and sets [timestampField] to the server's time. */
    suspend fun write(path: String, fields: Fields, timestampField: String)
    /** Documents of [collection] by descending score, as id to fields. */
    suspend fun topScores(collection: String, limit: Int): List<Pair<String, Fields>>
    /** Reads both documents, then writes what [change] returns, atomically. Returns false when it returns null. */
    suspend fun updateScores(dailyPath: String, weeklyPath: String, change: (daily: Fields?, weekly: Fields?) -> ScoreWrite?): Boolean
}

/** New documents for a day and its week; `submittedAt` and `updatedAt` are set to the server's time. */
class ScoreWrite(val daily: Fields, val weekly: Fields)

/** The combined Daily Champions leaderboard. */
class FirestoreLeaderboard(private val firestore: FirestoreClient) : LeaderboardService {
    private var player: LeaderboardPlayer? = null

    override suspend fun connect(preferredName: String?): LeaderboardPlayer {
        val uid = firestore.userId ?: firestore.signIn()
        val storedName = (firestore.read("$PLAYERS/$uid")?.get("displayName") as? String)?.takeIf(PlayerNames::isValid)
        val displayName = storedName ?: preferredName?.takeIf(PlayerNames::isValid)
            ?: PlayerNames.generated(uid)
        if (storedName == null) writeProfile(uid, displayName)
        return LeaderboardPlayer(uid, displayName).also { player = it }
    }

    override suspend fun updateDisplayName(displayName: String): LeaderboardPlayer {
        require(PlayerNames.isValid(displayName)) { PlayerNames.requirement }
        val current = player ?: connect(null)
        val cleaned = PlayerNames.clean(displayName)
        writeProfile(current.uid, cleaned)
        return LeaderboardPlayer(current.uid, cleaned).also { player = it }
    }

    override suspend fun submit(submission: ScienceScoreSubmission): SubmissionResult {
        val current = player ?: connect(null)
        val dailyPath = "$SCORES/${submission.date}/$PLAYERS/${current.uid}"
        val weeklyPath = "$WEEKLY_SCORES/${submission.date.startOfWeek()}/$PLAYERS/${current.uid}"
        return try {
            val updated = firestore.updateScores(dailyPath, weeklyPath) { daily, weekly ->
                combine(current.displayName, submission, daily, weekly)
            }
            if (updated) SubmissionResult.Accepted(null) else SubmissionResult.UpToDate
        } catch (_: Exception) {
            // A concurrent submission may already have stored the same or a better total.
            try {
                val storedScore = firestore.read(dailyPath)?.intOrNull("score") ?: -1
                if (storedScore >= submission.score) SubmissionResult.UpToDate else SubmissionResult.Offline
            } catch (_: Exception) {
                SubmissionResult.Offline
            }
        }
    }

    override suspend fun rankings(date: LocalDate, limit: Int): List<PublicScienceRank> = load(SCORES, date, limit)

    override suspend fun weeklyRankings(weekStart: LocalDate, limit: Int): List<PublicScienceRank> =
        load(WEEKLY_SCORES, weekStart, limit)

    private suspend fun load(collection: String, periodStart: LocalDate, limit: Int): List<PublicScienceRank> {
        if (firestore.userId == null) connect(null)
        return firestore.topScores("$collection/$periodStart/$PLAYERS", limit).mapNotNull { (id, fields) ->
            PublicScienceRank(
                rank = 0,
                playerId = id,
                displayName = fields["displayName"] as? String ?: "Mystery Scientist",
                score = fields.intOrNull("score") ?: return@mapNotNull null,
                moleculeScore = fields.int("moleculeScore"),
                scienceScore = fields.int("scienceScore"),
                uniqueDiscoveries = fields.int("uniqueDiscoveries"),
                mysteriesSolved = fields.int("mysteriesSolved"),
                verified = fields["verified"] as? Boolean ?: false,
            )
        }.sortedWith(
            compareByDescending<PublicScienceRank> { it.score }
                .thenByDescending { it.mysteriesSolved }
                .thenBy { it.displayName.lowercase() },
        ).mapIndexed { index, rank -> rank.copy(rank = index + 1) }
    }

    private suspend fun writeProfile(uid: String, displayName: String) = firestore.write(
        "$PLAYERS/$uid",
        mapOf("displayName" to displayName, "normalizedName" to displayName.lowercase()),
        timestampField = "updatedAt",
    )

    internal companion object {
        const val PLAYERS = "players"
        const val SCORES = "daily_champions"
        const val WEEKLY_SCORES = "weekly_champions"

        private fun Fields.intOrNull(name: String): Int? = (this[name] as? Number)?.toInt()
        private fun Fields.int(name: String): Int = intOrNull(name) ?: 0

        /** The day's entry only ever improves, and the week grows by the improvement. Null when nothing is better. */
        fun combine(displayName: String, submission: ScienceScoreSubmission, daily: Fields?, weekly: Fields?): ScoreWrite? {
            val day = daily.orEmpty()
            val week = weekly.orEmpty()
            if (daily != null && day.int("score") >= submission.score) return null
            require(submission.moleculeScore >= day.int("moleculeScore") && submission.scienceScore >= day.int("scienceScore"))

            val weeklyMolecule = week.int("moleculeScore") + submission.moleculeScore - day.int("moleculeScore")
            val weeklyScience = week.int("scienceScore") + submission.scienceScore - day.int("scienceScore")
            return ScoreWrite(
                daily = mapOf(
                    "displayName" to displayName,
                    "score" to submission.score,
                    "moleculeScore" to submission.moleculeScore,
                    "scienceScore" to submission.scienceScore,
                    "uniqueDiscoveries" to submission.uniqueDiscoveries,
                    "mysteriesSolved" to submission.mysteriesSolved,
                    "contentVersion" to maxOf(day.intOrNull("contentVersion") ?: 1, submission.contentVersion),
                    "verified" to false,
                ),
                weekly = mapOf(
                    "displayName" to displayName,
                    "score" to weeklyMolecule + weeklyScience,
                    "moleculeScore" to weeklyMolecule,
                    "scienceScore" to weeklyScience,
                    "daysPlayed" to week.int("daysPlayed") + if (daily != null) 0 else 1,
                    "uniqueDiscoveries" to week.int("uniqueDiscoveries") + submission.uniqueDiscoveries - day.int("uniqueDiscoveries"),
                    "mysteriesSolved" to week.int("mysteriesSolved") + submission.mysteriesSolved - day.int("mysteriesSolved"),
                    "contentVersion" to maxOf(week.intOrNull("contentVersion") ?: 1, submission.contentVersion),
                    "verified" to false,
                ),
            )
        }
    }
}
