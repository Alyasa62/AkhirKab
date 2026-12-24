package com.presentation.dashboard

import com.domain.model.Occasion
import com.presentation.util.toFormattedDateString
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardUiStateTest {

    private val utc = TimeZone.UTC
    private val now = LocalDate(2025, 3, 20).atStartOfDayIn(utc)
    private val loading = DashboardUiState(isLoading = true)

    private val birthdayMillis = LocalDate(2000, 1, 15).atStartOfDayIn(utc).toEpochMilliseconds()

    private val birthday = Occasion(
        id = 1,
        title = "Birthday",
        dateMillis = birthdayMillis,
        endDateMillis = null,
        emoji = "🎂"
    )

    private val noDate = birthday.copy(id = 2, title = "Someday", dateMillis = null)

    private fun DashboardUiState.load(result: Result<List<Occasion>>) =
        withOccasionsResult(result, now, utc)

    @Test
    fun loadedOccasionsGiveContentState() {
        val state = loading.load(Result.success(listOf(birthday)))

        assertFalse(state.isLoading)
        assertFalse(state.isEmpty)
        assertNull(state.loadError)
        assertEquals(listOf(birthday), state.cards.map { it.occasion })
    }

    @Test
    fun cardHasReadyAgeValuesAndDateText() {
        val card = loading.load(Result.success(listOf(birthday))).cards.single()

        assertEquals(25, card.years)
        assertEquals(2, card.months)
        assertEquals(5, card.days)
        assertEquals(birthdayMillis.toFormattedDateString(), card.dateText)
    }

    @Test
    fun cardWithoutDateShowsZerosAndNoDateText() {
        val card = loading.load(Result.success(listOf(noDate))).cards.single()

        assertEquals(0, card.years)
        assertEquals(0, card.months)
        assertEquals(0, card.days)
        assertNull(card.dateText)
    }

    @Test
    fun emptyListGivesEmptyState() {
        val state = loading.load(Result.success(emptyList()))

        assertFalse(state.isLoading)
        assertTrue(state.isEmpty)
        assertNull(state.loadError)
    }

    @Test
    fun failedLoadGivesErrorStateNotEmptyState() {
        val state = loading.load(Result.failure(IllegalStateException("db")))

        assertFalse(state.isLoading)
        assertFalse(state.isEmpty)
        assertEquals(LOAD_OCCASIONS_ERROR, state.loadError)
        assertTrue(state.cards.isEmpty())
    }

    @Test
    fun successfulLoadClearsEarlierError() {
        val failed = loading.load(Result.failure(IllegalStateException("db")))

        val state = failed.load(Result.success(listOf(birthday)))

        assertNull(state.loadError)
        assertEquals(1, state.cards.size)
    }

    @Test
    fun loadResultKeepsDialogAndMessageState() {
        val before = loading.copy(
            isDatePickerDialogOpen = true,
            selectedOccasion = birthday,
            userMessage = UPDATE_DATE_ERROR
        )

        val state = before.load(Result.success(listOf(birthday)))

        assertTrue(state.isDatePickerDialogOpen)
        assertEquals(birthday, state.selectedOccasion)
        assertEquals(UPDATE_DATE_ERROR, state.userMessage)
    }
}
