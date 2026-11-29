package com.jetbrains.kmpapp.data.dto

import com.jetbrains.kmpapp.domain.model.CalendarDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import kotlinx.serialization.Serializable

@Serializable
data class CalendarDto(
    val isSelected: Boolean,
    val date: String
)

fun CalendarDto.getCalendarDate(): CalendarDate {


    val stringAsDateTime = LocalDateTime.parse(date)

    return CalendarDate(
        date = stringAsDateTime.day,
        dayOfWeek = stringAsDateTime.dayOfWeek.isoDayNumber,
        year = stringAsDateTime.year,
        month = stringAsDateTime.month.number,
        isSelected = isSelected
    )
}