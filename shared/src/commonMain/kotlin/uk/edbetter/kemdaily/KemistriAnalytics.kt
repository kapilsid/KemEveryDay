package uk.edbetter.kemdaily

import uk.edbetter.kemdaily.core.game.ChallengeCode
import uk.edbetter.kemdaily.core.game.GameMode

/**
 * Thin wrapper around Firebase Analytics and Crashlytics for KemistriEveryday.
 * All calls swallow exceptions so a misconfigured Firebase project never crashes the app.
 *
 * Events tracked (stream to BigQuery once export is linked in Firebase Console):
 *   level_start      – game session started (mode: daily / standard)
 *   level_end        – game finished (score, discoveries, mission_achieved)
 *   mission_complete – player reached the daily mission target
 *   post_score       – best Science score recorded
 *   hint_used        – hint button tapped
 *   element_guess    – element-of-day guess (correct / wrong)
 *   formula_accepted – valid molecule formula submitted
 *   challenge_shared   – friend challenge shared from a Daily board or Science Uncovered result (mode: board / science)
 *   challenge_accepted – friend challenge accepted (source: link / code)
 *   challenge_result   – finished attempt at an accepted challenge (outcome, attempt)
 */
object KemistriAnalytics {

    /** Sends an event to Firebase Analytics; set by each platform at launch. Values are String or Long. */
    var sink: ((event: String, params: Map<String, Any>) -> Unit)? = null

    // ---- Game lifecycle ---------------------------------------------------

    fun gameStarted(mode: GameMode) {
        log("level_start") {
            put("mode", mode.name.lowercase())
        }
    }

    fun gameFinished(mode: GameMode, score: Int, discoveries: Int, missionAchieved: Boolean) {
        log("level_end") {
            put("mode", mode.name.lowercase())
            put("score", score.toLong())
            put("unique_discoveries", discoveries.toLong())
            put("mission_achieved", if (missionAchieved) "true" else "false")
        }
    }

    fun missionComplete(score: Int, discoveries: Int) {
        log("mission_complete") {
            put("score", score.toLong())
            put("unique_discoveries", discoveries.toLong())
        }
    }

    // ---- Engagement signals -----------------------------------------------

    fun hintUsed() { log("hint_used") {} }

    fun formulaAccepted(formulaLength: Int) {
        log("formula_accepted") { put("formula_length", formulaLength.toLong()) }
    }

    // ---- Science / element-of-day -----------------------------------------

    fun scienceBest(score: Int) {
        log("post_score") {
            put("score", score.toLong())
            put("game", "science")
        }
    }

    fun elementGuess(symbol: String, correct: Boolean) {
        log("element_guess") {
            put("symbol", symbol)
            put("correct", if (correct) "true" else "false")
        }
    }

    // ---- Friend challenges ------------------------------------------------

    fun challengeShared(mode: ChallengeCode.Mode, score: Int, hasTime: Boolean) {
        log("challenge_shared") {
            put("mode", mode.name.lowercase())
            put("score", score.toLong())
            put("has_time", if (hasTime) "true" else "false")
        }
    }

    fun challengeAccepted(mode: ChallengeCode.Mode, targetScore: Int, hasTime: Boolean, source: String, daysOld: Long) {
        log("challenge_accepted") {
            put("mode", mode.name.lowercase())
            put("target_score", targetScore.toLong())
            put("has_time", if (hasTime) "true" else "false")
            put("source", source)
            put("days_old", daysOld)
        }
    }

    fun challengeResult(mode: ChallengeCode.Mode, targetScore: Int, score: Int, attempt: Int, outcome: String) {
        log("challenge_result") {
            put("mode", mode.name.lowercase())
            put("target_score", targetScore.toLong())
            put("score", score.toLong())
            put("attempt", attempt.toLong())
            put("outcome", outcome)
        }
    }

    // ---- Helper -----------------------------------------------------------

    private inline fun log(event: String, params: MutableMap<String, Any>.() -> Unit) {
        runCatching { sink?.invoke(event, buildMap(params)) }
    }
}
