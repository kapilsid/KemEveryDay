package uk.edbetter.kemdaily.core.game

import uk.edbetter.kemdaily.core.time.*
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import uk.edbetter.kemdaily.core.chemistry.Substance
import uk.edbetter.kemdaily.core.chemistry.SubstanceCatalog

/** A special property on one board tile. A tile carries at most one. */
enum class TileSpecial { MYSTERY, GOLDEN, CATALYST, LOCKED, CHAIN, NOBLE }

/** Each weekday has its own atom mix, so different molecules are possible on different days. */
enum class DayTheme(
    /** Extra weight on top of the standard mix for the theme's elements. */
    val boost: Map<String, Int>,
    val featuredPool: List<String>,
    val reactionIds: List<String>,
) {
    AIR_AND_WATER(
        mapOf("H" to 2, "O" to 2, "N" to 3),
        listOf("hydrogen_peroxide", "ozone", "ammonia", "nitrous_oxide", "nitrogen_dioxide", "nitric_oxide"),
        listOf("water_synthesis", "haber", "carbonic"),
    ),
    SALT(
        mapOf("Na" to 3, "K" to 3, "Cl" to 3, "F" to 2, "Li" to 1),
        listOf("sodium_chloride", "potassium_chloride", "lithium_fluoride", "sodium_fluoride", "magnesium_chloride", "calcium_chloride", "calcium_fluoride"),
        listOf("neutralise_sodium", "neutralise_potassium", "ammonium_chloride"),
    ),
    ACID(
        mapOf("S" to 3, "N" to 2, "Cl" to 3, "F" to 1, "O" to 1),
        listOf("nitric_acid", "sulfuric_acid", "carbonic_acid", "hypochlorous_acid", "hydrogen_fluoride", "hydrogen_sulfide"),
        listOf("sulfuric_acid", "carbonic", "ammonium_chloride"),
    ),
    BASE(
        mapOf("Na" to 2, "K" to 2, "Ca" to 3, "Mg" to 3, "Li" to 2, "O" to 1),
        listOf("sodium_hydroxide", "potassium_hydroxide", "lithium_hydroxide", "calcium_hydroxide", "magnesium_hydroxide"),
        listOf("slaked_lime", "magnesia", "lithium_hydroxide", "limewater"),
    ),
    ORGANIC(
        mapOf("C" to 4, "H" to 2, "O" to 1, "N" to 1),
        listOf("methanol", "ethanol", "ethene", "propane", "acetic_acid", "formic_acid", "methanal"),
        listOf("methane_combustion", "ethene_hydration", "carbonic"),
    ),
    MIXED(
        emptyMap(),
        listOf("calcium_carbonate", "sodium_hydrogen_carbonate", "sulfur_dioxide", "carbon_monoxide", "urea"),
        listOf("water_synthesis", "neutralise_sodium", "slaked_lime", "methane_combustion", "limestone", "baking_soda"),
    ),
    /** Sunday: rarer elements, a longer mission and a lock. */
    RARE_SUNDAY(
        mapOf("Na" to 2, "Cl" to 2, "K" to 2, "S" to 2, "Ca" to 2, "Mg" to 2, "Li" to 2, "F" to 2, "N" to 1),
        listOf("lithium_oxide", "magnesium_sulfate", "potassium_nitrate", "sodium_carbonate", "calcium_sulfate", "lithium_chloride"),
        listOf("limestone", "baking_soda", "limewater", "neutralise_potassium"),
    );

    val weights: Map<String, Int> by lazy {
        LinkedHashMap(AtomConfig.weights).also { map -> boost.forEach { (symbol, extra) -> map[symbol] = map.getValue(symbol) + extra } }
    }

    /** Boosted elements may appear more often than the standard caps allow. */
    val caps: Map<String, Int> by lazy {
        AtomConfig.caps.mapValues { (symbol, cap) -> if ((boost[symbol] ?: 0) > 0) maxOf(cap, 4) else cap }
    }
}

