package uk.edbetter.kemdaily.data

import uk.edbetter.kemdaily.core.time.*
import kotlinx.datetime.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

class ElementOfDayTest {
    @Test fun coversTheNamedPeriodicTableInAtomicNumberOrder() {
        assertEquals(118, ElementOfDay.all.size)
        assertEquals("H", ElementOfDay.all.first().symbol)
        assertEquals("Og", ElementOfDay.all.last().symbol)
        assertEquals((1..118).toList(), ElementOfDay.all.map { it.atomicNumber })
    }

    @Test fun dailySelectionIsDeterministic() {
        val date = LocalDate.of(2026, 10, 16)
        assertEquals(ElementOfDay.today(date), ElementOfDay.today(date))
    }

    @Test fun groupsMatchThePeriodicTable() {
        val groups = mapOf("H" to 1, "He" to 18, "Be" to 2, "B" to 13, "Ne" to 18, "Na" to 1, "Cl" to 17,
            "K" to 1, "Fe" to 8, "Zn" to 12, "Kr" to 18, "Ag" to 11, "Hf" to 4, "Au" to 11, "Rn" to 18, "Ra" to 2, "Og" to 18)
        groups.forEach { (symbol, group) -> assertEquals(group, ElementOfDay.bySymbol(symbol)?.group, symbol) }
        assertEquals(null, ElementOfDay.bySymbol("La")?.group)
        assertEquals(null, ElementOfDay.bySymbol("Lr")?.group)
    }

    @Test fun everyElementHasItsOwnTableCell() {
        val positions = ElementOfDay.all.map(ElementOfDay::position)
        assertEquals(118, positions.toSet().size)
        assertTrue(positions.all { it.column in 0..17 && it.row in 0..9 && it.row != 7 })
        assertEquals(TablePosition(2, 16), ElementOfDay.position(ElementOfDay.bySymbol("Cl")!!))
        assertEquals(TablePosition(8, 2), ElementOfDay.position(ElementOfDay.bySymbol("La")!!))
        assertEquals(TablePosition(9, 16), ElementOfDay.position(ElementOfDay.bySymbol("Lr")!!))
    }

    @Test fun everyElementHasAStoryWithoutRepeatingTheBasics() {
        assertEquals(118, ElementStories.bySymbol.size)
        ElementOfDay.all.forEach { element ->
            val story = element.story
            listOf(story.discovery, story.uses, story.hook).forEach { text ->
                assertTrue(text.isNotBlank() && text.trim().endsWith("."), element.symbol)
                assertTrue(!text.contains("atomic number", ignoreCase = true), element.symbol)
            }
        }
    }

    @Test fun electronShellsMatchStandardConfigurations() {
        assertEquals(listOf(1), ElementOfDay.electronShells(1))
        assertEquals(listOf(2, 8, 1), ElementOfDay.electronShells(11))
        assertEquals(listOf(2, 8, 8, 1), ElementOfDay.electronShells(19))
        assertEquals(listOf(2, 8, 14, 2), ElementOfDay.electronShells(26))
        assertEquals(listOf(2, 8, 18, 1), ElementOfDay.electronShells(29))
        assertEquals(listOf(2, 8, 18, 32, 18, 1), ElementOfDay.electronShells(79))
        assertEquals(listOf(2, 8, 18, 32, 32, 18, 8), ElementOfDay.electronShells(118))
        (1..118).forEach { z -> assertEquals(z, ElementOfDay.electronShells(z).sum()) }
    }

    @Test fun outerSubshellFollowsTheBlocks() {
        assertEquals(1 to 0, ElementOfDay.outerSubshell(1))
        assertEquals(2 to 1, ElementOfDay.outerSubshell(8))
        assertEquals(3 to 2, ElementOfDay.outerSubshell(26))
        assertEquals(5 to 3, ElementOfDay.outerSubshell(93))
        assertEquals(7 to 1, ElementOfDay.outerSubshell(118))
    }

    private fun config(symbol: String) = ElementOfDay.bySymbol(symbol)!!.let { element ->
        element.core.orEmpty() + element.configuration.joinToString(" ") { (subshell, count) -> "$subshell$count" }
    }

    @Test fun configurationsUseNobleGasShorthand() {
        assertEquals("1s1", config("H"))
        assertEquals("[Ne]3s1", config("Na"))
        assertEquals("[Ar]3d5 4s1", config("Cr"))
        assertEquals("[Ar]3d10 4s1", config("Cu"))
        assertEquals("[Kr]4d10", config("Pd"))
        assertEquals("[Xe]4f14 5d10 6s1", config("Au"))
        assertEquals("[Rn]5f4 6d1 7s2", config("Np"))
        assertEquals("[Rn]5f14 7s2 7p1", config("Lr"))
        assertEquals("(237)", ElementOfDay.bySymbol("Np")!!.atomicWeight)
        assertEquals("Liquid", ElementOfDay.bySymbol("Br")!!.state)
        assertEquals("Gas", ElementOfDay.bySymbol("Rn")!!.state)
    }

    @Test fun guessOptionsAreFourDistinctIncludingTheAnswer() {
        val start = LocalDate.of(2026, 10, 16)
        (0L until 130L).forEach { offset ->
            val date = start.plusDays(offset)
            val options = ElementOfDay.guessOptions(date)
            assertEquals(4, options.toSet().size)
            assertTrue(ElementOfDay.today(date) in options)
            assertEquals(options, ElementOfDay.guessOptions(date))
        }
    }

    @Test fun maskedCluesNeverNameTheElement() {
        ElementOfDay.all.forEach { element ->
            val clue = ElementOfDay.maskedClue(element)
            assertTrue(!clue.contains(element.name, ignoreCase = true), element.symbol)
        }
    }

    @Test fun compoundsContainTheElementAndFactsCoverTheMeasuredElements() {
        val sodium = ElementOfDay.bySymbol("Na")!!
        val compounds = ElementOfDay.compounds(sodium)
        assertTrue(compounds.isNotEmpty())
        assertTrue(compounds.all { "Na" in it.composition.atoms })
        assertEquals(109, ElementFactsTable.bySymbol.size)
        assertEquals(1535, ElementFactsTable.bySymbol.getValue("Fe").meltingC)
    }
}
