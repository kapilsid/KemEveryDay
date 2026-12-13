package uk.edbetter.kemdaily.data

import android.content.Context
import uk.edbetter.kemdaily.core.game.AtomTile
import uk.edbetter.kemdaily.core.game.TileSpecial
import uk.edbetter.kemdaily.core.game.WeeklyGoal
import uk.edbetter.kemdaily.core.game.Cell
import uk.edbetter.kemdaily.core.game.ChallengeCode
import uk.edbetter.kemdaily.core.game.DailyHistory
import uk.edbetter.kemdaily.core.game.DailyRecord
import uk.edbetter.kemdaily.core.game.GameMode
import uk.edbetter.kemdaily.core.game.GamePhase
import uk.edbetter.kemdaily.core.game.GameState
import java.time.LocalDate

data class PendingRecord(
    val canonicalKey: String,
    val formula: String,
    val firstSeenAt: Long,
    val lastSeenAt: Long,
    val count: Int,
)

data class LeaderboardEntry(
    val id: String,
    val mode: GameMode,
    val seed: Long,
    val score: Int,
    val uniqueDiscoveries: Int,
    val movesRemaining: Int,
    val completedAt: Long,
)

data class ScienceRunSnapshot(
    val date: LocalDate,
    val mysteryOffset: Int = 0,
    val totalScore: Int = 0,
    val lives: Int = ScienceMysteries.STARTING_LIVES,
    val solvedCount: Int = 0,
    val mysteryNumber: Int = 1,
    val visibleClues: Int = 1,
    val guessedLetters: Set<Char> = emptySet(),
    val points: Int = 100,
    val wrongAnswers: Int = 0,
    val solved: Boolean = false,
    val revealed: Boolean = false,
    val runOver: Boolean = false,
)

/** One Element a Day guess. The first guess for a date is final. */
data class ElementGuess(val date: LocalDate, val symbol: String, val correct: Boolean)

data class ScienceLeaderboardEntry(
    val date: LocalDate,
    val score: Int,
    val mysteriesSolved: Int,
    val completedAt: Long,
)

/**
 * Device-local MVP persistence. The interface is deliberately storage-agnostic so this can be
 * replaced by Room without coupling the chemistry or game engines to Android.
 */
class LocalRepository(context: Context) {
    companion object {
        /** Storage slots for Science Uncovered runs. */
        const val SCIENCE_DAILY = "science_run_v1"
        const val SCIENCE_CHALLENGE = "science_challenge_run_v1"
    }

    private val prefs = context.getSharedPreferences("kemistri_everyday", Context.MODE_PRIVATE)

    init {
        // V1 briefly stored a global collection. Discoveries now belong only to their game.
        val obsoleteKeys = prefs.all.keys.filter { it.startsWith("discovery_") }
        if (obsoleteKeys.isNotEmpty()) {
            prefs.edit().also { editor -> obsoleteKeys.forEach(editor::remove) }.apply()
        }
        // The stored streak counter was never maintained; streaks are now derived from daily history.
        if (prefs.contains("daily_streak")) prefs.edit().remove("daily_streak").apply()
    }

    fun recordPending(key: String, formula: String) {
        val now = System.currentTimeMillis()
        val storageKey = "pending_${key.replace('|', '_')}"
        val existing = prefs.getString(storageKey, null)?.split(',')
        val first = existing?.get(1)?.toLongOrNull() ?: now
        val count = (existing?.get(3)?.toIntOrNull() ?: 0) + 1
        prefs.edit().putString(storageKey, "$formula,$first,$now,$count,$key").apply()
    }

    fun pending(): List<PendingRecord> = prefs.all.entries.mapNotNull { (storageKey, value) ->
        if (!storageKey.startsWith("pending_")) return@mapNotNull null
        val parts = (value as? String)?.split(',') ?: return@mapNotNull null
        if (parts.size < 5) return@mapNotNull null
        PendingRecord(parts.drop(4).joinToString(","), parts[0], parts[1].toLong(), parts[2].toLong(), parts[3].toInt())
    }.sortedByDescending { it.lastSeenAt }