/** Two substances the player can find to see a real reaction between them. */
data class Reaction(
    val id: String,
    val firstId: String,
    val secondId: String,
    /** Balanced equation shown when the pair is complete. */
    val equation: String,
    val explanation: String,
) {
    /** The product is a solid that settles out: limewater's chalk, ammonium chloride's white smoke. */
    val precipitate: Boolean get() = id in setOf("limewater", "limestone", "ammonium_chloride")

    val first: Substance get() = Reactions.substance(firstId)
    val second: Substance get() = Reactions.substance(secondId)
    val keys: Set<String> get() = setOf(first.composition.key, second.composition.key)
}

object Reactions {
    internal fun substance(id: String): Substance =
        SubstanceCatalog.all.firstOrNull { it.id == id } ?: error("Unknown substance $id")

    val all: List<Reaction> = listOf(
        Reaction("water_synthesis", "hydrogen", "oxygen", "2H₂ + O₂ → 2H₂O",
            "Hydrogen burns in oxygen to form water and release energy. Fuel cells use the same reaction to make electricity."),
        Reaction("haber", "nitrogen", "hydrogen", "N₂ + 3H₂ ⇌ 2NH₃",
            "In the Haber process, nitrogen and hydrogen combine over an iron catalyst to make ammonia for fertilisers."),
        Reaction("carbonic", "carbon_dioxide", "water", "CO₂ + H₂O ⇌ H₂CO₃",
            "Carbon dioxide dissolves in water to form weak carbonic acid. That is why fizzy drinks and rainwater are slightly acidic."),
        Reaction("neutralise_sodium", "hydrogen_chloride", "sodium_hydroxide", "HCl + NaOH → NaCl + H₂O",
            "Neutralisation: an acid and an alkali react to form a salt and water."),
        Reaction("neutralise_potassium", "hydrogen_chloride", "potassium_hydroxide", "HCl + KOH → KCl + H₂O",
            "Neutralisation: hydrochloric acid and potassium hydroxide form potassium chloride and water."),
        Reaction("ammonium_chloride", "ammonia", "hydrogen_chloride", "NH₃ + HCl → NH₄Cl",
            "When ammonia and hydrogen chloride gases meet, they form a white smoke of solid ammonium chloride."),
        Reaction("sulfuric_acid", "sulfur_trioxide", "water", "SO₃ + H₂O → H₂SO₄",
            "Sulfur trioxide reacts with water to make sulfuric acid, the final step of the Contact process."),
        Reaction("slaked_lime", "calcium_oxide", "water", "CaO + H₂O → Ca(OH)₂",
            "Quicklime reacts with water, giving out a lot of heat, to form slaked lime."),
        Reaction("magnesia", "magnesium_oxide", "water", "MgO + H₂O → Mg(OH)₂",
            "Magnesium oxide reacts slowly with water to form magnesium hydroxide, the base in milk of magnesia."),
        Reaction("lithium_hydroxide", "lithium_oxide", "water", "Li₂O + H₂O → 2LiOH",
            "Lithium oxide reacts with water to form lithium hydroxide, a strong alkali."),
        Reaction("limewater", "calcium_hydroxide", "carbon_dioxide", "Ca(OH)₂ + CO₂ → CaCO₃ + H₂O",
            "The limewater test: carbon dioxide turns limewater cloudy as solid calcium carbonate forms."),
        Reaction("limestone", "calcium_oxide", "carbon_dioxide", "CaO + CO₂ → CaCO₃",
            "Quicklime absorbs carbon dioxide to form calcium carbonate again, reversing what happens in a lime kiln."),
        Reaction("methane_combustion", "methane", "oxygen", "CH₄ + 2O₂ → CO₂ + 2H₂O",
            "Natural gas burning on a cooker: methane reacts with oxygen to form carbon dioxide and water."),
        Reaction("ethene_hydration", "ethene", "water", "C₂H₄ + H₂O → C₂H₅OH",
            "Ethene and steam combine over a phosphoric acid catalyst to make ethanol."),
        Reaction("baking_soda", "sodium_hydroxide", "carbon_dioxide", "NaOH + CO₂ → NaHCO₃",
            "Sodium hydroxide absorbs excess carbon dioxide to form sodium hydrogen carbonate, also called baking soda."),
    )

    fun byId(id: String): Reaction = all.first { it.id == id }
}

