package uk.edbetter.kemdaily.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import uk.edbetter.kemdaily.DailyReminder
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
import uk.edbetter.kemdaily.core.game.DailyPlan
import uk.edbetter.kemdaily.core.game.DailyPlans
import uk.edbetter.kemdaily.core.game.WeeklyGoal
import uk.edbetter.kemdaily.core.game.DiscoveryBook
import uk.edbetter.kemdaily.data.ElementOfDay
import uk.edbetter.kemdaily.data.DailyElement
import uk.edbetter.kemdaily.core.game.ScienceQuotient
import uk.edbetter.kemdaily.core.game.ScienceRank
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

/** How a finished board or Science run compares with the accepted friend challenge. */
data class ChallengeResult(val target: ChallengeCode, val outcome: ChallengeCode.Outcome, val attempt: Int)

/** Where an accepted challenge is played. */
enum class ChallengePlay { DAILY_BOARD, PAST_BOARD, SCIENCE }

/** Science Quotient with what it is made of. */
data class SqState(val sq: Int, val rank: ScienceRank, val pages: Int, val reactions: Int, val weeks: Int, val elements: Int = 0)

/** This week's goal and how far the player has got. */
data class WeeklyProgress(val weekStart: LocalDate, val goal: WeeklyGoal, val found: Int, val weeksCompleted: Int) {
    val complete: Boolean get() = found >= goal.target
}

