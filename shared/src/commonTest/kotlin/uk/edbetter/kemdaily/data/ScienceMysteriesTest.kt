package uk.edbetter.kemdaily.data

import uk.edbetter.kemdaily.core.time.*
import kotlinx.datetime.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test
import uk.edbetter.kemdaily.core.game.DailyPlans

class ScienceMysteriesTest {
    private val classicCategories = listOf(
        MysteryCategory.SCIENTIST, MysteryCategory.ELEMENT, MysteryCategory.PLACE, MysteryCategory.DISCOVERY, MysteryCategory.INSTRUMENT,
    )

    @Test fun classicCatalogueIsUnchanged() {
        assertEquals(classicCategories.toSet(), ScienceMysteries.all.map { it.category }.toSet())
        assertEquals(180, ScienceMysteries.all.size)
        classicCategories.forEach { category -> assertEquals(36, ScienceMysteries.all.count { it.category == category }) }
    }

    @Test fun expandedCatalogueHasCompleteUniqueMysteries() {
        val all = ScienceMysteries.expanded
        assertEquals(MysteryCategory.entries.toSet(), all.map { it.category }.toSet())
        assertEquals(36, all.count { it.category == MysteryCategory.PROCESS })
        assertEquals(36, all.count { it.category == MysteryCategory.PHENOMENON })
        assertTrue(all.all { it.clues.size == 5 })
        assertTrue(all.all { it.normalizedAnswer.isNotBlank() && it.answer.length <= 22 })
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertEquals(all.size, all.map { it.normalizedAnswer }.toSet().size)
    }

    /** A clue that contains the answer gives the game away. */
    @Test fun newCluesNeverContainTheAnswer() {
        ScienceMysteries.expanded.filter { it.category == MysteryCategory.PROCESS || it.category == MysteryCategory.PHENOMENON }.forEach { mystery ->
            val stems = mystery.answer.lowercase().split(' ').filter { it.length >= 4 }.map { it.take(5) }
            mystery.clues.forEach { clue ->
                stems.forEach { stem -> assertFalse(stem in clue.lowercase(), "${mystery.answer}: \"$clue\"") }
            }
        }
    }

    @Test fun beforeLaunchSixtyDaysOfThreeWithoutRepeats() {
        val start = LocalDate.of(2026, 9, 16)
        assertTrue(start.plusDays(59).isBefore(DailyPlans.LAUNCH_DATE))
        val seen = (0L until 60L).flatMap { ScienceMysteries.forDay(start.plusDays(it)) }.map { it.id }
        assertEquals(180, seen.size)
        assertEquals(180, seen.toSet().size)
        assertNull(ScienceMysteries.slotFor(start, 0))
    }

    @Test fun pastDaysKeepTheirMysteries() {
        val date = LocalDate.of(2026, 11, 10)
        assertEquals(ScienceMysteries.classicForDay(date), ScienceMysteries.forDay(date))
    }

    @Test fun fromLaunchEachSlotHasItsRole() {
        val launch = DailyPlans.LAUNCH_DATE
        (0L until 120L).forEach { offset ->
            val date = launch.plusDays(offset)
            val day = ScienceMysteries.forDay(date)
            MysterySlot.entries.forEachIndexed { index, slot ->
                assertTrue(day[index].category in slot.categories, "$date $slot")
                assertEquals(slot, ScienceMysteries.slotFor(date, index))
            }
        }
    }

    @Test fun slotsRunLongerWithoutRepeating() {
        val days = ScienceMysteries.daysOfContent
        assertTrue(days >= 72, "$days")
        val launch = DailyPlans.LAUNCH_DATE
        // Fridays show a linked trio instead, so check the regular days.
        val regular = (0 until days).map { launch.plusDays(it.toLong()) }.filter { Connections.forDate(it) == null }
        val investigations = regular.map { ScienceMysteries.forDay(it)[1].id }
        assertEquals(regular.size, investigations.toSet().size)
        // Consecutive days alternate the kind of mystery in each slot.
        (0L until 30L).filter { Connections.forDate(launch.plusDays(it)) == null && Connections.forDate(launch.plusDays(it + 1)) == null }.forEach { offset ->
            val today = ScienceMysteries.forDay(launch.plusDays(offset))
            val tomorrow = ScienceMysteries.forDay(launch.plusDays(offset + 1))
            assertTrue(today[0].category != tomorrow[0].category)
        }
    }
}
