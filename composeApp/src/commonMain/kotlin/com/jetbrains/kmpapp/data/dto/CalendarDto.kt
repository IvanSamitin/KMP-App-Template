package com.jetbrains.kmpapp.data.dto

import com.jetbrains.kmpapp.domain.model.CalendarDate
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import kotlinx.serialization.Serializable

@Serializable
data class CalendarDto(val isSelected: Boolean, val date: String)

fun CalendarDto.getCalendarDate(): CalendarDate {
    val localDate = try {
        if (date.contains('T')) {
            LocalDateTime.parse(date).date
        } else {
            LocalDate.parse(date)
        }
    } catch (_: Exception) {
        LocalDate.parse(date.substringBefore('T'))
    }

    return CalendarDate(
        date = localDate.day,
        dayOfWeek = localDate.dayOfWeek.isoDayNumber,
        year = localDate.year,
        month = localDate.month.number,
        isSelected = isSelected,
    )
}
