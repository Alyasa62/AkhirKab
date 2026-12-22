package com.presentation.calculator

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateAgeStatsTest {

    private val utc = TimeZone.UTC

    private fun millis(year: Int, month: Int, day: Int): Long =
        LocalDate(year, month, day).atStartOfDayIn(utc).toEpochMilliseconds()

    @Test
    fun secondsDoNotOverflowForSpanOver68Years() {
        // 1950-01-01 to 2025-01-01: 75 years, 19 leap days = 27,394 days
        val (period, stats) = calculateAgeStats(
            fromMillis = millis(1950, 1, 1),
            toMillis = millis(2025, 1, 1),
            timeZone = utc
        )

        val expectedSeconds = 27_394L * 24 * 60 * 60 // 2,366,841,600
        assertTrue(expectedSeconds > Int.MAX_VALUE)
        assertEquals(expectedSeconds, stats.seconds)
        assertEquals(75, period.years)
        assertEquals(75, stats.years)
        assertEquals(27_394, stats.days)
    }

    @Test
    fun shortSpanGivesSameTotalsAsBefore() {
        // 2024-01-01 to 2024-03-01: 2 months, 60 days (leap year)
        val (period, stats) = calculateAgeStats(
            fromMillis = millis(2024, 1, 1),
            toMillis = millis(2024, 3, 1),
            timeZone = utc
        )

        assertEquals(2, period.months)
        assertEquals(0, stats.years)
        assertEquals(2, stats.months)
        assertEquals(8, stats.weeks)
        assertEquals(60, stats.days)
        assertEquals(1_440, stats.hours)
        assertEquals(86_400, stats.minutes)
        assertEquals(5_184_000L, stats.seconds)
    }
}
