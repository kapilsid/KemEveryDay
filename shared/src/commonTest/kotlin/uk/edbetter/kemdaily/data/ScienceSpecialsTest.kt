package uk.edbetter.kemdaily.data

import uk.edbetter.kemdaily.core.time.*
import kotlinx.datetime.DayOfWeek
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test
import uk.edbetter.kemdaily.core.game.DailyPlans

class ScienceSpecialsTest {
    private val dates = (0L until 120L).map { DailyPlans.LAUNCH_DATE.plusDays(it) }

    @Test fun everyConnectionUsesRealMysteriesInSlotOrder() {
        Connections.all.forEach { connection ->
            assertEquals(3, connection.mysteries.size)
            connection.mysteries.forEachIndexed { index, mystery ->
                assertTrue(mystery.category in MysterySlot.entries[index].categories, "${connection.id} ${mystery.id}")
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
