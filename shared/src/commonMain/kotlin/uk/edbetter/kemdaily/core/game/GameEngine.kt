package uk.edbetter.kemdaily.core.game

import kotlin.math.roundToInt
import uk.edbetter.kemdaily.core.chemistry.Composition
import uk.edbetter.kemdaily.core.chemistry.MAX_SELECTION_ATOMS
import uk.edbetter.kemdaily.core.chemistry.Recognition
import uk.edbetter.kemdaily.core.chemistry.Substance
import uk.edbetter.kemdaily.core.chemistry.SubstanceCatalog

/**
 * [plan] null plays the classic board exactly as before (past Daily dates and their challenges).
 * With a plan, the board uses the day's atom mix, featured molecule, reaction pair and special tiles.
 */
class GameEngine(seed: Long, mode: GameMode = GameMode.STANDARD, private val plan: DailyPlan? = null) {
    private val generator = if (plan == null) BoardGenerator(DeterministicRandom(seed))
    else BoardGenerator(DeterministicRandom(seed), plan.theme.weights, plan.theme.caps)
    var state: GameState = GameState(
        mode = mode,
        seed = seed,
        board = if (plan == null) generator.create() else generator.createThemed(plan, DailyPlans.placementRandom(seed)),
        plan = plan,
    )
        private set

    fun restore(saved: GameState): GameState {
        require(saved.seed == state.seed && saved.mode == state.mode)
        state = saved.copy(plan = plan)
        return state
    }

    fun select(cell: Cell): GameState {
        if (state.phase != GamePhase.PLAYING && state.phase != GamePhase.MISSION_COMPLETE) return state
        val current = state.selection
        val tile = state.board[cell.index]
        // A mystery tile must be identified before it can be used: the UI asks for its element.
        if (tile.isHiddenMystery) {
            state = state.copy(pendingMystery = cell, message = null)
            return state
        }
        if (tile.isNoble) {
            state = state.copy(message = NOBLE_PREFIX + tile.symbol)
            return state
        }
        if (tile.isLocked && cell !in current) {
            val needed = tile.unlockBy?.let(SubstanceCatalog::byId)?.formula ?: "?"
            state = state.copy(message = LOCKED_PREFIX + needed)
            return state
        }
        state = when {
            current.isEmpty() -> state.copy(selection = listOf(cell), message = null, hintedCells = emptySet())
            cell in current -> state.copy(
                selection = current.take(current.indexOf(cell)),
                message = null,
                hintedCells = emptySet(),
            )
            !cell.adjacentTo(current.last()) -> state.copy(message = "Choose a neighbouring tile")
            !tile.isCatalyst && state.selectedAtoms.size >= MAX_SELECTION_ATOMS ->
                state.copy(message = "A discovery can use up to $MAX_SELECTION_ATOMS atoms")
            else -> state.copy(selection = current + cell, message = null, hintedCells = emptySet())
        }
        return state
    }

    /** The player names the mystery element: it is revealed either way; returns whether they were right. */
    fun answerMystery(symbol: String): Boolean {
        val cell = state.pendingMystery ?: return false
        val correct = state.board[cell.index].symbol == symbol
        state = state.copy(board = reveal(state.board, listOf(cell)), pendingMystery = null)
        return correct
    }

    private fun reveal(board: List<AtomTile>, cells: Collection<Cell>): List<AtomTile> = board.mapIndexed { index, tile ->
        if (tile.isHiddenMystery && cells.any { it.index == index }) tile.copy(revealed = true) else tile
    }

    fun clear(): GameState {
        state = state.copy(selection = emptyList(), message = null, hintedCells = emptySet())
        return state
    }

    fun hint(): GameState {
        val path = PathFinder.firstKnownPath(state.board, state.uniqueDiscoveries)
            ?: PathFinder.firstKnownPath(state.board)
        state = when {
            // Nothing to point at: keep the hint and send the player to Shuffle.
            path == null -> state.copy(message = "No molecules here — try Shuffle")
            state.hintsLeft == 0 -> state.copy(message = "No hints left on this board")
            else -> state.copy(
                board = reveal(state.board, path),
                hintedCells = path.toSet(),
                hintsUsed = state.hintsUsed + 1,
                message = "A possible discovery is glowing",
            )
        }
        return state
    }

    fun shuffle(): GameState {
        val stuck = PathFinder.firstKnownPath(state.board) == null
        state = when {
            stuck -> reshuffle()
            state.shufflesLeft > 0 -> reshuffle().copy(shufflesUsed = state.shufflesUsed + 1)
            // After the free shuffle, more shuffles cost a move. The last move is kept for a discovery.
            state.movesRemaining > 1 -> reshuffle().copy(
                movesRemaining = state.movesRemaining - 1,
                message = "Board shuffled for 1 move",
            )
            else -> state.copy(message = "Not enough moves left to shuffle")
        }
        return state
    }

