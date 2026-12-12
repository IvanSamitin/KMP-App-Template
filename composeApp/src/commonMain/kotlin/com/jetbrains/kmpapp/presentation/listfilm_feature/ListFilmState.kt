package com.jetbrains.kmpapp.presentation.listfilm_feature

import com.jetbrains.kmpapp.domain.model.CalendarDate
import com.jetbrains.kmpapp.domain.model.Cinema
import com.jetbrains.kmpapp.domain.model.City
import com.jetbrains.kmpapp.domain.model.Schedule

data class ListFilmState(

    val listSchedule: List<Schedule> = emptyList(),

    val listCities: List<City> = emptyList(),

    val listCinema: List<Cinema> = emptyList(),

    val selectedCinemaId: Int? = null,

    val selectedButton: TabType = TabType.TODAY,

    val listCalendarDate: List<CalendarDate> = emptyList(),

    val isCalendarOpen: Boolean = false,

    val isMenuOpen: Boolean = false,

    val isUserLogin: Boolean = false,

    val isLoading: Boolean = true,

    val city: String = "",

    val showCityPicker: Boolean = false,

    val showCinemaPicker: Boolean = false,

    val calendarLoading: Boolean = false,

)

enum class TabType {
    TODAY,
    TOMORROW,
    CALENDAR,
    ;

    companion object {
        fun fromIndex(index: Int): TabType = when (index) {
            0 -> TODAY
            1 -> TOMORROW
            2 -> CALENDAR
            else -> throw IllegalArgumentException("Invalid tab index: $index")
        }
    }

    val index: Int get() = ordinal
}
