package com.domain.time

import kotlinx.datetime.DateTimePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DateCalculatorTest {

    private val utc = TimeZone.UTC

    private fun millis(year: Int, month: Int, day: Int): Long =
        LocalDate(year, month, day).atStartOfDayIn(utc).toEpochMilliseconds()

    @Test
    fun secondsDoNotOverflowForSpanOver68Years() {
        // 1950-01-01 to 2025-01-01: 75 years, 19 leap days = 27,394 days
        val diff = DateCalculator.difference(millis(1950, 1, 1), millis(2025, 1, 1), utc)

        val expectedSeconds = 27_394L * 24 * 60 * 60 // 2,366,841,600
        assertTrue(expectedSeconds > Int.MAX_VALUE)
        assertEquals(expectedSeconds, diff.totalSeconds)
        assertEquals(75, diff.period.years)
        assertEquals(27_394, diff.totalDays)
        assertEquals(900, diff.totalMonths)
    }

    @Test
    fun shortSpanTotals() {
        // 2024-01-01 to 2024-03-01: 2 months, 60 days (leap year)
        val diff = DateCalculator.difference(millis(2024, 1, 1), millis(2024, 3, 1), utc)

        assertEquals(0, diff.period.years)
        assertEquals(2, diff.period.months)
        assertEquals(0, diff.period.days)
        assertEquals(2, diff.totalMonths)
        assertEquals(8, diff.totalWeeks)
        assertEquals(60, diff.totalDays)
        assertEquals(1_440, diff.totalHours)
        assertEquals(86_400, diff.totalMinutes)
        assertEquals(5_184_000L, diff.totalSeconds)
    }

    @Test
    fun sameMomentIsZero() {
        val diff = DateCalculator.difference(millis(2024, 5, 5), millis(2024, 5, 5), utc)

        assertEquals(DateTimePeriod(), diff.period)
        assertEquals(0, diff.totalDays)
        assertEquals(0L, diff.totalSeconds)
    }

    @Test
    fun periodSinceUsesGivenNow() {
        val now = LocalDate(2025, 3, 20).atStartOfDayIn(utc)

        val period = DateCalculator.periodSince(millis(2000, 1, 15), now, utc)

        assertEquals(25, period.years)
        assertEquals(2, period.months)
        assertEquals(5, period.days)
    }

    @Test
    fun periodSinceMatchesDifferencePeriod() {
        val now = LocalDate(2025, 3, 20).atStartOfDayIn(utc)
        val from = millis(1990, 7, 31)

        assertEquals(
            DateCalculator.difference(from, now.toEpochMilliseconds(), utc).period,
            DateCalculator.periodSince(from, now, utc)
        )
    }
}
