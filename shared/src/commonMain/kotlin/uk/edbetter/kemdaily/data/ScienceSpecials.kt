package uk.edbetter.kemdaily.data

import uk.edbetter.kemdaily.core.time.*
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import uk.edbetter.kemdaily.core.game.DailyPlans

/**
 * Connection Friday: the day's three mysteries are linked, one per slot, and after the run the
 * player is asked what connects them.
 */
data class Connection(
    val id: String,
    /** Warm-up, investigation and think-deeper mystery ids, in slot order. */
    val mysteryIds: List<String>,
    val answer: String,
    val wrong: List<String>,
    val explanation: String,
    val equation: String? = null,
) {
    val mysteries: List<ScienceMystery> get() = mysteryIds.map { id -> ScienceMysteries.expanded.first { it.id == id } }

    /** The three choices in a fixed order for this connection, so everyone sees the same question. */
    val options: List<String> get() = (wrong + answer).let { all -> val shift = id.length % all.size; all.drop(shift) + all.take(shift) }
}

object Connections {
    val all: List<Connection> = listOf(
        Connection("carbon_climate", listOf("carbon", "process_combustion", "phenomenon_greenhouse"),
            "Burning carbon makes CO₂, which traps heat",
            listOf("All three were discovered by Marie Curie", "Each one needs a platinum catalyst"),
            "Burning fuels that contain carbon releases carbon dioxide. That extra CO₂ absorbs infrared radiation and strengthens the greenhouse effect.",
            "C + O₂ → CO₂"),
        Connection("sun", listOf("hydrogen", "process_fusion", "phenomenon_aurora"),
            "The Sun: it fuses hydrogen and its particles light up auroras",
            listOf("They are all kinds of acid", "They all happen only in laboratories"),
            "The Sun shines by fusing hydrogen into helium. It also blasts out charged particles that collide with our upper atmosphere and make auroras glow."),
        Connection("corrosion", listOf("iron", "process_rusting", "phenomenon_tarnishing"),
            "Corrosion: metals slowly reacting with their surroundings",
            listOf("Ways of making metals magnetic", "Steps in making glass"),
            "Rusting and tarnishing are both corrosion. Iron reacts with oxygen and water to form rust; silver reacts with sulfur compounds to form black silver sulfide.",
            "4Fe + 3O₂ + 6H₂O → 4Fe(OH)₃"),
        Connection("limescale", listOf("calcium", "process_precipitation", "phenomenon_hard_water"),
            "Calcium ions in hard water settle out as limescale",
            listOf("They are all noble gases", "They all glow under ultraviolet light"),
            "Hard water carries dissolved calcium ions. When it is heated, they precipitate as solid calcium carbonate: the limescale in your kettle.",
            "Ca²⁺ + CO₃²⁻ → CaCO₃"),
        Connection("davy_sodium", listOf("sodium", "electrolysis", "humphry_davy"),
            "Humphry Davy first isolated sodium by electrolysis",
            listOf("Sodium was first found in meteorites", "Davy used sodium to build the first battery"),
            "In 1807 Humphry Davy passed an electric current through molten sodium hydroxide and isolated sodium metal for the first time. He isolated potassium the same way that year."),
        Connection("copper_finish", listOf("copper", "process_electroplating", "phenomenon_patina"),
            "Copper: plated onto objects, and turning green with age",
            listOf("They are all ways of making steel", "They all make hydrogen gas"),
            "Copper is electroplated onto objects for its colour and conductivity. Left outside for years, it reacts with air and water to form a protective green patina."),
        Connection("ozone_shield", listOf("oxygen", "ozone", "phenomenon_ozone_layer"),
            "Oxygen forms ozone, O₃, which shields Earth from UV",
            listOf("They all make water when burned", "They are all metals"),
            "In the stratosphere, ultraviolet light splits oxygen molecules, and the atoms join other O₂ molecules to form ozone. The ozone layer then absorbs most harmful UV.",
            "3O₂ → 2O₃"),
        Connection("haber", listOf("nitrogen", "haber_process", "fritz_haber"),
            "Turning nitrogen from the air into ammonia for fertiliser",
            listOf("Making nitrogen glow in neon signs", "Freezing nitrogen to make dry ice"),
            "Fritz Haber found how to combine nitrogen from the air with hydrogen to make ammonia. Fertilisers made this way now help feed about half the world.",
            "N₂ + 3H₂ ⇌ 2NH₃"),
        Connection("fission", listOf("uranium", "process_fission", "lise_meitner"),
            "Lise Meitner explained how uranium atoms split",
            listOf("Uranium was found by melting meteorites", "Meitner invented the first microscope"),
            "In 1938 chemists found barium after firing neutrons at uranium. Lise Meitner and Otto Frisch explained it: the uranium nucleus had split in two, which they called fission."),
        Connection("germs", listOf("microscope", "penicillin", "louis_pasteur"),
            "Germs: seen, beaten and explained",
            listOf("They are all ways to measure temperature", "They all use radioactive materials"),
            "Microscopes revealed microbes, Louis Pasteur showed that germs cause disease and spoil food, and penicillin became the first widely used antibiotic to kill bacteria."),
        Connection("helium", listOf("helium", "process_radioactive_decay", "william_ramsay"),
            "Helium: made by radioactive decay and first isolated by Ramsay",
            listOf("Helium is the heaviest gas", "Ramsay used helium to make the first light bulb"),
            "Alpha particles from radioactive decay are helium nuclei. William Ramsay first isolated helium on Earth in 1895, and in 1903 he and Frederick Soddy showed that radium's decay produces it."),
        Connection("acids_bases", listOf("burette", "process_neutralisation", "svante_arrhenius"),
            "Acids and bases: measured, reacted and explained",
            listOf("They are all kinds of salt", "They all describe how metals rust"),
            "A burette measures a neutralisation exactly in a titration. Svante Arrhenius explained it: acids give H⁺ ions, bases give OH⁻ ions, and together they make water.",
            "H⁺ + OH⁻ → H₂O"),
    )

    /** The connection for a Friday from launch, or null on any other day. */
    fun forDate(date: LocalDate): Connection? {
        if (!ScienceMysteries.usesSlots(date) || date.dayOfWeek != DayOfWeek.FRIDAY) return null
        val week = floorDiv(date.toEpochDay() - DailyPlans.LAUNCH_DATE.toEpochDay(), 7L)
        return all[floorMod(week, all.size.toLong()).toInt()]
    }
}

/** Secret Sunday: after the day's three, a bonus mystery that adds to the Science Museum but never to the score. */
object SecretMysteries {
    /** Discoveries and scientists, taken from the end of the list so they rarely match a recent daily slot. */
    private val pool: List<ScienceMystery> by lazy {
        ScienceMysteries.expanded.filter { it.category == MysteryCategory.DISCOVERY || it.category == MysteryCategory.SCIENTIST }.asReversed()
    }

    fun forDate(date: LocalDate): ScienceMystery? {
        if (!ScienceMysteries.usesSlots(date) || date.dayOfWeek != DayOfWeek.SUNDAY) return null
        val week = floorDiv(date.toEpochDay() - DailyPlans.LAUNCH_DATE.toEpochDay(), 7L)
        val today = ScienceMysteries.forDay(date).map { it.id }.toSet()
        // Never the same as one of today's three.
        return (0 until pool.size).asSequence()
            .map { pool[floorMod(week + it, pool.size.toLong()).toInt()] }
            .first { it.id !in today }
    }
}
