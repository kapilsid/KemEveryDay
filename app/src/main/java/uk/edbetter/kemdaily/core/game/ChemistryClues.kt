package uk.edbetter.kemdaily.core.game

import uk.edbetter.kemdaily.core.chemistry.Composition
import uk.edbetter.kemdaily.core.chemistry.Substance
import uk.edbetter.kemdaily.core.chemistry.SubstanceCatalog

/**
 * Chemistry Detective: the molecule of the day is shown as a riddle about what it does, and its
 * formula is revealed only when the player finds it.
 */
object Riddles {
    private val byId = mapOf(
        "hydrogen_peroxide" to "A bleach that slowly breaks down into water and oxygen, and fizzes on a cut.",
        "ozone" to "Three oxygen atoms. High in the sky, it shields us from ultraviolet light.",
        "ammonia" to "A sharp-smelling gas made from the nitrogen in air, mostly to make fertilisers.",
        "nitrous_oxide" to "Laughing gas, which dentists use to ease pain.",
        "nitrogen_dioxide" to "A brown, choking gas from car exhausts that helps form acid rain.",
        "nitric_oxide" to "A colourless gas your body uses as a signal to widen blood vessels.",
        "sodium_chloride" to "Sprinkled on chips and dissolved in every ocean.",
        "potassium_chloride" to "A salt substitute for people cutting down on sodium, and a fertiliser too.",
        "lithium_fluoride" to "A salt of the lightest metal and the most reactive non-metal, used in radiation badges.",
        "sodium_fluoride" to "Added to toothpaste to protect teeth from decay.",
        "magnesium_chloride" to "Spread on icy roads, and used to set tofu.",
        "calcium_chloride" to "Soaks up water so well it is used to dry air and melt ice.",
        "calcium_fluoride" to "The mineral fluorite, which can glow under ultraviolet light.",
        "nitric_acid" to "A strong acid used to make fertilisers and explosives. It stains skin yellow.",
        "sulfuric_acid" to "The acid inside a car battery.",
        "carbonic_acid" to "The weak acid that gives soda water its tang.",
        "hypochlorous_acid" to "A gentle disinfectant that your white blood cells make to kill germs.",
        "hydrogen_fluoride" to "Dissolved in water, it is one of the few acids that can etch glass.",
        "hydrogen_sulfide" to "The gas that smells of rotten eggs.",
        "sodium_hydroxide" to "Caustic soda, used to make soap and unblock drains.",
        "potassium_hydroxide" to "Caustic potash, used in alkaline batteries and liquid soap.",
        "lithium_hydroxide" to "Used on spacecraft to scrub carbon dioxide from the air.",
        "calcium_hydroxide" to "Its solution, limewater, turns cloudy when you breathe out into it.",
        "magnesium_hydroxide" to "Milk of magnesia, an antacid for indigestion.",
        "methanol" to "The simplest alcohol. A fuel, and poisonous to drink.",
        "ethanol" to "The alcohol in drinks and in hand sanitiser.",
        "ethene" to "A gas that ripens bananas and is used to make polythene.",
        "propane" to "Bottled gas for barbecues and camping stoves.",
        "acetic_acid" to "Gives vinegar its sour taste and smell.",
        "formic_acid" to "The acid in an ant sting.",
        "methanal" to "Formaldehyde, used to preserve biological specimens.",
        "calcium_carbonate" to "Chalk, limestone and seashells. It fizzes when acid is dripped on it.",
        "sodium_hydrogen_carbonate" to "Baking soda, which makes cakes rise.",
        "sulfur_dioxide" to "A gas from burning sulfur, used to preserve dried fruit and wine.",
        "carbon_monoxide" to "A silent, odourless poison gas that faulty boilers can give off.",
        "urea" to "Found in urine, and the world's most used nitrogen fertiliser.",
        "lithium_oxide" to "The white oxide formed when the lightest metal burns in oxygen.",
        "magnesium_sulfate" to "Epsom salt, added to baths for aching muscles.",
        "potassium_nitrate" to "Saltpetre, an ingredient of gunpowder and of fertilisers.",
        "sodium_carbonate" to "Washing soda, used to soften hard water.",
        "calcium_sulfate" to "Gypsum, the mineral used to make plaster of Paris.",
        "lithium_chloride" to "A salt that soaks up so much water it is used in dehumidifiers.",
    )

    fun of(substance: Substance): String? = byId[substance.id]
    val ids: Set<String> get() = byId.keys
}

/** A fuel the player can burn with oxygen tiles from the board, with its balanced equation. */
data class Fuel(val substanceId: String, val oxygenAtoms: Int, val equation: String)

object Fuels {
    /** Most oxygen first, so the biggest fire the board allows is chosen. */
    val all: List<Fuel> = listOf(
        Fuel("propane", 10, "C₃H₈ + 5O₂ → 3CO₂ + 4H₂O"),
        Fuel("ethane", 7, "2C₂H₆ + 7O₂ → 4CO₂ + 6H₂O"),
        Fuel("ethanol", 6, "C₂H₅OH + 3O₂ → 2CO₂ + 3H₂O"),
        Fuel("ethene", 6, "C₂H₄ + 3O₂ → 2CO₂ + 2H₂O"),
        Fuel("methane", 4, "CH₄ + 2O₂ → CO₂ + 2H₂O"),
        Fuel("methanol", 3, "2CH₃OH + 3O₂ → 2CO₂ + 4H₂O"),
        Fuel("carbon_monoxide", 1, "2CO + O₂ → 2CO₂"),
        Fuel("hydrogen", 1, "2H₂ + O₂ → 2H₂O"),
    ).sortedByDescending { it.oxygenAtoms }

