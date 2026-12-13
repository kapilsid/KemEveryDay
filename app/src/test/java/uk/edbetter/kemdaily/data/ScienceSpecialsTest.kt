package uk.edbetter.kemdaily.data

import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.edbetter.kemdaily.core.game.DailyPlans

class ScienceSpecialsTest {
    private val dates = (0L until 120L).map { DailyPlans.LAUNCH_DATE.plusDays(it) }

    @Test fun everyConnectionUsesRealMysteriesInSlotOrder() {
        Connections.all.forEach { connection ->
            assertEquals(3, connection.mysteries.size)
            connection.mysteries.forEachIndexed { index, mystery ->
                assertTrue("${connection.id} ${mystery.id}", mystery.category in MysterySlot.entries[index].categories)
            }
            assertEquals(3, connection.options.toSet().size)
            assertTrue(connection.answer in connection.options)
        }
        assertEquals(Connections.all.size, Connections.all.map { it.id }.toSet().size)
    }

    @Test fun fridaysAreConnected() {
        dates.forEach { date ->
            val connection = Connections.forDate(date)
            if (date.dayOfWeek == DayOfWeek.FRIDAY) {
                assertNotNull(connection)
                assertEquals(connection!!.mysteries, ScienceMysteries.forDay(date))
            } else assertNull(connection)
        }
        assertNull(Connections.forDate(DailyPlans.LAUNCH_DATE.minusDays(3)))
    }

    @Test fun sundaysHaveASecretThatIsNotOneOfTheThree() {
        dates.forEach { date ->
            val secret = SecretMysteries.forDate(date)
            if (date.dayOfWeek == DayOfWeek.SUNDAY) {
                assertNotNull(secret)
                assertFalse(secret!!.id in ScienceMysteries.forDay(date).map { it.id })
            } else assertNull(secret)
        }
    }
}
