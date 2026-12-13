package uk.edbetter.kemdaily.core.game

import uk.edbetter.kemdaily.core.chemistry.MAX_SELECTION_ATOMS
import uk.edbetter.kemdaily.core.chemistry.Substance
import uk.edbetter.kemdaily.core.chemistry.SubstanceCatalog

const val BOARD_SIZE = 5
const val BOARD_CELLS = BOARD_SIZE * BOARD_SIZE
const val STARTING_MOVES = 20
const val MISSION_TARGET = 10
/** Paid help per board; a board with no possible molecule is always reshuffled for free. */
const val MAX_SHUFFLES = 1
const val MAX_HINTS = 1
/** The metal shown on a catalyst tile. Platinum catalyses many real reactions, from car exhausts to fuel cells. */
const val CATALYST_SYMBOL = "Pt"
/** Players who are stuck get a free glowing hint after this many unrecognised tries in a row. */
const val FREE_HINT_AFTER = 3

data class Cell(val row: Int, val column: Int) {
    init { require(row in 0 until BOARD_SIZE && column in 0 until BOARD_SIZE) }
    val index: Int get() = row * BOARD_SIZE + column
    fun adjacentTo(other: Cell): Boolean =
        this != other && kotlin.math.abs(row - other.row) <= 1 && kotlin.math.abs(column - other.column) <= 1
    companion object { fun fromIndex(index: Int) = Cell(index / BOARD_SIZE, index % BOARD_SIZE) }
}

data class AtomTile(
    val id: Long,
    val symbol: String,
    val special: TileSpecial? = null,
    /** A mystery tile shows "?" until the player selects it (or a hint or catalyst points at it). */
    val revealed: Boolean = false,
    /** For a locked tile: the substance whose discovery opens it. */
    val unlockBy: String? = null,
) {
    val isLocked: Boolean get() = special == TileSpecial.LOCKED
    /** A platinum catalyst: molecules can link through it, but it is not part of them and is never used up. */
    val isCatalyst: Boolean get() = special == TileSpecial.CATALYST
    /** A noble gas: it never bonds, and drifts away when a neighbouring atom is used. */
    val isNoble: Boolean get() = special == TileSpecial.NOBLE
    /** Hints and the stuck-board check never route through locked tiles, catalysts or noble gases. */
    val blocksPaths: Boolean get() = isLocked || isCatalyst || isNoble
    val isHiddenMystery: Boolean get() = special == TileSpecial.MYSTERY && !revealed
}

data class ScoreBreakdown(
    val atoms: Int,
    val elements: Int,
    val rarity: Int,
    val streak: Int,
    val repeatMultiplier: Float,
    val awarded: Int,
    /** A golden tile doubled this first discovery. */
    val golden: Boolean = false,
    /** Bonus for today's featured molecule. */
    val featured: Int = 0,
    /** Bonus for completing today's reaction pair. */
    val reaction: Int = 0,
    /** Bonus for H₂ formed by a chain reaction. */
    val chain: Int = 0,
)

data class DiscoveryResult(
    val substance: Substance,
    val isFirst: Boolean,
    val score: ScoreBreakdown,
    /** Set when this discovery completed today's reaction pair. */
    val completedReaction: Reaction? = null,
    /** A catalyst tile in this discovery lit up a new possible molecule. */
    val catalysed: Boolean = false,
    /** Locked tiles this discovery opened. */
    val unlocked: Int = 0,
    /** H₂ molecules formed by a chain reaction tile. */
    val chainPairs: Int = 0,
    /** A reaction made a solid that settled through a column. */
    val precipitated: Boolean = false,
)

/** Board cells to light up: tiles that burst, burned or settled, with their element for the colour. */
data class BurstEffect(val sequence: Int, val kind: Kind, val cells: List<Pair<Int, String>>) {
    enum class Kind { DISCOVERY, CHAIN, FIRE, PRECIPITATE, DRIFT }
}

/** A fuel burned in oxygen from the board. */
data class BurnResult(val fuel: Fuel, val oxygenUsed: Int)

enum class GamePhase { PLAYING, MISSION_COMPLETE, FINISHED }
/** CHALLENGE replays a past Daily board from a friend's challenge code; it never counts towards streaks. */
enum class GameMode { STANDARD, DAILY, CHALLENGE }

data class GameState(
    val mode: GameMode,
    val seed: Long,
    val board: List<AtomTile>,
    val selection: List<Cell> = emptyList(),
    val movesRemaining: Int = STARTING_MOVES,
    val score: Int = 0,
    val uniqueDiscoveries: Set<String> = emptySet(),
    val discoveryHistory: List<String> = emptyList(),
    val consecutiveUnique: Int = 0,
    val missionAchieved: Boolean = false,
    val phase: GamePhase = GamePhase.PLAYING,
    val lastDiscovery: DiscoveryResult? = null,
    val message: String? = null,
    val hintedCells: Set<Cell> = emptySet(),
    val shufflesUsed: Int = 0,
    val hintsUsed: Int = 0,
    /** Time spent playing (the board on screen, phase PLAYING); breaks ties in friend challenges. */
    val elapsedMillis: Long = 0,
    /** Today's theme and twists; null on a classic board. Derived from the date or seed, never saved. */
    val plan: DailyPlan? = null,
    /** Unrecognised tries in a row; after [FREE_HINT_AFTER] a free hint lights up. Not saved. */
    val failedTries: Int = 0,
    /** A mystery tile waiting for the player to name its element. Not saved. */
    val pendingMystery: Cell? = null,
    /** One fuel may be burned per board. */
    val burnUsed: Boolean = false,
    /** Effects for the board to animate; the sequence changes each time. Not saved. */
    val bursts: List<BurstEffect> = emptyList(),
    val lastBurn: BurnResult? = null,
) {
    /** Oxygen atoms on the board that a fire can use. */
    val freeOxygen: Int get() = board.count { it.symbol == "O" && it.special == null }

    /** The fuel the player can burn now: found on this board, with enough oxygen tiles. */
    val burnableFuel: Fuel?
        get() = if (burnUsed || phase != GamePhase.PLAYING) null
        else Fuels.all.firstOrNull { fuel -> fuel.substanceId in uniqueDiscoveries && freeOxygen >= fuel.oxygenAtoms }

    /** The selected atoms, without any catalyst the selection passes through. */
    val selectedAtoms: List<Cell> get() = selection.filterNot { board[it.index].isCatalyst }

    val missionTarget: Int get() = plan?.missionTarget ?: MISSION_TARGET

    /** Composition keys of everything found on this board. */
    val foundKeys: Set<String> get() = uniqueDiscoveries.mapNotNull { id -> SubstanceCatalog.byId(id)?.composition?.key }.toSet()

    val featuredFound: Boolean get() = plan?.featured?.composition?.key?.let { it in foundKeys } == true

    val reactionComplete: Boolean get() = plan?.reaction?.keys?.let { foundKeys.containsAll(it) } == true

    val shufflesLeft: Int get() = (MAX_SHUFFLES - shufflesUsed).coerceAtLeast(0)
    val hintsLeft: Int get() = (MAX_HINTS - hintsUsed).coerceAtLeast(0)

    init { require(board.size == BOARD_CELLS) }
}

sealed interface SubmitResult {
    data class Accepted(val state: GameState, val discovery: DiscoveryResult) : SubmitResult
    data class PendingReview(val state: GameState, val canonicalKey: String, val formula: String) : SubmitResult
    data class TooShort(val state: GameState) : SubmitResult
}
