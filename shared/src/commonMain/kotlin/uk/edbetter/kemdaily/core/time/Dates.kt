package uk.edbetter.kemdaily.core.time

import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

/*
 * The few date operations the game needs, named as in java.time so the rules read the same as
 * before the move to shared code. Board dates are always UTC.
 */

fun todayUtcDate(): LocalDate = Clock.System.todayIn(TimeZone.UTC)
fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()

fun LocalDate.Companion.of(year: Int, month: Int, day: Int): LocalDate = LocalDate(year, month, day)
fun LocalDate.plusDays(days: Long): LocalDate = plus(days, DateTimeUnit.DAY)
fun LocalDate.minusDays(days: Long): LocalDate = minus(days, DateTimeUnit.DAY)
fun LocalDate.isAfter(other: LocalDate): Boolean = this > other
fun LocalDate.isBefore(other: LocalDate): Boolean = this < other
fun LocalDate.toEpochDay(): Long = toEpochDays()

/** The Monday of this date's week. */
fun LocalDate.startOfWeek(): LocalDate = minusDays((dayOfWeek.isoDayNumber - 1).toLong())

/** "261110" for 10 November 2026. */
fun LocalDate.toCompactString(): String = listOf(year % 100, month.number, day).joinToString("") { it.toString().padStart(2, '0') }

/** Reads "261110" as 10 November 2026, or null when it is not a real date. */
fun parseCompactDate(text: String): LocalDate? = runCatching {
    LocalDate(2000 + text.substring(0, 2).toInt(), text.substring(2, 4).toInt(), text.substring(4, 6).toInt())
}.getOrNull()

/** Monday is 1 and Sunday is 7. */
val DayOfWeek.value: Int get() = isoDayNumber
fun dayOfWeek(isoNumber: Int): DayOfWeek = DayOfWeek.entries[isoNumber - 1]

fun LocalDate.yearMonth(): YearMonth = YearMonth(year, month)

fun floorMod(a: Long, b: Long): Long = a.mod(b)
fun floorDiv(a: Long, b: Long): Long = a.floorDiv(b)
