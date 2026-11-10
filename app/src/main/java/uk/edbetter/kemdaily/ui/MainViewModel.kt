package uk.edbetter.kemdaily.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import uk.edbetter.kemdaily.KemistriAnalytics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uk.edbetter.kemdaily.R
import uk.edbetter.kemdaily.LocaleManager
import uk.edbetter.kemdaily.core.game.Cell
import uk.edbetter.kemdaily.core.game.ChallengeCode
import uk.edbetter.kemdaily.core.game.DailyRecord
import uk.edbetter.kemdaily.core.game.DailySeed
import uk.edbetter.kemdaily.core.game.GameEngine
import uk.edbetter.kemdaily.core.game.GameMode
import uk.edbetter.kemdaily.core.game.GamePhase
import uk.edbetter.kemdaily.core.game.GameState
import uk.edbetter.kemdaily.core.game.SubmitResult
import uk.edbetter.kemdaily.data.LocalRepository
import uk.edbetter.kemdaily.data.LeaderboardEntry
import uk.edbetter.kemdaily.data.PendingRecord
import uk.edbetter.kemdaily.data.ChampionLimits
import uk.edbetter.kemdaily.data.ElementGuess
import uk.edbetter.kemdaily.data.FirebaseScienceLeaderboardGateway
import uk.edbetter.kemdaily.data.PlayerNames
import uk.edbetter.kemdaily.data.PublicScienceRank
import uk.edbetter.kemdaily.data.ScienceScoreSubmission
import uk.edbetter.kemdaily.data.ScienceRunSnapshot
import uk.edbetter.kemdaily.data.ScienceLeaderboardEntry
import uk.edbetter.kemdaily.data.SubmissionResult
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/** What the friend-challenge dialog shows: the code entry box, or a challenge ready to accept. */
sealed interface ChallengeDialog {
    data class Entry(val invalid: Boolean = false) : ChallengeDialog
    data class Accept(val code: ChallengeCode, val source: String) : ChallengeDialog
}

/** How a finished Daily board compares with the accepted friend challenge. */
data class ChallengeResult(val target: ChallengeCode, val outcome: ChallengeCode.Outcome, val attempt: Int)

data class SettingsState(val sound: Boolean, val vibration: Boolean, val reducedMotion: Boolean, val languageTag: String = "system")