data class SettingsState(
    val sound: Boolean,
    val vibration: Boolean,
    val reducedMotion: Boolean,
    val languageTag: String = "system",
    val dailyReminder: Boolean = false,
    /** Low-memory phones get the calm effects too, whatever the Reduced motion setting says. */
    val lowRam: Boolean = false,
) {
    val calmMotion: Boolean get() = reducedMotion || lowRam
}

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
    private val _scienceChallengeResult = MutableStateFlow<ChallengeResult?>(null)
    val scienceChallengeResult: StateFlow<ChallengeResult?> = _scienceChallengeResult.asStateFlow()
    /** Science play clock: the slot being timed and when the interval started (elapsedRealtime). */
    private var scienceClockSlot: String? = null
    private var scienceClockStartedAt: Long = 0L
    /** Phase of the loaded game at the last publish, so a game is counted once when it becomes FINISHED. */
    private var lastPhase: GamePhase? = null
    /** Play-clock start (elapsedRealtime) while the board is on screen, or null when paused. */
    private var clockStartedAt: Long? = null
    /** Set when a challenge is accepted, so the next start of that mode begins a new board. */
    private var freshStartMode: GameMode? = null

    private val _book = MutableStateFlow(repository.discoveryBook())
    /** Ids of everything the player has ever discovered. */
    val book: StateFlow<Set<String>> = _book.asStateFlow()
    private val _newToBook = MutableStateFlow<String?>(null)
    /** The id of the last discovery when it was a new page in the Discovery Book. */
    val newToBook: StateFlow<String?> = _newToBook.asStateFlow()
    private val _weekly = MutableStateFlow(weeklySnapshot())
    val weekly: StateFlow<WeeklyProgress> = _weekly.asStateFlow()
    private val _sq = MutableStateFlow(sqSnapshot())
    /** The player's Science Quotient and rank. */
    val sq: StateFlow<SqState> = _sq.asStateFlow()
    private val _sqGain = MutableStateFlow<Pair<String, Int>?>(null)
    /** SQ the last discovery (by substance id) earned, if it taught the player something new. */
    val sqGain: StateFlow<Pair<String, Int>?> = _sqGain.asStateFlow()
    private val _rankUp = MutableStateFlow<ScienceRank?>(null)
    /** Set when the player reaches a new rank, until the celebration is dismissed. */
    val rankUp: StateFlow<ScienceRank?> = _rankUp.asStateFlow()
    private val _twistIntro = MutableStateFlow(false)
    /** True when today's theme and twists should be introduced on the Daily board. */
    val twistIntro: StateFlow<Boolean> = _twistIntro.asStateFlow()

    init {
        connectScienceLeaderboard()
    }

    fun dismissTwistIntro() {
        _twistIntro.value = false
        activeDailyDate?.let(repository::markTwistIntroSeen)
    }

    /** Today's plan for the Home screen, or null before themed boards begin. */
    fun todayPlan(): DailyPlan? = DailyPlans.forDate(todayUtc())

    private fun weeklySnapshot(): WeeklyProgress {
        val week = WeeklyGoal.weekStart(todayUtc())
        val goal = WeeklyGoal.forWeek(week)
        return WeeklyProgress(week, goal, goal.progress(repository.weeklyFinds(week)), repository.completedWeeks())
    }

    fun refreshWeekly() { _weekly.value = weeklySnapshot(); _sq.value = sqSnapshot() }

    fun dismissRankUp() { _rankUp.value = null }

    /** Burns the best fuel found on this board with the board's oxygen. */
    fun burn() { flushClock(); engine?.burn(); publish() }
    fun dismissBurn() { engine?.dismissBurn(); publish() }

    private val _elementCards = MutableStateFlow(repository.elementCards())
    /** Element symbols collected as mission rewards. */
    val elementCards: StateFlow<Set<String>> = _elementCards.asStateFlow()
    private val _newCard = MutableStateFlow<DailyElement?>(null)
    /** The card just won for completing today's mission, shown in the mission dialog. */
    val newCard: StateFlow<DailyElement?> = _newCard.asStateFlow()
    private val _perfectBoards = MutableStateFlow(repository.perfectBoards().size)
    val perfectBoards: StateFlow<Int> = _perfectBoards.asStateFlow()

    /** Completing a Daily mission gives one element card per board date, never a duplicate while any are left. */
    private fun awardCard(date: LocalDate) {
        val symbol = repository.awardElementCard(date) { owned ->
            ElementOfDay.all.map { it.symbol }.filterNot { it in owned }.randomOrNull()
        } ?: return
        _elementCards.value = repository.elementCards()
        _newCard.value = ElementOfDay.all.firstOrNull { it.symbol == symbol }
    }

    fun dismissCard() { _newCard.value = null }

    /** Twenty moves, twenty different substances. */
    fun isPerfect(state: GameState): Boolean =
        state.discoveryHistory.size >= uk.edbetter.kemdaily.core.game.STARTING_MOVES && state.discoveryHistory.distinct().size == state.discoveryHistory.size

    private val _museum = MutableStateFlow(repository.solvedMysteries())
    /** Ids of every Science Uncovered mystery the player has solved. */
    val museum: StateFlow<Set<String>> = _museum.asStateFlow()

    /** A solved mystery joins the Science Museum; the first time, it raises the Science Quotient. Returns whether it was new. */
    fun mysterySolved(id: String): Boolean {
        val before = _sq.value
        val added = repository.addSolvedMystery(id)
        if (added) {
            _museum.value = repository.solvedMysteries()
            val after = sqSnapshot()
            _sq.value = after
            if (after.rank.ordinal > before.rank.ordinal) _rankUp.value = after.rank
        }
        return added
    }

    private fun raiseSq(change: () -> Unit) {
        val before = _sq.value
        change()
        val after = sqSnapshot()
        _sq.value = after
        if (after.rank.ordinal > before.rank.ordinal) _rankUp.value = after.rank
    }

    fun connectionAnswered(date: LocalDate): Boolean = repository.connectionAnswered(date)
    fun connectionCorrect(id: String): Boolean = id in repository.connectionsCorrect()

    /** Answers Connection Friday's question; a right answer adds to the Science Quotient once per connection. */
    fun answerConnection(date: LocalDate, connection: uk.edbetter.kemdaily.data.Connection, choice: String): Boolean {
        val correct = choice == connection.answer
        if (!repository.connectionAnswered(date)) raiseSq { repository.answerConnection(date, connection.id, correct) }
        return correct
    }

    /** Records a run with all three solved and no life lost; returns how many such days there have been. */
    fun recordPerfectInvestigation(date: LocalDate): Int {
        repository.addPerfectInvestigation(date)
        return repository.perfectInvestigations().size
    }

    fun secretSolved(date: LocalDate): Boolean = repository.secretSolved(date)

    /** Showing the answer ends the secret mystery without adding it to the museum. */
    fun revealSecret(date: LocalDate) = repository.markSecretSolved(date)

    /** Solving the secret Sunday mystery adds it to the Science Museum; it never changes the day's score. */
    fun solveSecret(date: LocalDate, id: String): Boolean {
        repository.markSecretSolved(date)
        return mysterySolved(id)
    }

    /** The player names a mystery tile's element. A right answer adds to their Science Quotient. */
    fun answerMystery(symbol: String): Boolean {
        flushClock()
        val correct = engine?.answerMystery(symbol) ?: return false
        if (correct) {
            val before = _sq.value
            repository.elementsIdentified += 1
            val after = sqSnapshot()
            _sq.value = after
            if (after.rank.ordinal > before.rank.ordinal) _rankUp.value = after.rank
        }
        publish()
        return correct
    }

    private fun sqSnapshot(): SqState {
        val pages = DiscoveryBook.filledKeys(repository.discoveryBook()).size
        val reactions = repository.reactionsSeen().size
        val weeks = repository.completedWeeks()
        val elements = repository.elementsIdentified
        val mysteries = repository.solvedMysteries().size
        val connections = repository.connectionsCorrect().size
        val sq = ScienceQuotient.of(pages, reactions, weeks, elements, mysteries, connections)
        return SqState(sq, ScienceRank.of(sq), pages, reactions, weeks, elements)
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
        val plan = if (boardDate != null) DailyPlans.forDate(boardDate) else DailyPlans.forSeed(seed)
        engine = GameEngine(seed, mode, plan).also { saved?.let(it::restore) }
        _twistIntro.value = mode == GameMode.DAILY && plan != null && boardDate != null && !repository.twistIntroSeen(boardDate)
        refreshWeekly()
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
     * Makes [code] the active challenge and says where to play it. Today's board is the normal
     * Daily board (so it still counts for streaks); an earlier board is played as a Friend challenge.
     * Science challenges always get their own run of that day's mysteries, so the daily run, its
     * best score and Daily Champions are never touched.
     */
    fun acceptChallenge(code: ChallengeCode, source: String): ChallengePlay {
        val today = todayUtc()
        repository.activeChallenge = code
        _challengeDialog.value = null
        KemistriAnalytics.challengeAccepted(code.mode, code.score, code.hasTime, source, ChronoUnit.DAYS.between(code.date, today))
        return when (code.mode) {
            ChallengeCode.Mode.SCIENCE -> {
                repository.challengeScienceDate = code.date
                resetScienceChallengeRun(code.date)
                ChallengePlay.SCIENCE
            }
            ChallengeCode.Mode.BOARD -> {
                repository.challengeBoardDate = code.date
                val mode = if (code.date == today) GameMode.DAILY else GameMode.CHALLENGE
                freshStartMode = mode
                if (mode == GameMode.DAILY) ChallengePlay.DAILY_BOARD else ChallengePlay.PAST_BOARD
            }
        }
    }

    /** The challenge this finished Daily or Friend challenge game can send, or null. */
    fun challengeFor(state: GameState): ChallengeCode? {
        val date = activeDailyDate ?: return null
        if (state.mode == GameMode.STANDARD || state.phase != GamePhase.FINISHED || state.score <= 0) return null
        return ChallengeCode.of(ChallengeCode.Mode.BOARD, date, state.score, state.uniqueDiscoveries.size, (state.elapsedMillis / 1000).toInt())
    }

    fun challengeShared(code: ChallengeCode) = KemistriAnalytics.challengeShared(code.mode, code.score, code.hasTime)

    /** Called once per finished board: [publish] only calls it on the change to FINISHED. */
    private fun recordChallengeAttempt(state: GameState) {
        val target = repository.activeChallenge ?: return
        if (target.mode != ChallengeCode.Mode.BOARD || state.mode == GameMode.STANDARD || state.seed != target.seed) return
        _challengeResult.value = recordAttempt(target, state.score, state.uniqueDiscoveries.size, (state.elapsedMillis / 1000).toInt())
    }

    private fun recordAttempt(target: ChallengeCode, score: Int, count: Int, seconds: Int): ChallengeResult {
        val attempt = repository.recordChallengeAttempt()
        val outcome = target.compare(score, count, seconds)
        KemistriAnalytics.challengeResult(target.mode, target.score, score, attempt, outcome.name.lowercase())
        // Only a win, or a tie nothing could beat, ends the challenge; otherwise the player can try again.
        if (target.isFinishedBy(outcome)) repository.activeChallenge = null
        return ChallengeResult(target, outcome, attempt)
    }

    // ---- Science Uncovered runs (daily, or a Friend challenge) ------------

    private fun scienceSlot(challenge: Boolean) =
        if (challenge) LocalRepository.SCIENCE_CHALLENGE else LocalRepository.SCIENCE_DAILY

    private fun resetScienceChallengeRun(date: LocalDate) {
        repository.saveScienceRun(ScienceRunSnapshot(date), LocalRepository.SCIENCE_CHALLENGE)
        repository.setScienceTime(LocalRepository.SCIENCE_CHALLENGE, date, 0L)
        _scienceChallengeResult.value = null
    }

    /** Starts the Science Friend challenge run again from its first mystery. */
    fun restartScienceChallenge() {
        resetScienceChallengeRun(repository.challengeScienceDate ?: todayUtc())
    }

    /** The Science screen is visible: play time runs while its run is not over. */
    fun resumeScienceClock(challenge: Boolean) {
        flushScienceClock()
        scienceClockSlot = scienceSlot(challenge)
        scienceClockStartedAt = SystemClock.elapsedRealtime()
    }

    fun pauseScienceClock() { flushScienceClock(); scienceClockSlot = null }

    private fun flushScienceClock() {
        val slot = scienceClockSlot ?: return
        val now = SystemClock.elapsedRealtime()
        val run = repository.peekScienceRun(slot)
        if (run != null && !run.runOver) {
            repository.setScienceTime(slot, run.date, repository.scienceTime(slot, run.date) + (now - scienceClockStartedAt))
        }
        scienceClockStartedAt = now
    }

    private fun scienceSeconds(run: ScienceRunSnapshot, challenge: Boolean): Int =
        (repository.scienceTime(scienceSlot(challenge), run.date) / 1000).toInt()

    /** The challenge a finished Science run can send, or null. */
    fun scienceChallengeFor(run: ScienceRunSnapshot, challenge: Boolean): ChallengeCode? {
        if (!run.runOver || run.totalScore <= 0) return null
        return ChallengeCode.of(ChallengeCode.Mode.SCIENCE, run.date, run.totalScore, run.solvedCount, scienceSeconds(run, challenge))
    }

    fun submit() {
        flushClock()
        val result = engine?.submit()
        if (result is SubmitResult.Accepted) {
            KemistriAnalytics.formulaAccepted(result.discovery.substance.formula.length)
            val id = result.discovery.substance.id
            val before = _sq.value
            _newToBook.value = if (repository.addToBook(id)) id else null
            _book.value = repository.discoveryBook()
            result.discovery.completedReaction?.let { repository.addReaction(it.id) }
            val date = activeDailyDate
            if (result.state.mode == GameMode.DAILY && date != null) {
                repository.addWeeklyFind(WeeklyGoal.weekStart(date), id)
                refreshWeekly()
            }
            val after = sqSnapshot()
            _sq.value = after
            _sqGain.value = (after.sq - before.sq).takeIf { it > 0 }?.let { id to it }
            if (after.rank.ordinal > before.rank.ordinal) _rankUp.value = after.rank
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
    fun setDailyReminder(value: Boolean) {
        repository.dailyReminderEnabled = value
        DailyReminder.refresh(getApplication())
        _settings.value = settingsSnapshot()
    }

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

    fun loadScienceRun(challenge: Boolean = false): ScienceRunSnapshot =
        if (challenge) repository.scienceRun(repository.challengeScienceDate ?: todayUtc(), LocalRepository.SCIENCE_CHALLENGE)
        else repository.scienceRun(todayUtc())

    fun saveScienceRun(run: ScienceRunSnapshot, challenge: Boolean = false) {
        val slot = scienceSlot(challenge)
        // Count play time up to this answer before the run can end.
        if (scienceClockSlot == slot) flushScienceClock()
        // The stored run tells whether this save is the one that ends it, so a recreated screen
        // re-saving a finished run never records the attempt twice.
        val wasOver = repository.peekScienceRun(slot)?.let { it.date == run.date && it.runOver } ?: false
        repository.saveScienceRun(run, slot)
        if (!challenge) {
            _scienceLeaderboard.value = repository.scienceLeaderboard()
            if (run.runOver) submitDailyChampions()
            return
        }
        val target = repository.activeChallenge
        if (run.runOver && !wasOver && target != null && target.mode == ChallengeCode.Mode.SCIENCE && target.date == run.date) {
            _scienceChallengeResult.value = recordAttempt(target, run.totalScore, run.solvedCount, scienceSeconds(run, true))
        }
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
        val date = activeDailyDate
        if (state.mode == GameMode.DAILY && date != null && state.missionAchieved) awardCard(date)
        if (state.phase == GamePhase.FINISHED && isPerfect(state)) {
            repository.addPerfectBoard(state.seed)
            _perfectBoards.value = repository.perfectBoards().size
        }
        if (state.phase == GamePhase.FINISHED) {
            KemistriAnalytics.gameFinished(state.mode, state.score, state.uniqueDiscoveries.size, state.missionAchieved)
            repository.recordLeaderboard(state)
            _leaderboard.value = repository.leaderboard()
        }
        // Reaching the mission or ending the hunt both count as playing that day's board.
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
        dailyReminder = repository.dailyReminderEnabled,
        lowRam = (getApplication<Application>().getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager)?.isLowRamDevice == true,
    )

    private val _showIntro = MutableStateFlow(!repository.introSeen)
    /** The intro plays once, on first launch, and again from Settings. */
    val showIntro: StateFlow<Boolean> = _showIntro.asStateFlow()

    fun finishIntro() { repository.introSeen = true; _showIntro.value = false }
    fun replayIntro() { _showIntro.value = true }
}