    private fun reshuffle(): GameState = state.copy(
        board = generator.shuffled(state.board),
        selection = emptyList(),
        hintedCells = emptySet(),
        message = "Board shuffled",
    )

    fun continueAfterMission(): GameState {
        if (state.phase == GamePhase.MISSION_COMPLETE) {
            state = state.copy(
                phase = if (state.movesRemaining > 0) GamePhase.PLAYING else GamePhase.FINISHED,
                message = null,
                lastDiscovery = null,
            )
        }
        return state
    }

    fun dismissDiscovery(): GameState {
        state = state.copy(lastDiscovery = null, message = null)
        return state
    }

    /** Adds play time while the board is in play; dialogs and finished games do not count. */
    fun tick(millis: Long): GameState {
        if (millis > 0 && state.phase == GamePhase.PLAYING) state = state.copy(elapsedMillis = state.elapsedMillis + millis)
        return state
    }

    fun finish(): GameState {
        state = state.copy(phase = GamePhase.FINISHED, selection = emptyList())
        return state
    }

    fun submit(): SubmitResult {
        if (state.movesRemaining <= 0 || state.phase == GamePhase.FINISHED) {
            state = state.copy(phase = GamePhase.FINISHED, message = "No moves remaining")
            return SubmitResult.TooShort(state)
        }
        if (state.selectedAtoms.size < 2) {
            state = state.copy(message = "Connect at least two atoms")
            return SubmitResult.TooShort(state)
        }
        val symbols = state.selectedAtoms.map { state.board[it.index].symbol }
        val composition = Composition.fromSymbols(symbols)
        return when (val recognition = SubstanceCatalog.recognize(composition)) {
            is Recognition.NotYetRecognized -> {
                state = state.copy(
                    selection = emptyList(), consecutiveUnique = 0,
                    // One atom away from a real substance: teach the bonding rule instead of just saying no.
                    message = ValencyCoach.advise(composition)?.let { "$COACH_PREFIX${composition.formula}|${it.suggestion.id}" }
                        ?: "${composition.formula} is not yet recognised — saved for review",
                    failedTries = state.failedTries + 1,
                )
                // Stuck players get a free hint that does not use the board's paid hint.
                if (state.failedTries >= FREE_HINT_AFTER) {
                    val path = PathFinder.firstKnownPath(state.board, state.uniqueDiscoveries) ?: PathFinder.firstKnownPath(state.board)
                    if (path != null) {
                        state = state.copy(board = reveal(state.board, path), hintedCells = path.toSet(), failedTries = 0, message = MSG_FREE_HINT)
                    }
                }
                SubmitResult.PendingReview(state, composition.key, composition.formula)
            }
            is Recognition.Recognized -> accept(recognition.substance)
            is Recognition.Ambiguous -> accept(recognition.substances.first())
        }
    }

