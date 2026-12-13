package uk.edbetter.kemdaily.core.game

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import uk.edbetter.kemdaily.core.chemistry.Substance
import uk.edbetter.kemdaily.core.chemistry.SubstanceCatalog
import uk.edbetter.kemdaily.core.chemistry.SubstanceCategory

/**
 * One goal per UTC week (Monday to Sunday), counted across that week's Daily boards. The weekday
 * themes help: Acid Wednesday for an acids week, Base Thursday for a bases week, and so on.
 */
enum class WeeklyGoal(val target: Int) {
    ACIDS(5), BASES(4), SALTS(6), ORGANIC(8), OXIDES(6);

    fun matches(substance: Substance): Boolean {
        val name = substance.displayName.lowercase()
        return when (this) {
            // Hydrogen halides and friends are filed as molecules, but in water they are acids.
            ACIDS -> substance.category == SubstanceCategory.ACID || "acid" in name || substance.id in WATER_ACIDS
            BASES -> substance.category == SubstanceCategory.BASE || substance.id == "ammonia"
            SALTS -> substance.category == SubstanceCategory.SALT
            ORGANIC -> substance.category == SubstanceCategory.ORGANIC
            OXIDES -> substance.category == SubstanceCategory.OXIDE ||
                ("oxide" in name && "hydroxide" !in name && "peroxide" !in name)
        }
    }

    /** Distinct substances (by composition) among [foundIds] that count towards this goal. */
    fun progress(foundIds: Collection<String>): Int = foundIds
        .mapNotNull(SubstanceCatalog::byId)
        .filter(::matches)
        .distinctBy { it.composition.key }
        .size

    fun isComplete(foundIds: Collection<String>): Boolean = progress(foundIds) >= target

    companion object {
        /** Hydrochloric, hydrofluoric, hydrobromic, hydroiodic, hydrosulfuric and hydrocyanic acid. */
        private val WATER_ACIDS = setOf(
            "hydrogen_chloride", "hydrogen_fluoride", "hydrogen_bromide", "hydrogen_iodide", "hydrogen_sulfide", "hydrogen_cyanide",
        )

        fun weekStart(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        fun forWeek(date: LocalDate): WeeklyGoal {
            val weeks = weekStart(date).toEpochDay().let { Math.floorDiv(it, 7L) }
            return entries[Math.floorMod(weeks, entries.size.toLong()).toInt()]
        }
    }
}

/** Every substance the player can make on the board, one page per composition. */
object DiscoveryBook {
    val entries: List<Substance> by lazy {
        SubstanceCatalog.all.filter { it.isPlayable }.distinctBy { it.composition.key }
    }

    /** Book pages the player has filled, from the ids of everything they have ever discovered. */
    fun filledKeys(foundIds: Collection<String>): Set<String> =
        foundIds.mapNotNull { SubstanceCatalog.byId(it)?.composition?.key }.toSet()
}

/**
 * Science Quotient: how much chemistry the player has learned. It grows only with things that are
 * new to them (a new Discovery Book page, a reaction seen for the first time, a completed weekly
 * goal, a mystery element named correctly, a Science Uncovered mystery solved for the first time)
 * and never goes down. It is separate from game scores, so it never affects leaderboards.
 */
object ScienceQuotient {
    const val PER_PAGE = 10
    const val PER_REACTION = 25
    const val PER_WEEK = 50
    const val PER_ELEMENT = 5
    const val PER_MYSTERY = 10
    const val PER_CONNECTION = 25

    fun of(pages: Int, reactions: Int, weeks: Int, elements: Int = 0, mysteries: Int = 0, connections: Int = 0): Int =
        pages * PER_PAGE + reactions * PER_REACTION + weeks * PER_WEEK + elements * PER_ELEMENT +
            mysteries * PER_MYSTERY + connections * PER_CONNECTION
}

enum class ScienceRank(val minSq: Int, val emoji: String) {
    CURIOUS_MIND(0, "🔍"),
    LAB_ASSISTANT(50, "🧪"),
    JUNIOR_CHEMIST(200, "⚗️"),
    CHEMIST(450, "🥼"),
    SENIOR_CHEMIST(800, "🔬"),
    PROFESSOR(1300, "🎓"),
    SCIENCE_GENIUS(2000, "🧠"),
    NOBEL_LAUREATE(3000, "🏅");

    val next: ScienceRank? get() = entries.getOrNull(ordinal + 1)

    companion object {
        fun of(sq: Int): ScienceRank = entries.last { sq >= it.minSq }
    }
}
