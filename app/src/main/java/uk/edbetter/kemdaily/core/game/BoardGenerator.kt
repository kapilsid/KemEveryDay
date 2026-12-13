package uk.edbetter.kemdaily.core.game

import uk.edbetter.kemdaily.core.chemistry.Composition
import uk.edbetter.kemdaily.core.chemistry.MAX_SELECTION_ATOMS
import uk.edbetter.kemdaily.core.chemistry.SubstanceCatalog

object AtomConfig {
    val weights = linkedMapOf(
        "H" to 6, "O" to 5, "C" to 3, "N" to 2,
        "Na" to 1, "Cl" to 1, "K" to 1, "S" to 1,
        "Ca" to 1, "Mg" to 1, "Li" to 1, "F" to 1,
    )
    val caps = mapOf(
        "H" to 10, "O" to 7, "C" to 7, "N" to 4,
        "Na" to 2, "Cl" to 2, "K" to 2, "S" to 2,
        "Ca" to 2, "Mg" to 2, "Li" to 2, "F" to 2,
    )
    val rarity = mapOf(
        "H" to 0, "O" to 0, "C" to 5, "N" to 5, "Cl" to 10, "S" to 10,
        "Na" to 15, "K" to 15, "Ca" to 15, "Mg" to 15, "F" to 15, "Li" to 20,
    )
}

class BoardGenerator(
    private val random: DeterministicRandom,
    private val weights: Map<String, Int> = AtomConfig.weights,
    private val caps: Map<String, Int> = AtomConfig.caps,
) {
    private var nextId = 1L

    fun create(): List<AtomTile> {
        repeat(100) {
            val board = fill(BOARD_CELLS, mutableMapOf())
            if (PathFinder.firstKnownPath(board) != null) return board
        }
        return constructWith(Composition.fromSymbols(listOf("H", "H")))
    }

    fun refill(board: List<AtomTile?>): List<AtomTile> {
        require(board.size == BOARD_CELLS)
        val counts = board.filterNotNull().groupingBy { it.symbol }.eachCount().toMutableMap()
        return board.map { tile -> tile ?: AtomTile(nextId++, choose(counts)) }
    }

    fun shuffled(board: List<AtomTile>): List<AtomTile> {
        repeat(80) {
            val copy = board.toMutableList()
            for (index in copy.lastIndex downTo 1) {
                val other = random.nextInt(index + 1)
                val swap = copy[index]
                copy[index] = copy[other]
                copy[other] = swap
            }
            if (PathFinder.firstKnownPath(copy) != null) return copy
        }
        return create()
    }

    /**
     * A themed starting board: today's featured molecule and reaction pair are guaranteed to be
     * findable, then the day's special tiles are placed. [placement] is a separate random stream,
     * so the twists are the same for everyone playing this seed.
     */
    fun createThemed(plan: DailyPlan, placement: DeterministicRandom): List<AtomTile> {
        val board = create().toMutableList()
        val reserved = mutableSetOf<Int>()
        // Placing one molecule can overwrite another that was there by chance, so check again.
        repeat(plan.targets.size) {
            for (target in plan.targets) {
                if (PathFinder.find(board, target.composition) != null) continue
                val path = randomPath(target.composition.atomCount, reserved, placement) ?: continue
                val symbols = target.composition.atoms.flatMap { (symbol, count) -> List(count) { symbol } }.shuffled(placement)
                path.forEachIndexed { offset, index -> board[index] = board[index].copy(symbol = symbols[offset]) }
                reserved += path
            }
        }
        placeSpecials(board, plan, placement, reserved)
        return board
    }

    private fun placeSpecials(board: MutableList<AtomTile>, plan: DailyPlan, placement: DeterministicRandom, reserved: Set<Int>) {
        // Twists go on free cells first, so they rarely sit on the molecules placed for today.
        val free = (0 until BOARD_CELLS).filterNot { it in reserved }.shuffled(placement)
        val order = (free + reserved.toList().shuffled(placement)).toMutableList()
        val specials = TileSpecial.entries.flatMap { special -> List(plan.specials[special] ?: 0) { special } }
        for (special in specials) {
            if (special == TileSpecial.LOCKED) {
                placeLock(board, plan, placement, order)
            } else if (special == TileSpecial.CATALYST) {
                placeBlocker(board, plan, order, CATALYST_SYMBOL, special)
            } else if (special == TileSpecial.NOBLE) {
                placeBlocker(board, plan, order, if (placement.nextInt(2) == 0) "Ne" else "Ar", special)
            } else {
                val index = order.removeFirstOrNull() ?: return
                board[index] = board[index].copy(special = special)
            }
        }
    }

    /** Replaces an atom with a catalyst or noble gas where today's molecules can still be made. */
    private fun placeBlocker(board: MutableList<AtomTile>, plan: DailyPlan, order: MutableList<Int>, symbol: String, special: TileSpecial) {
        for (index in order.toList()) {
            val original = board[index]
            board[index] = original.copy(symbol = symbol, special = special)
            val locksOpenable = board.filter { it.isLocked }.all { lock ->
                SubstanceCatalog.byId(lock.unlockBy.orEmpty())?.let { PathFinder.find(board, it.composition) != null } == true
            }
            if (locksOpenable && plan.targets.all { PathFinder.find(board, it.composition) != null } && PathFinder.firstKnownPath(board) != null) {
                order.remove(index)
                return
            }
            board[index] = original
        }
    }

    /** Locks a tile whose unlock substance can be found without it; skipped when no cell qualifies. */
    private fun placeLock(board: MutableList<AtomTile>, plan: DailyPlan, placement: DeterministicRandom, order: MutableList<Int>) {
        val candidates = LOCK_KEYS.shuffled(placement)
        for (index in order.toList()) {
            val original = board[index]
            board[index] = original.copy(special = TileSpecial.LOCKED)
            val targetsStillFindable = plan.targets.all { PathFinder.find(board, it.composition) != null }
            val unlock = candidates.firstOrNull { id ->
                SubstanceCatalog.byId(id)?.let { PathFinder.find(board, it.composition) != null } == true
            }
            if (targetsStillFindable && unlock != null) {
                board[index] = board[index].copy(unlockBy = unlock)
                order.remove(index)
                return
            }
            board[index] = original
        }
    }

    /** A random chain of neighbouring cells avoiding [reserved], or null if none fits. */
    private fun randomPath(length: Int, reserved: Set<Int>, placement: DeterministicRandom): List<Int>? {
        var budget = 4_000
        fun extend(path: MutableList<Cell>): Boolean {
            if (path.size == length) return true
            if (--budget <= 0) return false
            val last = path.last()
            val next = (0 until BOARD_CELLS).map(Cell::fromIndex)
                .filter { it.adjacentTo(last) && it !in path && it.index !in reserved }
                .shuffled(placement)
            for (cell in next) {
                path += cell
                if (extend(path)) return true
                path.removeAt(path.lastIndex)
            }
            return false
        }
        for (start in (0 until BOARD_CELLS).filterNot { it in reserved }.shuffled(placement)) {
            val path = mutableListOf(Cell.fromIndex(start))
            if (extend(path)) return path.map { it.index }
            if (budget <= 0) return null
        }
        return null
    }

    private fun constructWith(composition: Composition): List<AtomTile> {
        val symbols = composition.atoms.flatMap { (symbol, count) -> List(count) { symbol } }
        val counts = symbols.groupingBy { it }.eachCount().toMutableMap()
        val rest = fill(BOARD_CELLS - symbols.size, counts)
        return (symbols.map { AtomTile(nextId++, it) } + rest)
    }

    private fun fill(amount: Int, counts: MutableMap<String, Int>): List<AtomTile> =
        List(amount) { AtomTile(nextId++, choose(counts)) }

    private fun choose(counts: MutableMap<String, Int>): String {
        val eligible = weights.filterKeys { symbol ->
            (counts[symbol] ?: 0) < caps.getValue(symbol)
        }
        val total = eligible.values.sum()
        var roll = random.nextInt(total)
        val symbol = eligible.entries.first { (_, weight) ->
            roll -= weight
            roll < 0
        }.key
        counts[symbol] = (counts[symbol] ?: 0) + 1
        return symbol
    }
}