    private fun accept(substance: Substance): SubmitResult.Accepted {
        val first = substance.id !in state.uniqueDiscoveries
        val selectedTiles = state.selection.map { state.board[it.index] }
        val atoms = state.selectedAtoms
        val key = substance.composition.key
        val plan = state.plan
        val golden = first && selectedTiles.any { it.special == TileSpecial.GOLDEN }
        val featured = if (first && plan != null && plan.featured.composition.key == key && !state.featuredFound) FEATURED_BONUS else 0
        val reaction = plan?.reaction?.takeIf { pair ->
            first && key in pair.keys && !state.reactionComplete && (state.foundKeys + key).containsAll(pair.keys)
        }
        val bursts = mutableListOf<BurstEffect>()
        var sequence = (state.bursts.maxOfOrNull { it.sequence } ?: 0)
        bursts += BurstEffect(++sequence, BurstEffect.Kind.DISCOVERY, atoms.map { it.index to state.board[it.index].symbol })
        // Noble gases next to the used atoms drift away: they never bonded with anything.
        val drifting = (0 until BOARD_CELLS).map(Cell::fromIndex).filter { cell ->
            state.board[cell.index].isNoble && atoms.any { it.adjacentTo(cell) }
        }
        if (drifting.isNotEmpty()) bursts += BurstEffect(++sequence, BurstEffect.Kind.DRIFT, drifting.map { it.index to state.board[it.index].symbol })
        // A catalyst is not used up: only the atoms (and drifting noble gases) leave the board.
        var board = applyGravity(state.board, atoms + drifting, generator)
        // A chain reaction tile: lone hydrogen atoms next to each other pair up into H₂, in waves.
        var chainPairs = 0
        if (selectedTiles.any { it.special == TileSpecial.CHAIN }) {
            repeat(3) {
                val pairs = hydrogenPairs(board, CHAIN_MAX_PAIRS - chainPairs)
                if (pairs.isEmpty()) return@repeat
                bursts += BurstEffect(++sequence, BurstEffect.Kind.CHAIN, pairs.flatMap { listOf(it.first.index to "H", it.second.index to "H") })
                board = applyGravity(board, pairs.flatMap { listOf(it.first, it.second) }, generator)
                chainPairs += pairs.size
            }
        }
        // A reaction that makes a solid: the precipitate settles through the column of the last discovery.
        val precipitated = reaction?.precipitate == true
        if (precipitated) {
            val column = atoms.groupingBy { it.column }.eachCount().maxBy { it.value }.key
            val settling = (0 until BOARD_SIZE).map { Cell(it, column) }.filter { board[it.index].special == null }
            bursts += BurstEffect(++sequence, BurstEffect.Kind.PRECIPITATE, settling.map { it.index to board[it.index].symbol })
            board = applyGravity(board, settling, generator)
        }
        val breakdown = score(substance, first, state.consecutiveUnique, golden, featured, if (reaction != null) REACTION_BONUS else 0)
            .let { it.copy(awarded = it.awarded + chainPairs * CHAIN_PAIR_BONUS, chain = chainPairs * CHAIN_PAIR_BONUS) }
        // Discovering a lock's substance (first time or repeat) opens it.
        var unlocked = 0
        board = board.map { tile ->
            val needed = tile.unlockBy?.let(SubstanceCatalog::byId)?.composition?.key
            if (tile.isLocked && needed == key) { unlocked++; tile.copy(special = null, unlockBy = null) } else tile
        }
        if (PathFinder.firstKnownPath(board) == null) board = generator.shuffled(board)
        val unique = if (first) state.uniqueDiscoveries + substance.id else state.uniqueDiscoveries
        // A catalyst lights up a molecule on the new board, without using the player's hint.
        val catalysed = selectedTiles.any { it.special == TileSpecial.CATALYST }
        val glow = if (catalysed) {
            (PathFinder.firstKnownPath(board, unique) ?: PathFinder.firstKnownPath(board)).orEmpty()
        } else emptyList()
        if (glow.isNotEmpty()) board = reveal(board, glow)
        val moves = state.movesRemaining - 1
        val achieved = state.missionAchieved || unique.size >= state.missionTarget
        val phase = when {
            achieved && !state.missionAchieved -> GamePhase.MISSION_COMPLETE
            moves == 0 -> GamePhase.FINISHED
            else -> state.phase
        }
        val discovery = DiscoveryResult(substance, first, breakdown, reaction, glow.isNotEmpty(), unlocked, chainPairs, precipitated)
        state = state.copy(
            board = board,
            selection = emptyList(),
            hintedCells = glow.toSet(),
            movesRemaining = moves,
            score = state.score + breakdown.awarded,
            uniqueDiscoveries = unique,
            discoveryHistory = state.discoveryHistory + substance.id,
            consecutiveUnique = if (first) state.consecutiveUnique + 1 else 0,
            failedTries = 0,
            missionAchieved = achieved,
            phase = phase,
            lastDiscovery = discovery,
            bursts = bursts,
            message = when {
                chainPairs > 0 -> CHAIN_PREFIX + chainPairs
                glow.isNotEmpty() -> MSG_CATALYST
                unlocked > 0 -> MSG_UNLOCKED
                first -> "New discovery!"
                else -> "Repeat discovery · 25% score"
            },
        )
        return SubmitResult.Accepted(state, discovery)
    }

    /** Disjoint pairs of neighbouring plain hydrogen tiles, at most [limit]. */
    private fun hydrogenPairs(board: List<AtomTile>, limit: Int): List<Pair<Cell, Cell>> {
        val used = mutableSetOf<Cell>()
        val pairs = mutableListOf<Pair<Cell, Cell>>()
        val cells = (0 until BOARD_CELLS).map(Cell::fromIndex).filter { board[it.index].symbol == "H" && board[it.index].special == null }
        for (a in cells) {
            if (pairs.size >= limit) break
            if (a in used) continue
            val b = cells.firstOrNull { it !in used && it != a && it.adjacentTo(a) } ?: continue
            used += a; used += b; pairs += a to b
        }
        return pairs
    }