    fun deletePending(record: PendingRecord) {
        prefs.edit().remove("pending_${record.canonicalKey.replace('|', '_')}").apply()
    }

    /**
     * Keeps one best result per seed. Daily attempts therefore improve today's row rather than
     * flooding the board, while standard games retain their independently generated boards.
     */
    fun recordLeaderboard(state: GameState) {
        if (state.phase != GamePhase.FINISHED || state.mode != GameMode.DAILY) return
        val id = "${state.mode.name}_${state.seed}"
        val candidate = LeaderboardEntry(
            id = id,
            mode = state.mode,
            seed = state.seed,
            score = state.score,
            uniqueDiscoveries = state.uniqueDiscoveries.size,
            movesRemaining = state.movesRemaining,
            completedAt = System.currentTimeMillis(),
        )
        val entries = leaderboard().associateBy { it.id }.toMutableMap()
        val previous = entries[id]
        if (previous == null || candidate.score > previous.score ||
            (candidate.score == previous.score && candidate.uniqueDiscoveries > previous.uniqueDiscoveries)
        ) {
            entries[id] = candidate
            val encoded = entries.values
                .sortedByDescending { it.score }
                .take(100)
                .joinToString("\n") { entry ->
                    listOf(
                        entry.id, entry.mode.name, entry.seed, entry.score,
                        entry.uniqueDiscoveries, entry.movesRemaining, entry.completedAt,
                    ).joinToString(",")
                }
            prefs.edit().putString("leaderboard_v1", encoded).apply()
        }
    }

    fun leaderboard(): List<LeaderboardEntry> = prefs.getString("leaderboard_v1", null)
        .orEmpty()
        .lineSequence()
        .filter(String::isNotBlank)
        .mapNotNull { encoded ->
            val fields = encoded.split(',')
            if (fields.size != 7) return@mapNotNull null
            runCatching {
                LeaderboardEntry(
                    id = fields[0],
                    mode = GameMode.valueOf(fields[1]),
                    seed = fields[2].toLong(),
                    score = fields[3].toInt(),
                    uniqueDiscoveries = fields[4].toInt(),
                    movesRemaining = fields[5].toInt(),
                    completedAt = fields[6].toLong(),
                )
            }.getOrNull()
        }
        .sortedWith(compareByDescending<LeaderboardEntry> { it.score }.thenByDescending { it.uniqueDiscoveries })
        .toList()

    fun saveGame(state: GameState) {
        val encoded = listOf(
            state.mode.name,
            state.seed.toString(),
            state.board.joinToString(",", transform = ::encodeTile),
            state.selection.joinToString(",") { it.index.toString() },
            state.movesRemaining.toString(),
            state.score.toString(),
            state.uniqueDiscoveries.joinToString(","),
            state.discoveryHistory.joinToString(","),
            state.consecutiveUnique.toString(),
            state.missionAchieved.toString(),
            state.phase.name,
            state.shufflesUsed.toString(),
            state.hintsUsed.toString(),
            state.elapsedMillis.toString(),
            state.burnUsed.toString(),
        ).joinToString(";")
        prefs.edit().putString("active_${state.mode.name}", encoded).apply()
    }

    fun loadGame(mode: GameMode): GameState? = runCatching {
        val parts = prefs.getString("active_${mode.name}", null)!!.split(';')
        val board = parts[2].split(',').map(::decodeTile)
        GameState(
            mode = GameMode.valueOf(parts[0]),
            seed = parts[1].toLong(),
            board = board,
            selection = parts[3].takeIf(String::isNotEmpty)?.split(',')?.map { Cell.fromIndex(it.toInt()) }.orEmpty(),
            movesRemaining = parts[4].toInt(),
            score = parts[5].toInt(),
            uniqueDiscoveries = parts[6].takeIf(String::isNotEmpty)?.split(',')?.toSet().orEmpty(),
            discoveryHistory = parts[7].takeIf(String::isNotEmpty)?.split(',').orEmpty(),
            consecutiveUnique = parts[8].toInt(),
            missionAchieved = parts[9].toBoolean(),
            phase = GamePhase.valueOf(parts[10]),
            shufflesUsed = parts.getOrNull(11)?.toIntOrNull() ?: 0,
            hintsUsed = parts.getOrNull(12)?.toIntOrNull() ?: 0,
            elapsedMillis = parts.getOrNull(13)?.toLongOrNull() ?: 0L,
            burnUsed = parts.getOrNull(14)?.toBoolean() ?: false,
        )
    }.getOrNull()

