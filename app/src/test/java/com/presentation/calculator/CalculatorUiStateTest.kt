package com.presentation.calculator

import com.domain.model.Occasion
import com.domain.time.DateCalculator
import com.presentation.util.toFullDateString
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorUiStateTest {

    private val loading = CalcularUiState(isLoading = true)

    private val job = Occasion(
        id = 7,
        title = "New job",
        dateMillis = 1_000L,
        endDateMillis = 2_000L,
        emoji = "💼"
    )

    @Test
    fun loadedOccasionFillsFormAndStopsLoading() {
        val state = loading.withLoadResult(Result.success(job))

        assertFalse(state.isLoading)
        assertNull(state.loadError)
        assertEquals("New job", state.title)
        assertEquals("💼", state.emoji)
        assertEquals(1_000L, state.fromDateMillis)
        assertEquals(2_000L, state.toDateMillis)
        assertEquals(7, state.occasionId)
    }

    @Test
    fun missingOccasionGivesNotFoundError() {
        val state = loading.withLoadResult(Result.success(null))

        assertFalse(state.isLoading)
        assertEquals(OCCASION_NOT_FOUND, state.loadError)
        assertNull(state.occasionId)
    }

    @Test
    fun failedReadGivesLoadError() {
        val state = loading.withLoadResult(Result.failure(IllegalStateException("db")))

        assertFalse(state.isLoading)
        assertEquals(LOAD_OCCASION_ERROR, state.loadError)
    }

    @Test
    fun emptyOrBlankTitleIsRejected() {
        assertEquals(TITLE_REQUIRED, validateTitle(""))
        assertEquals(TITLE_REQUIRED, validateTitle("   "))
    }

    @Test
    fun nonBlankTitleIsAccepted() {
        assertNull(validateTitle("Birthday"))
        assertNull(validateTitle("  Birthday  "))
    }

    @Test
    fun ageStatsKeepSecondsAsLongOver68Years() {
        val utc = TimeZone.UTC
        val from = LocalDate(1950, 1, 1).atStartOfDayIn(utc).toEpochMilliseconds()
        val to = LocalDate(2025, 1, 1).atStartOfDayIn(utc).toEpochMilliseconds()

        val stats = DateCalculator.difference(from, to, utc).toAgeStats()

        assertEquals(75, stats.years)
        assertEquals(900, stats.months)
        assertEquals(27_394, stats.days)
        assertEquals(2_366_841_600L, stats.seconds)
    }

    @Test
    fun dateTextsFollowDateMillis() {
        val state = CalcularUiState(fromDateMillis = 1_000L, toDateMillis = null).withDateTexts()

        assertEquals(1_000L.toFullDateString(), state.fromDateText)
        assertNull(state.toDateText)
    }

    @Test
    fun loadedOccasionGetsDateTexts() {
        val state = loading.withLoadResult(Result.success(job)).withDateTexts()

        assertEquals(1_000L.toFullDateString(), state.fromDateText)
        assertEquals(2_000L.toFullDateString(), state.toDateText)
    }
}