    /**
     * Burns the best fuel found on this board with oxygen tiles from the board: the oxygen burns
     * away, new atoms fall in, and the player earns [COMBUSTION_BONUS]. Once per board, and free.
     */
    fun burn(): GameState {
        val fuel = state.burnableFuel ?: return state
        val oxygen = (0 until BOARD_CELLS).map(Cell::fromIndex)
            .filter { state.board[it.index].symbol == "O" && state.board[it.index].special == null }
            .take(fuel.oxygenAtoms)
        var board = applyGravity(state.board, oxygen, generator)
        if (PathFinder.firstKnownPath(board) == null) board = generator.shuffled(board)
        val sequence = (state.bursts.maxOfOrNull { it.sequence } ?: 0) + 1
        state = state.copy(
            board = board,
            selection = emptyList(),
            hintedCells = emptySet(),
            score = state.score + COMBUSTION_BONUS,
            burnUsed = true,
            bursts = listOf(BurstEffect(sequence, BurstEffect.Kind.FIRE, oxygen.map { it.index to "O" })),
            lastBurn = BurnResult(fuel, oxygen.size),
            message = null,
        )
        return state
    }

    fun dismissBurn(): GameState {
        state = state.copy(lastBurn = null)
        return state
    }

    companion object {
        /** "noble:Ne": the player tapped a noble gas. */
        const val NOBLE_PREFIX = "noble:"
        /** "chain:3": a chain reaction formed this many H₂ molecules. */
        const val CHAIN_PREFIX = "chain:"
        const val LOCKED_PREFIX = "Locked until you discover "
        const val MSG_CATALYST = "Catalyst! A new molecule is glowing"
        const val MSG_UNLOCKED = "A locked atom opened!"
        const val MSG_FREE_HINT = "Stuck? Here is a free hint"
        /** "coach:CH5|methane": the formula tried and the real substance one atom away. */
        const val COACH_PREFIX = "coach:"

        /** What submitting the current selection as [substance] would score, including today's bonuses. */
        fun preview(state: GameState, substance: Substance): ScoreBreakdown {
            val first = substance.id !in state.uniqueDiscoveries
            val key = substance.composition.key
            val plan = state.plan
            val golden = first && state.selection.any { state.board[it.index].special == TileSpecial.GOLDEN }
            val featured = if (first && plan != null && plan.featured.composition.key == key && !state.featuredFound) FEATURED_BONUS else 0
            val reaction = plan?.reaction?.let { pair ->
                first && key in pair.keys && !state.reactionComplete && (state.foundKeys + key).containsAll(pair.keys)
            } == true
            return score(substance, first, state.consecutiveUnique, golden, featured, if (reaction) REACTION_BONUS else 0)
        }

        fun score(
            substance: Substance,
            first: Boolean,
            previousStreak: Int,
            golden: Boolean = false,
            featuredBonus: Int = 0,
            reactionBonus: Int = 0,
        ): ScoreBreakdown {
            val composition = substance.composition
            val rarity = composition.atoms.keys.sumOf { AtomConfig.rarity[it] ?: 0 }.coerceAtMost(40)
            val base = 5 + 5 * composition.atomCount + 5 * composition.elementCount + rarity
            val streak = if (first) (5 * previousStreak).coerceAtMost(15) else 0
            val discovery = if (first) base + streak else (base * .25f).roundToInt().coerceAtLeast(2)
            // Golden doubles only a first discovery; bonuses are added afterwards and are never doubled.
            val doubled = first && golden
            val awarded = (if (doubled) discovery * 2 else discovery) + featuredBonus + reactionBonus
            return ScoreBreakdown(
                composition.atomCount, composition.elementCount, rarity, streak, if (first) 1f else .25f, awarded,
                golden = doubled, featured = featuredBonus, reaction = reactionBonus,
            )
        }

        fun applyGravity(
            board: List<AtomTile>,
            selected: List<Cell>,
            generator: BoardGenerator,
        ): List<AtomTile> {
            val removed = selected.map { it.index }.toSet()
            val result = MutableList<AtomTile?>(BOARD_CELLS) { null }
            for (column in 0 until BOARD_SIZE) {
                val survivors = (BOARD_SIZE - 1 downTo 0)
                    .map { row -> row * BOARD_SIZE + column }
                    .filterNot { it in removed }
                    .map { board[it] }
                survivors.forEachIndexed { offset, tile ->
                    val row = BOARD_SIZE - 1 - offset
                    result[row * BOARD_SIZE + column] = tile
                }
            }
            return generator.refill(result)
        }
    }
}