data class ScienceCloudState(
    val connecting: Boolean = true,
    val online: Boolean = false,
    val playerId: String = "",
    val nickname: String = "",
    val rankings: List<PublicScienceRank> = emptyList(),
    val weeklyRankings: List<PublicScienceRank> = emptyList(),
    val message: String = "",
    val scoreSubmitted: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocalRepository(application)
    private val cloudLeaderboard = FirebaseScienceLeaderboardGateway()
    private var engine: GameEngine? = null
    private val _game = MutableStateFlow<GameState?>(null)
    val game: StateFlow<GameState?> = _game.asStateFlow()
    private val _pending = MutableStateFlow(repository.pending())
    val pending: StateFlow<List<PendingRecord>> = _pending.asStateFlow()
    private val _leaderboard = MutableStateFlow(repository.leaderboard())
    val leaderboard: StateFlow<List<LeaderboardEntry>> = _leaderboard.asStateFlow()
    private val _settings = MutableStateFlow(settingsSnapshot())
    val settings: StateFlow<SettingsState> = _settings.asStateFlow()
    private val _dailyHistory = MutableStateFlow(repository.dailyHistory())
    val dailyHistory: StateFlow<Map<LocalDate, DailyRecord>> = _dailyHistory.asStateFlow()
    private val _elementGuesses = MutableStateFlow(repository.elementGuesses())
    val elementGuesses: StateFlow<Map<LocalDate, ElementGuess>> = _elementGuesses.asStateFlow()
    private val _scienceBestScore = MutableStateFlow(repository.scienceBestScore())
    val scienceBestScore: StateFlow<Int> = _scienceBestScore.asStateFlow()
    private val _scienceLeaderboard = MutableStateFlow(repository.scienceLeaderboard())
    val scienceLeaderboard: StateFlow<List<ScienceLeaderboardEntry>> = _scienceLeaderboard.asStateFlow()
    private val _scienceCloud = MutableStateFlow(
        ScienceCloudState(nickname = repository.playerNickname.orEmpty(), message = text(R.string.champions_status_connecting)),
    )
    val scienceCloud: StateFlow<ScienceCloudState> = _scienceCloud.asStateFlow()
    private var lastScienceSubmissionAttempt: String? = null
    private val _challengeDialog = MutableStateFlow<ChallengeDialog?>(null)
    val challengeDialog: StateFlow<ChallengeDialog?> = _challengeDialog.asStateFlow()
    private val _challengeResult = MutableStateFlow<ChallengeResult?>(null)
    val challengeResult: StateFlow<ChallengeResult?> = _challengeResult.asStateFlow()
    /** Phase of the loaded game at the last publish, so a game is counted once when it becomes FINISHED. */
    private var lastPhase: GamePhase? = null
    /** Play-clock start (elapsedRealtime) while the board is on screen, or null when paused. */
    private var clockStartedAt: Long? = null
    /** Set when a challenge is accepted, so the next start of that mode begins a new board. */
    private var freshStartMode: GameMode? = null

    init {
        connectScienceLeaderboard()
    }

    /**
     * The UTC board date of the game currently loaded (Daily or Friend challenge), so a midnight
     * rollover mid-game still credits that board.
     */
    private var activeDailyDate: LocalDate? = null

    /** The UTC date of the loaded Daily or Friend challenge board. */
    val boardDate: LocalDate? get() = activeDailyDate

    fun start(mode: GameMode, fresh: Boolean = false) {
        val today = todayUtc()
        val boardDate = when (mode) {
            GameMode.DAILY -> today
            GameMode.CHALLENGE -> repository.challengeBoardDate ?: today
            GameMode.STANDARD -> null
        }
        val boardSeed = boardDate?.let { DailySeed.forDate(it.toString()) }
        // A saved Daily game from an earlier date is stale: the board has rolled over to today's seed.
        // A saved challenge game is stale once a challenge for another date has been accepted.
        // An accepted challenge always starts its board from the beginning.
        val restart = fresh || freshStartMode == mode
        freshStartMode = null
        val saved = if (restart) null else repository.loadGame(mode)
            ?.takeUnless { boardSeed != null && it.seed != boardSeed }
        val seed = saved?.seed ?: boardSeed ?: System.nanoTime()
        activeDailyDate = boardDate
        engine = GameEngine(seed, mode).also { saved?.let(it::restore) }
        // A restored game that had already finished was counted when it finished.
        lastPhase = saved?.phase ?: GamePhase.PLAYING
        _challengeResult.value = null
        // Time on screen before this game loaded belongs to no game.
        if (clockStartedAt != null) clockStartedAt = SystemClock.elapsedRealtime()
        KemistriAnalytics.gameStarted(mode)
        publish()
        recordFinishedGame()
    }

    fun select(cell: Cell) { flushClock(); engine?.select(cell); publish() }
    fun clearSelection() { flushClock(); engine?.clear(); publish() }
    fun hint() { flushClock(); KemistriAnalytics.hintUsed(); engine?.hint(); publish() }
    fun shuffle() { flushClock(); engine?.shuffle(); publish() }
    fun continueMission() {
        flushClock()
        val state = engine?.state
        if (state != null) KemistriAnalytics.missionComplete(state.score, state.uniqueDiscoveries.size)
        engine?.continueAfterMission(); publish(); recordFinishedGame()
    }
    fun dismissDiscovery() { flushClock(); engine?.dismissDiscovery(); publish() }
    fun finish() { flushClock(); engine?.finish(); publish(); recordFinishedGame() }

    /** The board screen is visible: play time runs (only while the game is in play). */
    fun resumeClock() { flushClock(); clockStartedAt = SystemClock.elapsedRealtime() }

    /** The board screen is hidden or the app is in the background. */
    fun pauseClock() { flushClock(); clockStartedAt = null; engine?.state?.let(repository::saveGame) }

    private fun flushClock() {
        val started = clockStartedAt ?: return
        val now = SystemClock.elapsedRealtime()
        engine?.tick(now - started)
        clockStartedAt = now
    }

    // ---- Friend challenges ----------------------------------------------

    /** Opens the accept dialog for a challenge link, or the code box when the link has no usable code. */
    fun openChallengeLink(link: String?) {
        val code = ChallengeCode.parse(link)
        _challengeDialog.value = if (code != null && code.isPlayableOn(todayUtc())) {
            ChallengeDialog.Accept(code, "link")
        } else {
            ChallengeDialog.Entry(invalid = true)
        }
    }

    fun openChallengeEntry() { _challengeDialog.value = ChallengeDialog.Entry() }

    fun submitChallengeCode(text: String) {
        val code = ChallengeCode.parse(text)
        _challengeDialog.value = if (code != null && code.isPlayableOn(todayUtc())) {
            ChallengeDialog.Accept(code, "code")
        } else {
            ChallengeDialog.Entry(invalid = true)
        }
    }

    fun dismissChallengeDialog() { _challengeDialog.value = null }

    /**
     * Makes [code] the active challenge. Returns the mode to play: today's board is the normal
     * Daily board (so it still counts for streaks); an earlier date is played as a Friend challenge.
     */
    fun acceptChallenge(code: ChallengeCode, source: String): GameMode {
        val today = todayUtc()
        repository.activeChallenge = code
        repository.challengeBoardDate = code.date
        _challengeDialog.value = null
        val mode = if (code.date == today) GameMode.DAILY else GameMode.CHALLENGE
        freshStartMode = mode
        KemistriAnalytics.challengeAccepted(code.score, code.hasTime, source, ChronoUnit.DAYS.between(code.date, today))
        return mode
    }

    /** The challenge this finished Daily or Friend challenge game can send, or null. */
    fun challengeFor(state: GameState): ChallengeCode? {
        val date = activeDailyDate ?: return null
        if (state.mode == GameMode.STANDARD || state.phase != GamePhase.FINISHED || state.score <= 0) return null
        return ChallengeCode.of(date, state.score, (state.elapsedMillis / 1000).toInt())
    }

    fun challengeShared(code: ChallengeCode) = KemistriAnalytics.challengeShared(code.score, code.hasTime)

    private fun recordChallengeAttempt(state: GameState) {
        val target = repository.activeChallenge ?: return
        if (state.mode == GameMode.STANDARD || state.seed != target.seed) return
        val attempt = repository.recordChallengeAttempt()
        val outcome = ChallengeCode.compare(state.score, (state.elapsedMillis / 1000).toInt(), target.score, target.seconds)
        _challengeResult.value = ChallengeResult(target, outcome, attempt)
        KemistriAnalytics.challengeResult(target.score, state.score, attempt, outcome.name.lowercase())
        // A beaten challenge is finished. An untimed tie is final too (it cannot be won on time);
        // a timed tie stays open so the player can still win on speed.
        if (outcome == ChallengeCode.Outcome.BEATEN || (outcome == ChallengeCode.Outcome.TIED && !target.hasTime)) {
            repository.activeChallenge = null
        }
    }

    fun submit() {
        flushClock()
        val result = engine?.submit()
        if (result is SubmitResult.Accepted) {
            KemistriAnalytics.formulaAccepted(result.discovery.substance.formula.length)
        }
        when (result) {
            is SubmitResult.PendingReview -> {
                repository.recordPending(result.canonicalKey, result.formula)
                _pending.value = repository.pending()
            }
            else -> Unit
        }
        publish()
        recordFinishedGame()
    }

    fun deletePending(record: PendingRecord) {
        repository.deletePending(record)
        _pending.value = repository.pending()
    }

    fun setSound(value: Boolean) { repository.soundEnabled = value; _settings.value = settingsSnapshot() }
    fun setVibration(value: Boolean) { repository.vibrationEnabled = value; _settings.value = settingsSnapshot() }
    fun setReducedMotion(value: Boolean) { repository.reducedMotion = value; _settings.value = settingsSnapshot() }
    fun setLanguage(tag: String) { repository.languageTag = tag; _settings.value = settingsSnapshot() }

    private fun publish() {
        val value = engine?.state ?: return
        if (lastPhase != GamePhase.FINISHED && value.phase == GamePhase.FINISHED) recordChallengeAttempt(value)
        lastPhase = value.phase
        _game.value = value
        repository.saveGame(value)
    }

    fun recordElementGuess(symbol: String, correct: Boolean) {
        KemistriAnalytics.elementGuess(symbol, correct)
        repository.recordElementGuess(ElementGuess(todayUtc(), symbol, correct))
        _elementGuesses.value = repository.elementGuesses()
    }

    fun refreshDailyHistory() { _dailyHistory.value = repository.dailyHistory() }

    fun recordScienceBest(score: Int) {
        KemistriAnalytics.scienceBest(score)
        repository.recordScienceBest(score)
        _scienceBestScore.value = repository.scienceBestScore()
    }

    fun loadScienceRun(): ScienceRunSnapshot = repository.scienceRun(todayUtc())

    fun saveScienceRun(run: ScienceRunSnapshot) {
        repository.saveScienceRun(run)
        _scienceLeaderboard.value = repository.scienceLeaderboard()
        if (run.runOver) submitDailyChampions()
    }

    fun refreshScienceLeaderboard() {
        lastScienceSubmissionAttempt = null
        connectScienceLeaderboard()
    }

    fun updatePlayerNickname(value: String) {
        val cleaned = PlayerNames.clean(value)
        if (!PlayerNames.isValid(cleaned)) {
            _scienceCloud.value = _scienceCloud.value.copy(message = text(R.string.champions_status_nickname_requirement))
            return
        }
        viewModelScope.launch {
            _scienceCloud.value = _scienceCloud.value.copy(connecting = true, message = text(R.string.champions_status_saving))
            try {
                val player = cloudLeaderboard.updateDisplayName(cleaned)
                repository.playerNickname = player.displayName
                _scienceCloud.value = _scienceCloud.value.copy(
                    connecting = false,
                    online = true,
                    playerId = player.uid,
                    nickname = player.displayName,
                    message = text(R.string.champions_status_saved),
                )
                loadCloudRankings()
            } catch (_: Exception) {
                _scienceCloud.value = _scienceCloud.value.copy(
                    connecting = false,
                    message = text(R.string.champions_status_save_failed),
                )
            }
        }
    }

    private fun connectScienceLeaderboard() {
        viewModelScope.launch {
            _scienceCloud.value = _scienceCloud.value.copy(connecting = true, message = text(R.string.champions_status_connecting))
            try {
                val player = cloudLeaderboard.connect(repository.playerNickname)
                repository.playerNickname = player.displayName
                _scienceCloud.value = _scienceCloud.value.copy(
                    connecting = false,
                    online = true,
                    playerId = player.uid,
                    nickname = player.displayName,
                    message = text(R.string.champions_status_connected),
                )
                loadCloudRankings()
                submitDailyChampions()
            } catch (_: Exception) {
                _scienceCloud.value = _scienceCloud.value.copy(
                    connecting = false,
                    online = false,
                    message = text(R.string.champions_status_offline_setup),
                )
            }
        }
    }

    private suspend fun loadCloudRankings() {
        try {
            val ranks = cloudLeaderboard.rankings(todayUtc())
            val weeklyRanks = cloudLeaderboard.weeklyRankings(currentWeekStartUtc())
            _scienceCloud.value = _scienceCloud.value.copy(
                rankings = ranks,
                weeklyRankings = weeklyRanks,
                online = true,
            )
        } catch (_: Exception) {
            _scienceCloud.value = _scienceCloud.value.copy(message = text(R.string.champions_status_rankings_unavailable))
        }
    }

    /** Today's partial or complete entry. An unplayed daily game contributes zero until it is finished. */
    fun championEntry(): ScienceScoreSubmission? {
        val today = todayUtc()
        val board = repository.dailyHistory()[today]
        val run = loadScienceRun().takeIf { it.runOver }
        if (board == null && run == null) return null
        return ScienceScoreSubmission(
            date = today,
            moleculeScore = board?.score ?: 0,
            scienceScore = run?.totalScore ?: 0,
            uniqueDiscoveries = board?.uniqueDiscoveries ?: 0,
            mysteriesSolved = run?.solvedCount ?: 0,
            contentVersion = 1,
        )
    }

    private fun submitDailyChampions() {
        val entry = championEntry() ?: return
        if (!_scienceCloud.value.online || !ChampionLimits.isPlausible(entry)) return
        val key = "${entry.date}:${entry.moleculeScore}:${entry.scienceScore}"
        if (lastScienceSubmissionAttempt == key) return
        lastScienceSubmissionAttempt = key
        viewModelScope.launch {
            _scienceCloud.value = _scienceCloud.value.copy(message = text(R.string.champions_status_submitting))
            when (val result = cloudLeaderboard.submit(entry)) {
                is SubmissionResult.Accepted -> {
                    _scienceCloud.value = _scienceCloud.value.copy(
                        scoreSubmitted = true,
                        message = result.rank?.let { text(R.string.champions_status_submitted_rank, it) }
                            ?: text(R.string.champions_status_submitted),
                    )
                    loadCloudRankings()
                }
                SubmissionResult.UpToDate -> {
                    _scienceCloud.value = _scienceCloud.value.copy(scoreSubmitted = true, message = text(R.string.champions_status_already_submitted))
                    loadCloudRankings()
                }
                SubmissionResult.Offline -> {
                    _scienceCloud.value = _scienceCloud.value.copy(message = text(R.string.champions_status_offline_retry))
                }
                is SubmissionResult.Rejected -> {
                    _scienceCloud.value = _scienceCloud.value.copy(message = result.reason)
                }
            }
        }
    }

    private fun recordFinishedGame() {
        val state = engine?.state ?: return
        if (state.phase == GamePhase.FINISHED) {
            KemistriAnalytics.gameFinished(state.mode, state.score, state.uniqueDiscoveries.size, state.missionAchieved)
            repository.recordLeaderboard(state)
            _leaderboard.value = repository.leaderboard()
        }
        // Reaching the mission or ending the hunt both count as playing that day's board.
        val date = activeDailyDate
        if (state.mode == GameMode.DAILY && date != null && state.phase != GamePhase.PLAYING) {
            repository.recordDaily(
                DailyRecord(
                    date = date,
                    score = state.score,
                    uniqueDiscoveries = state.uniqueDiscoveries.size,
                    missionAchieved = state.missionAchieved,
                    completedAt = System.currentTimeMillis(),
                ),
            )
            refreshDailyHistory()
            submitDailyChampions()
        }
    }

    fun todayUtc(): LocalDate = LocalDate.now(ZoneOffset.UTC)

    fun currentWeekStartUtc(): LocalDate =
        todayUtc().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    /** Status text follows the app-selected language instead of the device/application locale. */
    private fun text(id: Int, vararg args: Any): String =
        LocaleManager.wrap(getApplication(), repository.languageTag).getString(id, *args)

    private fun settingsSnapshot() = SettingsState(
        repository.soundEnabled, repository.vibrationEnabled, repository.reducedMotion, repository.languageTag,
    )
}
