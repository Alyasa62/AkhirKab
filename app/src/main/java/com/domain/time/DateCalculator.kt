package com.domain.time

import kotlinx.datetime.DateTimePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.periodUntil
import kotlinx.datetime.until

/**
 * The time between two moments: a calendar period (years, months, days, ...)
 * plus running totals in each unit.
 */
data class DateDifference(
    val period: DateTimePeriod,
    val totalMonths: Int,
    val totalWeeks: Int,
    val totalDays: Int,
    val totalHours: Int,
    val totalMinutes: Int,
    val totalSeconds: Long
)

/**
 * The single place for date maths in the app. Pure: the caller passes the
 * time zone and, for "time since", the current moment.
 */
object DateCalculator {

    fun difference(
        fromMillis: Long,
        toMillis: Long,
        timeZone: TimeZone
    ): DateDifference {
        val from = Instant.fromEpochMilliseconds(fromMillis)
        val to = Instant.fromEpochMilliseconds(toMillis)

        return DateDifference(
            period = from.periodUntil(to, timeZone),
            totalMonths = from.until(to, DateTimeUnit.MONTH, timeZone).toInt(),
            totalWeeks = from.until(to, DateTimeUnit.WEEK, timeZone).toInt(),
            totalDays = from.until(to, DateTimeUnit.DAY, timeZone).toInt(),
            totalHours = from.until(to, DateTimeUnit.HOUR, timeZone).toInt(),
            totalMinutes = from.until(to, DateTimeUnit.MINUTE, timeZone).toInt(),
            totalSeconds = from.until(to, DateTimeUnit.SECOND, timeZone)
        )
    }

    fun periodSince(
        fromMillis: Long,
        now: Instant,
        timeZone: TimeZone
    ): DateTimePeriod =
        Instant.fromEpochMilliseconds(fromMillis).periodUntil(now, timeZone)
}
