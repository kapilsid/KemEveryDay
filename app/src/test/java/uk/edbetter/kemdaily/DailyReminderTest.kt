package uk.edbetter.kemdaily

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class DailyReminderTest {
    private val zone = ZoneId.of("Europe/London")

    private fun at(hour: Int, minute: Int, day: Int = 1): ZonedDateTime =
        ZonedDateTime.of(2026, 12, day, hour, minute, 0, 0, zone)

    @Test fun beforeSevenSchedulesToday() {
        assertEquals(at(19, 0), DailyReminder.nextTrigger(at(6, 30)))
        assertEquals(at(19, 0), DailyReminder.nextTrigger(at(18, 59)))
    }

    @Test fun afterSevenSchedulesTomorrow() {
        assertEquals(at(19, 0, day = 2), DailyReminder.nextTrigger(at(19, 1)))
        assertEquals(at(19, 0, day = 2), DailyReminder.nextTrigger(at(23, 0)))
    }

    @Test fun exactlySevenSchedulesTomorrow() {
        assertEquals(at(19, 0, day = 2), DailyReminder.nextTrigger(at(19, 0)))
    }

    @Test fun keepsTheLocalZone() {
        assertEquals(zone, DailyReminder.nextTrigger(at(12, 0)).zone)
    }
}
