package com.presentation.dashboard

import com.domain.model.Occasion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardUiStateTest {

    private val loading = DashboardUiState(isLoading = true)

    private val birthday = Occasion(
        id = 1,
        title = "Birthday",
        dateMillis = 0L,
        endDateMillis = null,
        emoji = "🎂"
    )

    @Test
    fun loadedOccasionsGiveContentState() {
        val state = loading.withOccasionsResult(Result.success(listOf(birthday)))

        assertFalse(state.isLoading)
        assertFalse(state.isEmpty)
        assertNull(state.loadError)
        assertEquals(listOf(birthday), state.occasions)
    }

    @Test
    fun emptyListGivesEmptyState() {
        val state = loading.withOccasionsResult(Result.success(emptyList()))

        assertFalse(state.isLoading)
        assertTrue(state.isEmpty)
        assertNull(state.loadError)
    }

    @Test
    fun failedLoadGivesErrorStateNotEmptyState() {
        val state = loading.withOccasionsResult(Result.failure(IllegalStateException("db")))

        assertFalse(state.isLoading)
        assertFalse(state.isEmpty)
        assertEquals(LOAD_OCCASIONS_ERROR, state.loadError)
        assertTrue(state.occasions.isEmpty())
    }

    @Test
    fun successfulLoadClearsEarlierError() {
        val failed = loading.withOccasionsResult(Result.failure(IllegalStateException("db")))

        val state = failed.withOccasionsResult(Result.success(listOf(birthday)))

        assertNull(state.loadError)
        assertEquals(listOf(birthday), state.occasions)
    }

    @Test
    fun loadResultKeepsDialogAndMessageState() {
        val before = loading.copy(
            isDatePickerDialogOpen = true,
            selectedOccasion = birthday,
            userMessage = UPDATE_DATE_ERROR
        )

        val state = before.withOccasionsResult(Result.success(listOf(birthday)))

        assertTrue(state.isDatePickerDialogOpen)
        assertEquals(birthday, state.selectedOccasion)
        assertEquals(UPDATE_DATE_ERROR, state.userMessage)
    }
}