    /** "12:O", plus ":G" golden, ":C" catalyst, ":M0"/":M1" hidden/revealed mystery, ":L<substance id>" locked. */
    private fun encodeTile(tile: AtomTile): String = "${tile.id}:${tile.symbol}" + when (tile.special) {
        null -> ""
        TileSpecial.GOLDEN -> ":G"
        TileSpecial.CATALYST -> ":C"
        TileSpecial.MYSTERY -> if (tile.revealed) ":M1" else ":M0"
        TileSpecial.LOCKED -> ":L${tile.unlockBy.orEmpty()}"
        TileSpecial.CHAIN -> ":X"
        TileSpecial.NOBLE -> ":N"
    }

    /** Also reads the "12:O" tiles of saves made before special tiles existed. */
    private fun decodeTile(encoded: String): AtomTile {
        val fields = encoded.split(':')
        val tile = AtomTile(fields[0].toLong(), fields[1])
        val special = fields.getOrNull(2) ?: return tile
        return when {
            special == "G" -> tile.copy(special = TileSpecial.GOLDEN)
            special == "C" -> tile.copy(special = TileSpecial.CATALYST)
            special == "X" -> tile.copy(special = TileSpecial.CHAIN)
            special == "N" -> tile.copy(special = TileSpecial.NOBLE)
            special.startsWith("M") -> tile.copy(special = TileSpecial.MYSTERY, revealed = special == "M1")
            special.startsWith("L") -> tile.copy(special = TileSpecial.LOCKED, unlockBy = special.drop(1))
            else -> tile
        }
    }

    /** Every substance id ever discovered, in any mode: the Discovery Book. */
    fun discoveryBook(): Set<String> = prefs.getString("book_v1", null)?.split(',')?.filter(String::isNotEmpty)?.toSet().orEmpty()

    /** Adds [id] to the book; returns true when it was not there before. */
    fun addToBook(id: String): Boolean {
        val book = discoveryBook()
        if (id in book) return false
        prefs.edit().putString("book_v1", (book + id).joinToString(",")).apply()
        return true
    }

    /** Element symbols collected as reward cards. */
    fun elementCards(): Set<String> = prefs.getString("element_cards_v1", null)?.split(',')?.filter(String::isNotEmpty)?.toSet().orEmpty()

    /** Board dates that already gave a card, so each Daily board gives at most one. */
    private fun cardDates(): Set<String> = prefs.getString("card_dates_v1", null)?.split(',')?.filter(String::isNotEmpty)?.toSet().orEmpty()

    /** Gives a new card for [date] if that board has not given one; returns the symbol, or null. */
    fun awardElementCard(date: LocalDate, choose: (Set<String>) -> String?): String? {
        if (date.toString() in cardDates()) return null
        val symbol = choose(elementCards()) ?: return null
        prefs.edit()
            .putString("element_cards_v1", (elementCards() + symbol).joinToString(","))
            .putString("card_dates_v1", (cardDates() + date.toString()).joinToString(","))
            .apply()
        return symbol
    }

    /** Seeds of boards finished with every move a new discovery; a set, so a board counts once. */
    fun perfectBoards(): Set<String> = prefs.getString("perfect_boards_v1", null)?.split(',')?.filter(String::isNotEmpty)?.toSet().orEmpty()

    fun addPerfectBoard(seed: Long) {
        prefs.edit().putString("perfect_boards_v1", (perfectBoards() + seed.toString()).joinToString(",")).apply()
    }

