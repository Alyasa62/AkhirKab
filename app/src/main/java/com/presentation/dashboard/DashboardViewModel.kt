package com.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.domain.model.Occasion
import com.domain.repository.OccasionRepository
import com.presentation.calculator.CalcularUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone

class DashboardViewModel(
    private val repository: OccasionRepository
): ViewModel(
) {


    private val _uiState = MutableStateFlow(DashboardUiState())

    private val occasionsResult = repository.getAllOccasions()
        .map { Result.success(it) }
        .catch { emit(Result.failure(it)) }

    val uiState = combine(
        _uiState,
        occasionsResult
    ) { state, result ->
        state.withOccasionsResult(
            result = result,
            now = Clock.System.now(),
            timeZone = TimeZone.currentSystemDefault()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = DashboardUiState(isLoading = true)
    )

    fun onAction(
        action: DashboardAction
    ) {
        when(action) {
           is DashboardAction.ShowDatePicker -> {
                _uiState.value = _uiState.value.copy(
                    isDatePickerDialogOpen = true,
                    selectedOccasion = action.occasion
                )
            }
            DashboardAction.DismissDatePicker -> {
                _uiState.value = _uiState.value.copy(
                    isDatePickerDialogOpen = false
                )
            }
            DashboardAction.NavigateBack -> {
                _uiState.value = _uiState.value.copy(
                    isDatePickerDialogOpen = false
                )
            }
            is DashboardAction.DateSelected -> {
                updateOccasions(action.date)
            }
            DashboardAction.UserMessageShown -> {
                _uiState.update { it.copy(userMessage = null) }
            }
        }

    }

    private fun updateOccasions(dateMillis: Long?) {
        viewModelScope.launch {
            uiState.value.selectedOccasion?.let {
                val updatedOccasion = it.copy(dateMillis = dateMillis)
                try {
                    repository.upsertOccasion(updatedOccasion)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _uiState.update { state -> state.copy(userMessage = UPDATE_DATE_ERROR) }
                }
            }

        }

    }

}