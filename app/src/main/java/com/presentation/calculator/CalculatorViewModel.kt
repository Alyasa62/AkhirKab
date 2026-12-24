package com.presentation.calculator

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.data.local.OccasionDao
import com.data.local.OccasionDatabase
import com.data.local.OccasionEntity
import com.domain.model.Occasion
import com.domain.repository.OccasionRepository
import com.domain.time.DateCalculator
import com.presentation.navigation.Route
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone

class CalculatorViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: OccasionRepository,
) : ViewModel() {


    val occasionId = savedStateHandle.toRoute<Route.CalculatorScreen>().id
    private val _uiState = MutableStateFlow(CalcularUiState(isLoading = occasionId != null))
    val uiState: StateFlow<CalcularUiState> = _uiState.asStateFlow()

    private val _event = Channel<CalculatorEvent>()
    val event = _event.receiveAsFlow()

    init {
        getOccasion()
    }

    fun onAction(action: CalculatorAction) {
        when (action) {
            CalculatorAction.ShowEmojiPicker -> {
                _uiState.update { it.copy(isEmojiPickerDialogOpen = true) }
            }

            CalculatorAction.DismissEmojiPicker -> {
                _uiState.update { it.copy(isEmojiPickerDialogOpen = false) }
            }

            is CalculatorAction.SetEmoji -> {
                _uiState.update { it.copy(emoji = action.emoji, isEmojiPickerDialogOpen = false) }
            }

            is CalculatorAction.EmojiSelected -> {
                _uiState.update { it.copy(emoji = action.emoji, isEmojiPickerDialogOpen = false) }
            }

            is CalculatorAction.ShowDatePicker -> {
                _uiState.update {
                    it.copy(
                        isDatePickerDialogOpen = true,
                        activeDateField = action.dateField,
                    )
                }
            }
            CalculatorAction.DeleteOccasion -> {
                deleteOccasion()
            }


            CalculatorAction.DismissDatePicker -> {
                _uiState.update { it.copy(isDatePickerDialogOpen = false) }
            }

            is CalculatorAction.DateSelected -> {
                _uiState.update { currentState ->
                    when (currentState.activeDateField) {
                        DateField.FROM -> currentState.copy(fromDateMillis = action.millis, isDatePickerDialogOpen = false)
                        DateField.TO -> currentState.copy(toDateMillis = action.millis, isDatePickerDialogOpen = false)
                    }.withDateTexts()
                }
                calculateStats()
            }
            is CalculatorAction.SetTitle -> {
                _uiState.update { it.copy(title = action.title, titleError = null) }

            }
            CalculatorAction.SaveOccasion -> {
                saveOccasion()
            }
        }
    }

    private fun saveOccasion() {
        val titleError = validateTitle(_uiState.value.title)
        if (titleError != null) {
            _uiState.update { it.copy(titleError = titleError) }
            return
        }
        viewModelScope.launch {
            val occasion = Occasion(
                id = occasionId,
                title = _uiState.value.title,
                dateMillis = _uiState.value.fromDateMillis,
                endDateMillis = _uiState.value.toDateMillis,
                emoji = _uiState.value.emoji
            )
            try {
                repository.upsertOccasion(occasion)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _event.send(CalculatorEvent.ShowToast(SAVE_ERROR))
                return@launch
            }
            _event.send(CalculatorEvent.ShowToast("Saved successfully!"))
            _event.send(CalculatorEvent.NavigateToDashboardScreen)

        }
    }

    private fun getOccasion() {
        viewModelScope.launch {
            if (occasionId == null) return@launch
            val result = try {
                Result.success(repository.getOccasionById(occasionId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
            _uiState.update { it.withLoadResult(result).withDateTexts() }
            calculateStats()
        }
    }



    private fun deleteOccasion() {
        viewModelScope.launch {
            if (occasionId == null) return@launch
            try {
                repository.deleteOccasion(occasionId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _event.send(CalculatorEvent.ShowToast(DELETE_ERROR))
                return@launch
            }
            _event.send(CalculatorEvent.ShowToast("Deleted successfully!"))
            _event.send(CalculatorEvent.NavigateToDashboardScreen)
        }
    }
    private fun calculateStats() {
        val timeZone = TimeZone.currentSystemDefault()
        val fromMillis = _uiState.value.fromDateMillis
        val toMillis = _uiState.value.toDateMillis

        if (fromMillis == null || toMillis == null) {
            return
        }

        val difference = DateCalculator.difference(fromMillis, toMillis, timeZone)

        _uiState.update {
            it.copy(
                period = difference.period,
                ageStats = difference.toAgeStats()
            )
        }
    }
}
