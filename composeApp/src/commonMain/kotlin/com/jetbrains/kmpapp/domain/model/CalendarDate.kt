package com.jetbrains.kmpapp.domain.model

import kotlinx.datetime.LocalDate


data class CalendarDate(
    val isSelected: Boolean,
    val date: Int,
    val dayOfWeek: Int,
    val year: Int,
    val month: Int
)

fun CalendarDate.fullDate(): LocalDate {
    return LocalDate(year, month, date)
}


