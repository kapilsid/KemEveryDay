package uk.edbetter.kemdaily.core.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.edbetter.kemdaily.core.chemistry.Composition
import uk.edbetter.kemdaily.core.chemistry.PLAYABLE_ELEMENT_SYMBOLS

class ChemistryCluesTest {
    private fun of(vararg symbols: String) = Composition.fromSymbols(symbols.toList())

    @Test fun everyMoleculeOfTheDayHasARiddle() {
        DayTheme.entries.flatMap { it.featuredPool }.forEach { id ->
            assertNotNull(id, Riddles.of(Reactions.substance(id)))
        }
    }

    @Test fun everyBoardElementHasClues() {
        assertEquals(PLAYABLE_ELEMENT_SYMBOLS, ElementClues.symbols)
    }

    @Test fun quizzesOfferTheAnswerAmongThreeDifferentElements() {
        (1L..200L).forEach { id ->
            val symbol = PLAYABLE_ELEMENT_SYMBOLS.elementAt((id % PLAYABLE_ELEMENT_SYMBOLS.size).toInt())
            val quiz = ElementClues.quizFor(AtomTile(id, symbol, TileSpecial.MYSTERY))
            assertEquals(3, quiz.options.toSet().size)
            assertTrue(symbol in quiz.options)
            assertEquals(quiz, ElementClues.quizFor(AtomTile(id, symbol, TileSpecial.MYSTERY)))
        }
    }

    @Test fun coachSuggestsMethaneForCH5AndExplainsCarbonsFourBonds() {
        val advice = ValencyCoach.advise(of("C", "H", "H", "H", "H", "H"))!!
        assertEquals("methane", advice.suggestion.id)
        assertEquals(ValencyCoach.Rule.Bonds("C", 4), advice.rule)
    }

    @Test fun coachExplainsIonCharges() {
        assertEquals(ValencyCoach.Rule.Ion("Mg", 2), ValencyCoach.ruleFor(of("Mg", "O", "H", "O", "H")))
        assertEquals(ValencyCoach.Rule.Ion("Na", 1), ValencyCoach.ruleFor(of("Na", "Cl")))
        assertEquals(ValencyCoach.Rule.Ion("Ca", 2), ValencyCoach.ruleFor(of("Ca", "Cl", "Cl")))
        assertEquals(ValencyCoach.Rule.Ion("Li", 1), ValencyCoach.ruleFor(of("Li", "Li", "O")))
    }

    @Test fun coachStaysQuietWhenSimpleRulesWouldMislead() {
        assertNull(ValencyCoach.ruleFor(of("S", "O", "O")))      // SO₂: sulfur forms 4 bonds here
        assertNull(ValencyCoach.ruleFor(of("N", "O", "O")))      // NO₂ is a radical
        assertNull(ValencyCoach.ruleFor(of("H", "Cl", "O", "O", "O", "O")))
        assertNull(ValencyCoach.ruleFor(of("Na", "H", "C", "O", "O", "O")))
    }

    @Test fun noAdviceForFarOffGuesses() {
        assertNull(ValencyCoach.advise(of("Li", "F", "S", "K", "Ca", "Mg")))
    }
}
