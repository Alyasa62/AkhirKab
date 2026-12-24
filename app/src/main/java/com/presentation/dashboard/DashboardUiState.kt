package com.presentation.dashboard

import com.domain.model.Occasion
import com.domain.time.DateCalculator
import com.presentation.util.toFormattedDateString
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone

data class DashboardUiState(
    val cards: List<OccasionCardUi> = emptyList(),
    val isLoading: Boolean = false,
    val isEmpty: Boolean = false,
    val loadError: String? = null,
    val userMessage: String? = null,
    val isDatePickerDialogOpen: Boolean = false,
    val selectedOccasion: Occasion? = null
)

/** Ready-to-show values for one Dashboard card. */
data class OccasionCardUi(
    val occasion: Occasion,
    val dateText: String?,
    val years: Int,
    val months: Int,
    val days: Int
)

internal const val LOAD_OCCASIONS_ERROR = "Couldn't load your occasions."
internal const val UPDATE_DATE_ERROR = "Couldn't update the date. Please try again."

internal fun Occasion.toCardUi(now: Instant, timeZone: TimeZone): OccasionCardUi {
    val period = dateMillis?.let { DateCalculator.periodSince(it, now, timeZone) }
    return OccasionCardUi(
        occasion = this,
        dateText = dateMillis?.toFormattedDateString(),
        years = period?.years ?: 0,
        months = period?.months ?: 0,
        days = period?.days ?: 0
    )
}

internal fun DashboardUiState.withOccasionsResult(
    result: Result<List<Occasion>>,
    now: Instant,
    timeZone: TimeZone
): DashboardUiState = result.fold(
    onSuccess = { occasions ->
        copy(
            cards = occasions.map { it.toCardUi(now, timeZone) },
            isLoading = false,
            isEmpty = occasions.isEmpty(),
            loadError = null
        )
    },
    onFailure = {
        copy(
            cards = emptyList(),
            isLoading = false,
            isEmpty = false,
            loadError = LOAD_OCCASIONS_ERROR
        )
    }
)
