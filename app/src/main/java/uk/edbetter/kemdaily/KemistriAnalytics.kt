package uk.edbetter.kemdaily

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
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

    private var fa: FirebaseAnalytics? = null

    fun init(context: Context) {
        fa = runCatching { FirebaseAnalytics.getInstance(context) }.getOrNull()
        runCatching {
            val version = context.packageManager
                .getPackageInfo(context.packageName, 0).versionName ?: "unknown"
            FirebaseCrashlytics.getInstance().also {
                it.setCrashlyticsCollectionEnabled(true)
                it.setCustomKey("version_name", version)
            }
        }
    }

    // ---- Game lifecycle ---------------------------------------------------

    fun gameStarted(mode: GameMode) {
        log(FirebaseAnalytics.Event.LEVEL_START) {
            putString("mode", mode.name.lowercase())
        }
    }

    fun gameFinished(mode: GameMode, score: Int, discoveries: Int, missionAchieved: Boolean) {
        log(FirebaseAnalytics.Event.LEVEL_END) {
            putString("mode", mode.name.lowercase())
            putLong(FirebaseAnalytics.Param.SCORE, score.toLong())
            putLong("unique_discoveries", discoveries.toLong())
            putString("mission_achieved", if (missionAchieved) "true" else "false")
        }
    }

    fun missionComplete(score: Int, discoveries: Int) {
        log("mission_complete") {
            putLong(FirebaseAnalytics.Param.SCORE, score.toLong())
            putLong("unique_discoveries", discoveries.toLong())
        }
    }

    // ---- Engagement signals -----------------------------------------------

    fun hintUsed() { log("hint_used") {} }

    fun formulaAccepted(formulaLength: Int) {
        log("formula_accepted") { putLong("formula_length", formulaLength.toLong()) }
    }

    // ---- Science / element-of-day -----------------------------------------

    fun scienceBest(score: Int) {
        log(FirebaseAnalytics.Event.POST_SCORE) {
            putLong(FirebaseAnalytics.Param.SCORE, score.toLong())
            putString("game", "science")
        }
    }

    fun elementGuess(symbol: String, correct: Boolean) {
        log("element_guess") {
            putString("symbol", symbol)
            putString("correct", if (correct) "true" else "false")
        }
    }

    // ---- Friend challenges ------------------------------------------------

    fun challengeShared(mode: ChallengeCode.Mode, score: Int, hasTime: Boolean) {
        log("challenge_shared") {
            putString("mode", mode.name.lowercase())
            putLong(FirebaseAnalytics.Param.SCORE, score.toLong())
            putString("has_time", if (hasTime) "true" else "false")
        }
    }

    fun challengeAccepted(mode: ChallengeCode.Mode, targetScore: Int, hasTime: Boolean, source: String, daysOld: Long) {
        log("challenge_accepted") {
            putString("mode", mode.name.lowercase())
            putLong("target_score", targetScore.toLong())
            putString("has_time", if (hasTime) "true" else "false")
            putString("source", source)
            putLong("days_old", daysOld)
        }
    }

    fun challengeResult(mode: ChallengeCode.Mode, targetScore: Int, score: Int, attempt: Int, outcome: String) {
        log("challenge_result") {
            putString("mode", mode.name.lowercase())
            putLong("target_score", targetScore.toLong())
            putLong(FirebaseAnalytics.Param.SCORE, score.toLong())
            putLong("attempt", attempt.toLong())
            putString("outcome", outcome)
        }
    }

    // ---- Helper -----------------------------------------------------------

    private inline fun log(event: String, params: Bundle.() -> Unit) {
        runCatching { fa?.logEvent(event, Bundle().apply(params)) }
    }
}