    private fun stringSet(key: String): Set<String> = prefs.getString(key, null)?.split(',')?.filter(String::isNotEmpty)?.toSet().orEmpty()
    private fun addTo(key: String, value: String): Boolean {
        val set = stringSet(key)
        if (value in set) return false
        prefs.edit().putString(key, (set + value).joinToString(",")).apply()
        return true
    }

    /** Connection Friday answers: the date answered, and the ids of connections answered correctly. */
    fun connectionAnswered(date: LocalDate): Boolean = date.toString() in stringSet("connection_dates_v1")
    fun connectionsCorrect(): Set<String> = stringSet("connections_v1")
    fun answerConnection(date: LocalDate, id: String, correct: Boolean) {
        addTo("connection_dates_v1", date.toString())
        if (correct) addTo("connections_v1", id)
    }

    /** Dates on which all three mysteries were solved without losing a life. */
    fun perfectInvestigations(): Set<String> = stringSet("perfect_investigations_v1")
    fun addPerfectInvestigation(date: LocalDate): Boolean = addTo("perfect_investigations_v1", date.toString())

    /** Sundays whose secret mystery has been solved. */
    fun secretSolved(date: LocalDate): Boolean = date.toString() in stringSet("secret_dates_v1")
    fun markSecretSolved(date: LocalDate) { addTo("secret_dates_v1", date.toString()) }

    /** Science Uncovered mysteries the player has solved at least once: their Science Museum. */
    fun solvedMysteries(): Set<String> = prefs.getString("museum_v1", null)?.split(',')?.filter(String::isNotEmpty)?.toSet().orEmpty()

    /** Returns true when [id] is a new exhibit. */
    fun addSolvedMystery(id: String): Boolean {
        val solved = solvedMysteries()
        if (id in solved) return false
        prefs.edit().putString("museum_v1", (solved + id).joinToString(",")).apply()
        return true
    }

    /** Mystery elements the player has named correctly. */
    var elementsIdentified: Int
        get() = prefs.getInt("elements_identified_v1", 0)
        set(value) { prefs.edit().putInt("elements_identified_v1", value).apply() }

    /** Ids of reactions the player has completed at least once. */
    fun reactionsSeen(): Set<String> = prefs.getString("reactions_v1", null)?.split(',')?.filter(String::isNotEmpty)?.toSet().orEmpty()

    /** Returns true when [id] is a reaction the player had not seen before. */
    fun addReaction(id: String): Boolean {
        val seen = reactionsSeen()
        if (id in seen) return false
        prefs.edit().putString("reactions_v1", (seen + id).joinToString(",")).apply()
        return true
    }

    /** Substances found on Daily boards in the UTC week starting [weekStart]. */
    fun weeklyFinds(weekStart: LocalDate): Set<String> =
        prefs.getString("week_finds_v1_$weekStart", null)?.split(',')?.filter(String::isNotEmpty)?.toSet().orEmpty()

    fun addWeeklyFind(weekStart: LocalDate, id: String) {
        val finds = weeklyFinds(weekStart)
        if (id !in finds) prefs.edit().putString("week_finds_v1_$weekStart", (finds + id).joinToString(",")).apply()
    }

    /** Weeks whose goal was completed. */
    fun completedWeeks(): Int = prefs.all.keys
        .filter { it.startsWith("week_finds_v1_") }
        .mapNotNull { runCatching { LocalDate.parse(it.removePrefix("week_finds_v1_")) }.getOrNull() }
        .count { week -> WeeklyGoal.forWeek(week).isComplete(weeklyFinds(week)) }

    /** The day's twist introduction is shown once per board date. */
    fun twistIntroSeen(date: LocalDate): Boolean = prefs.getString("twist_intro_seen", null) == date.toString()

    fun markTwistIntroSeen(date: LocalDate) { prefs.edit().putString("twist_intro_seen", date.toString()).apply() }

    fun clearGame(mode: GameMode) { prefs.edit().remove("active_${mode.name}").apply() }

