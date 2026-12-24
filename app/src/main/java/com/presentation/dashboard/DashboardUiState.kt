package com.presentation.dashboard

import com.domain.model.Occasion

data class DashboardUiState(
    val occasions: List<Occasion> = emptyList(),
    val isLoading: Boolean = false,
    val isEmpty: Boolean = false,
    val loadError: String? = null,
    val userMessage: String? = null,
    val isDatePickerDialogOpen: Boolean = false,
    val selectedOccasion: Occasion? = null
)

internal const val LOAD_OCCASIONS_ERROR = "Couldn't load your occasions."
internal const val UPDATE_DATE_ERROR = "Couldn't update the date. Please try again."

internal fun DashboardUiState.withOccasionsResult(
    result: Result<List<Occasion>>
): DashboardUiState = result.fold(
    onSuccess = { occasions ->
        copy(
            occasions = occasions,
            isLoading = false,
            isEmpty = occasions.isEmpty(),
            loadError = null
        )
    },
    onFailure = {
        copy(
            occasions = emptyList(),
            isLoading = false,
            isEmpty = false,
            loadError = LOAD_OCCASIONS_ERROR
        )
    }
)