data class DailyPlan(
    val theme: DayTheme,
    /** How many tiles of each special the starting board gets. */
    val specials: Map<TileSpecial, Int>,
    /** Finding this substance for the first time earns [FEATURED_BONUS]. */
    val featured: Substance,
    /** Finding both substances earns [REACTION_BONUS]. */
    val reaction: Reaction,
    val missionTarget: Int,
) {
    /** Substances placed on the starting board so they can be found. */
    val targets: List<Substance> get() = listOf(featured, reaction.first, reaction.second).distinctBy { it.composition.key }
}

/** Points added on top of a discovery's score. Mirrored by ChampionLimits, firestore.rules and functions. */
const val FEATURED_BONUS = 25
const val REACTION_BONUS = 50
/** At most this many golden tiles on one board, so the score limits stay fixed. */
const val MAX_GOLDEN_TILES = 2
/** Each H₂ formed by a chain reaction; at most [CHAIN_MAX_PAIRS] per board (one chain tile). */
const val CHAIN_PAIR_BONUS = 5
const val CHAIN_MAX_PAIRS = 6
/** Burning one fuel, once per board. */
const val COMBUSTION_BONUS = 40

object DailyPlans {
    /**
     * Daily boards from this UTC date use themes and twists. Earlier dates keep the classic board,
     * so friend challenges for past dates replay exactly. Ship the raised score limits
     * (firestore.rules, functions, web challenge page) before this date.
     */
    val LAUNCH_DATE: LocalDate = LocalDate.of(2026, 11, 23)

    /** Kept apart from the board's random stream so placing twists never moves the atoms of a classic board. */
    private const val PLAN_SALT = 0x5EEDC0FFEE1234L

    private val byDay = mapOf(
        DayOfWeek.MONDAY to (DayTheme.AIR_AND_WATER to mapOf(TileSpecial.MYSTERY to 2, TileSpecial.CHAIN to 1)),
        DayOfWeek.TUESDAY to (DayTheme.SALT to mapOf(TileSpecial.GOLDEN to 2)),
        DayOfWeek.WEDNESDAY to (DayTheme.ACID to mapOf(TileSpecial.CATALYST to 2)),
        DayOfWeek.THURSDAY to (DayTheme.BASE to mapOf(TileSpecial.LOCKED to 1, TileSpecial.CATALYST to 1)),
        DayOfWeek.FRIDAY to (DayTheme.ORGANIC to mapOf(TileSpecial.GOLDEN to 1, TileSpecial.MYSTERY to 1)),
        DayOfWeek.SATURDAY to (DayTheme.MIXED to mapOf(TileSpecial.MYSTERY to 2, TileSpecial.GOLDEN to 1, TileSpecial.CHAIN to 1)),
        DayOfWeek.SUNDAY to (DayTheme.RARE_SUNDAY to mapOf(TileSpecial.LOCKED to 1, TileSpecial.GOLDEN to 1, TileSpecial.NOBLE to 2)),
    )

    /** The plan for a Daily (or friend-challenge) board date, or null for a classic board before launch. */
    fun forDate(date: LocalDate): DailyPlan? =
        if (date.isBefore(LAUNCH_DATE)) null
        else build(date.dayOfWeek, DeterministicRandom(DailySeed.forDate(date.toString()) xor PLAN_SALT))

    /** Practice boards get a random day's theme from their own seed. */
    fun forSeed(seed: Long): DailyPlan {
        val random = DeterministicRandom(seed xor PLAN_SALT)
        return build(dayOfWeek(1 + random.nextInt(7)), random)
    }

    fun placementRandom(seed: Long) = DeterministicRandom(seed xor (PLAN_SALT * 31))

    private fun build(day: DayOfWeek, random: DeterministicRandom): DailyPlan {
        val (theme, specials) = byDay.getValue(day)
        val featured = Reactions.substance(theme.featuredPool[random.nextInt(theme.featuredPool.size)])
        val reaction = Reactions.byId(theme.reactionIds[random.nextInt(theme.reactionIds.size)])
        val target = if (day == DayOfWeek.SUNDAY) MISSION_TARGET + 2 else MISSION_TARGET
        return DailyPlan(theme, specials, featured, reaction, target)
    }
}
