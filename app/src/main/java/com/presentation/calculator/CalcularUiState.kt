package com.presentation.calculator

import com.domain.model.Occasion
import com.domain.time.DateDifference
import com.presentation.util.toFullDateString
import kotlinx.datetime.DateTimePeriod

data class CalcularUiState(

    val emoji: String = "🎂",
    val title: String = "",
    val isEmojiPickerDialogOpen: Boolean = false,
    val isDatePickerDialogOpen: Boolean = false,
    val fromDateMillis: Long? = null,
    val toDateMillis: Long? = null,
    val fromDateText: String? = null,
    val toDateText: String? = null,
    val activeDateField: DateField = DateField.FROM,
    val period: DateTimePeriod = DateTimePeriod(),
    val ageStats: AgeStats = AgeStats(),
    val occasionId: Int? = null,
    val isLoading: Boolean = false,
    val loadError: String? = null,
    val titleError: String? = null,

)

internal const val TITLE_REQUIRED = "Please enter a title."

internal fun validateTitle(title: String): String? =
    if (title.isBlank()) TITLE_REQUIRED else null

internal const val OCCASION_NOT_FOUND = "This occasion no longer exists."
internal const val LOAD_OCCASION_ERROR = "Couldn't load this occasion."

internal fun CalcularUiState.withLoadResult(result: Result<Occasion?>): CalcularUiState =
    result.fold(
        onSuccess = { occasion ->
            if (occasion == null) {
                copy(isLoading = false, loadError = OCCASION_NOT_FOUND)
            } else {
                copy(
                    isLoading = false,
                    loadError = null,
                    title = occasion.title,
                    emoji = occasion.emoji,
                    fromDateMillis = occasion.dateMillis,
                    toDateMillis = occasion.endDateMillis,
                    occasionId = occasion.id
                )
            }
        },
        onFailure = {
            copy(isLoading = false, loadError = LOAD_OCCASION_ERROR)
        }
    )

enum class DateField {
    FROM,
    TO
}

data class AgeStats(
    val years: Int = 0,
    val months: Int = 0,
    val weeks: Int = 0,
    val days: Int = 0,
    val hours: Int = 0,
    val minutes: Int = 0,
    val seconds: Long = 0L,
)

internal fun DateDifference.toAgeStats(): AgeStats = AgeStats(
    years = period.years,
    months = totalMonths,
    weeks = totalWeeks,
    days = totalDays,
    hours = totalHours,
    minutes = totalMinutes,
    seconds = totalSeconds
)

internal fun CalcularUiState.withDateTexts(): CalcularUiState = copy(
    fromDateText = fromDateMillis?.toFullDateString(),
    toDateText = toDateMillis?.toFullDateString()
)