    /** Best Daily Board result per UTC board date; streaks are derived from these dates. */
    fun dailyHistory(): Map<LocalDate, DailyRecord> = DailyHistory.decode(prefs.getString("daily_history_v1", null))

    fun recordDaily(record: DailyRecord) {
        val history = dailyHistory()
        val updated = DailyHistory.merge(history, record)
        if (updated != history) prefs.edit().putString("daily_history_v1", DailyHistory.encode(updated)).apply()
    }

    fun scienceBestScore(): Int = prefs.getInt("science_uncovered_best", 0)

    fun recordScienceBest(score: Int) {
        if (score > scienceBestScore()) prefs.edit().putInt("science_uncovered_best", score).apply()
    }

    /** The stored run in [slot] whatever its date, or null. */
    fun peekScienceRun(slot: String = SCIENCE_DAILY): ScienceRunSnapshot? {
        val encoded = prefs.getString(slot, null)
        val restored = encoded?.split(';')?.takeIf { it.size == 13 }?.let { fields ->
            runCatching {
                ScienceRunSnapshot(
                    date = LocalDate.parse(fields[0]),
                    mysteryOffset = fields[1].toInt(),
                    totalScore = fields[2].toInt(),
                    lives = fields[3].toInt(),
                    solvedCount = fields[4].toInt(),
                    mysteryNumber = fields[5].toInt(),
                    visibleClues = fields[6].toInt(),
                    guessedLetters = fields[7].toSet(),
                    points = fields[8].toInt(),
                    wrongAnswers = fields[9].toInt(),
                    solved = fields[10].toBooleanStrict(),
                    revealed = fields[11].toBooleanStrict(),
                    runOver = fields[12].toBooleanStrict(),
                )
            }.getOrNull()
        }
        return restored
    }

    /** The run for [date] in [slot]; a run from another date is replaced by a fresh one. */
    fun scienceRun(date: LocalDate, slot: String = SCIENCE_DAILY): ScienceRunSnapshot {
        val restored = peekScienceRun(slot)
        if (restored?.date == date) return restored
        return ScienceRunSnapshot(date).also { saveScienceRun(it, slot) }
    }

    /** Daily runs feed the Science best and history; Friend challenge runs ([SCIENCE_CHALLENGE]) do not. */
    fun saveScienceRun(run: ScienceRunSnapshot, slot: String = SCIENCE_DAILY) {
        val encoded = listOf(
            run.date,
            run.mysteryOffset,
            run.totalScore,
            run.lives,
            run.solvedCount,
            run.mysteryNumber,
            run.visibleClues,
            run.guessedLetters.sorted().joinToString(""),
            run.points,
            run.wrongAnswers,
            run.solved,
            run.revealed,
            run.runOver,
        ).joinToString(";")
        prefs.edit().putString(slot, encoded).apply()
        if (run.runOver && slot == SCIENCE_DAILY) recordScienceLeaderboard(run)
    }

    fun scienceLeaderboard(): List<ScienceLeaderboardEntry> = prefs.getString("science_leaderboard_v1", null)
        .orEmpty()
        .lineSequence()
        .filter(String::isNotBlank)
        .mapNotNull { row ->
            val fields = row.split(',')
            if (fields.size != 4) return@mapNotNull null
            runCatching {
                ScienceLeaderboardEntry(
                    date = LocalDate.parse(fields[0]),
                    score = fields[1].toInt(),
                    mysteriesSolved = fields[2].toInt(),
                    completedAt = fields[3].toLong(),
                )
            }.getOrNull()
        }
        .sortedWith(compareByDescending<ScienceLeaderboardEntry> { it.score }.thenByDescending { it.mysteriesSolved })
        .toList()

    private fun recordScienceLeaderboard(run: ScienceRunSnapshot) {
        val byDate = scienceLeaderboard().associateBy { it.date }.toMutableMap()
        val previous = byDate[run.date]
        if (previous == null || run.totalScore > previous.score) {
            byDate[run.date] = ScienceLeaderboardEntry(
                date = run.date,
                score = run.totalScore,
                mysteriesSolved = run.solvedCount,
                completedAt = System.currentTimeMillis(),
            )
            val encoded = byDate.values.sortedByDescending { it.date }.take(100).joinToString("\n") {
                "${it.date},${it.score},${it.mysteriesSolved},${it.completedAt}"
            }
            prefs.edit().putString("science_leaderboard_v1", encoded).apply()
        }
    }

