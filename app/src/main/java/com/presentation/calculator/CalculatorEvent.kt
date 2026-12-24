package com.presentation.calculator

sealed interface CalculatorEvent {
    data class ShowToast(val message: String) : CalculatorEvent
    data object NavigateToDashboardScreen : CalculatorEvent

}

internal const val SAVE_ERROR = "Couldn't save. Please try again."
internal const val DELETE_ERROR = "Couldn't delete. Please try again."