/** Common substances a locked tile can ask for. */
private val LOCK_KEYS = listOf(
    "water", "carbon_dioxide", "methane", "ammonia", "hydrogen_chloride", "sodium_chloride",
    "hydrogen", "oxygen", "carbon_monoxide", "magnesium_oxide", "calcium_oxide", "nitrogen",
)

/** Locked tiles cannot be used until opened, so they are never part of a path. */
object PathFinder {
    fun firstKnownPath(board: List<AtomTile>, excludedIds: Set<String> = emptySet()): List<Cell>? {
        val targets = SubstanceCatalog.all
            .filter { it.id !in excludedIds && it.isPlayable && it.composition.atomCount <= MAX_SELECTION_ATOMS }
            .sortedBy { it.composition.atomCount }
        for (target in targets) find(board, target.composition)?.let { return it }
        return null
    }

    fun find(board: List<AtomTile>, target: Composition): List<Cell>? {
        if (target.atomCount > board.size) return null
        for (start in board.indices) {
            val counts = target.atoms.toMutableMap()
            if (board[start].blocksPaths) continue
            val symbol = board[start].symbol
            if ((counts[symbol] ?: 0) == 0) continue
            counts[symbol] = counts.getValue(symbol) - 1
            val path = mutableListOf(Cell.fromIndex(start))
            if (search(board, path, counts, target.atomCount)) return path
        }
        return null
    }

    private fun search(
        board: List<AtomTile>,
        path: MutableList<Cell>,
        remaining: MutableMap<String, Int>,
        length: Int,
    ): Boolean {
        if (path.size == length) return remaining.values.all { it == 0 }
        val last = path.last()
        for (row in (last.row - 1)..(last.row + 1)) for (column in (last.column - 1)..(last.column + 1)) {
            if (row !in 0 until BOARD_SIZE || column !in 0 until BOARD_SIZE) continue
            val cell = Cell(row, column)
            if (cell in path || board[cell.index].blocksPaths) continue
            val symbol = board[cell.index].symbol
            if ((remaining[symbol] ?: 0) <= 0) continue
            path += cell
            remaining[symbol] = remaining.getValue(symbol) - 1
            if (search(board, path, remaining, length)) return true
            remaining[symbol] = remaining.getValue(symbol) + 1
            path.removeAt(path.lastIndex)
        }
        return false
    }
}