    fun elementGuesses(): Map<LocalDate, ElementGuess> = prefs.getString("element_guesses_v1", null).orEmpty()
        .lineSequence()
        .filter(String::isNotBlank)
        .mapNotNull { row ->
            val fields = row.split(',')
            if (fields.size != 3) return@mapNotNull null
            runCatching { ElementGuess(LocalDate.parse(fields[0]), fields[1], fields[2].toBooleanStrict()) }.getOrNull()
        }
        .associateBy { it.date }

    fun recordElementGuess(guess: ElementGuess) {
        val existing = elementGuesses()
        if (guess.date in existing) return
        val encoded = (existing.values + guess).sortedBy { it.date }
            .joinToString("\n") { "${it.date},${it.symbol},${it.correct}" }
        prefs.edit().putString("element_guesses_v1", encoded).apply()
    }

    /** The friend challenge being played (its code), or null. */
    var activeChallenge: ChallengeCode?
        get() = ChallengeCode.parse(prefs.getString("challenge_code", null))
        set(value) {
            prefs.edit().apply {
                if (value == null) remove("challenge_code") else putString("challenge_code", value.code)
                putInt("challenge_attempts", 0)
            }.apply()
        }

    /** The UTC date of the board the Friend challenge game plays; kept after a challenge is beaten so Play again works. */
    var challengeBoardDate: LocalDate?
        get() = prefs.getString("challenge_board_date", null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        set(value) { prefs.edit().putString("challenge_board_date", value?.toString()).apply() }

    /** UTC date of the mysteries the Science Friend challenge run plays. */
    var challengeScienceDate: LocalDate?
        get() = prefs.getString("challenge_science_date", null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        set(value) { prefs.edit().putString("challenge_science_date", value?.toString()).apply() }

    /** Play time of the run in [slot] for [date]; time stored for another date reads as 0. */
    fun scienceTime(slot: String, date: LocalDate): Long {
        val parts = prefs.getString("${slot}_time", null)?.split(',') ?: return 0L
        return if (parts.size == 2 && parts[0] == date.toString()) parts[1].toLongOrNull() ?: 0L else 0L
    }

    fun setScienceTime(slot: String, date: LocalDate, millis: Long) {
        prefs.edit().putString("${slot}_time", "$date,$millis").apply()
    }

    /** Counts one more finished attempt at the active challenge and returns the new total. */
    fun recordChallengeAttempt(): Int {
        val attempts = prefs.getInt("challenge_attempts", 0) + 1
        prefs.edit().putInt("challenge_attempts", attempts).apply()
        return attempts
    }

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound", true)
        set(value) { prefs.edit().putBoolean("sound", value).apply() }
    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration", true)
        set(value) { prefs.edit().putBoolean("vibration", value).apply() }
    /** Whether Mendeleev's first-launch intro has been watched or skipped. */
    var introSeen: Boolean
        get() = prefs.getBoolean("intro_seen_v1", false)
        set(value) { prefs.edit().putBoolean("intro_seen_v1", value).apply() }
    var reducedMotion: Boolean
        get() = prefs.getBoolean("reduced_motion", false)
        set(value) { prefs.edit().putBoolean("reduced_motion", value).apply() }
    var dailyReminderEnabled: Boolean
        get() = prefs.getBoolean("daily_reminder", false)
        set(value) { prefs.edit().putBoolean("daily_reminder", value).apply() }
    var languageTag: String
        get() = prefs.getString("language_tag", "system") ?: "system"
        set(value) { prefs.edit().putString("language_tag", value).apply() }

    var playerNickname: String?
        get() = prefs.getString("player_nickname", null)
        set(value) { prefs.edit().putString("player_nickname", value).apply() }
}