    fun substance(fuel: Fuel) = Reactions.substance(fuel.substanceId)
}

/** Clues for a mystery tile: the player names the element before it is revealed. */
object ElementClues {
    private val clues = mapOf(
        "H" to listOf("Atomic number 1: the lightest element.", "Most of the Sun is made of this element."),
        "Li" to listOf("Atomic number 3: the lightest metal.", "This metal powers rechargeable phone batteries."),
        "C" to listOf("Atomic number 6.", "Diamond and graphite are both pure forms of this element."),
        "N" to listOf("Atomic number 7.", "About 78% of the air you breathe is this element."),
        "O" to listOf("Atomic number 8.", "About 21% of the air, and needed for anything to burn."),
        "F" to listOf("Atomic number 9: the most reactive element.", "Its compounds in toothpaste help protect teeth."),
        "Na" to listOf("Atomic number 11.", "A soft metal that fizzes on water and colours flames yellow-orange."),
        "Mg" to listOf("Atomic number 12.", "This metal burns with a dazzling white light."),
        "S" to listOf("Atomic number 16.", "A yellow solid found around volcanoes."),
        "Cl" to listOf("Atomic number 17.", "A green-yellow gas whose compounds keep swimming pools clean."),
        "K" to listOf("Atomic number 19.", "Bananas are rich in it, and it burns with a lilac flame."),
        "Ca" to listOf("Atomic number 20.", "Your bones and teeth are full of this metal."),
    )

    data class Quiz(val clue: String, val options: List<String>, val answer: String)

    /** The same tile always gets the same clue and choices, so the puzzle is fair for everyone. */
    fun quizFor(tile: AtomTile): Quiz {
        val random = DeterministicRandom(tile.id * 7919 + tile.symbol.hashCode())
        val options = clues.getValue(tile.symbol)
        val clue = options[random.nextInt(options.size)]
        val others = clues.keys.filter { it != tile.symbol }.shuffled(random).take(2)
        return Quiz(clue, (others + tile.symbol).shuffled(random), tile.symbol)
    }

    val symbols: Set<String> get() = clues.keys
}

/**
 * Valency coach: when a selection is not a known substance but one atom more or fewer would be,
 * explain the bonding rule and name the substance the player was close to.
 */
object ValencyCoach {
    private val covalentBonds = mapOf("H" to 1, "F" to 1, "Cl" to 1, "O" to 2, "S" to 2, "N" to 3, "C" to 4)
    private val ionCharge = mapOf("Li" to 1, "Na" to 1, "K" to 1, "Mg" to 2, "Ca" to 2)

    /** The bonding rule behind the suggestion, given only when the simple rule really explains it. */
    sealed interface Rule {
        data class Bonds(val element: String, val bonds: Int) : Rule
        data class Ion(val element: String, val charge: Int) : Rule
    }

    data class Advice(val suggestion: Substance, val rule: Rule?)

    fun advise(composition: Composition): Advice? {
        val playable = SubstanceCatalog.all.filter { it.isPlayable }
        val byKey = playable.associateBy { it.composition.key }
        val removals = composition.atoms.keys.mapNotNull { symbol -> change(composition, symbol, -1) }
        val additions = composition.atoms.keys.mapNotNull { symbol -> change(composition, symbol, +1) }
        // Too many atoms is the usual mistake (CH₅), so suggest removing one first.
        val suggestion = (removals + additions).firstNotNullOfOrNull { byKey[it.key] } ?: return null
        return Advice(suggestion, ruleFor(suggestion.composition))
    }

    /**
     * Simple hydrides (CH₄, NH₃, H₂O, HCl) are explained by bond counts, and simple metal oxides,
     * hydroxides and halides (MgO, NaOH, CaCl₂) by ion charges. Anything else (SO₂, NO₂, HClO₄)
     * bends the simple rules, so no rule is stated rather than a misleading one.
     */
    fun ruleFor(composition: Composition): Rule? {
        val atoms = composition.atoms
        val metals = atoms.keys.filter { it in ionCharge }
        if (metals.isEmpty()) {
            val central = atoms.keys.singleOrNull { it != "H" } ?: return null
            val bonds = covalentBonds[central] ?: return null
            return Rule.Bonds(central, bonds).takeIf { atoms[central] == 1 && atoms["H"] == bonds && bonds > 1 }
        }
        val metal = metals.singleOrNull() ?: return null
        val positive = atoms.getValue(metal) * ionCharge.getValue(metal)
        val o = atoms["O"] ?: 0
        val h = atoms["H"] ?: 0
        val halide = (atoms["F"] ?: 0) + (atoms["Cl"] ?: 0)
        if (atoms.keys.any { it !in setOf(metal, "O", "H", "F", "Cl") }) return null
        val negative = when {
            h == 0 -> 2 * o + halide                 // oxide and/or halide ions
            h == o && halide == 0 -> o               // hydroxide ions, OH⁻
            else -> return null
        }
        return Rule.Ion(metal, ionCharge.getValue(metal)).takeIf { positive == negative }
    }

    private fun change(composition: Composition, symbol: String, delta: Int): Composition? {
        val atoms = composition.atoms.toMutableMap()
        val count = (atoms[symbol] ?: 0) + delta
        if (count <= 0) atoms.remove(symbol) else atoms[symbol] = count
        return atoms.takeIf { it.values.sum() >= 2 }?.let(::Composition)
    }
}
