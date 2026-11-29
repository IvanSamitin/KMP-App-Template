package com.jetbrains.kmpapp.data.repository

import com.jetbrains.kmpapp.data.dto.getCalendarDate
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.CalendarDate


class CalendarRepository(
    private val api: CinemaApi
) {
//    suspend fun getCalendar(): Result<List<CalendarDate>, DataError> {
//
//        return try {
//            val res = calendars.map { it.getCalendarDate() }
//            Result.Success(res)
//        } catch (e: Exception) {
//            Result.Error(DataError.Network.SERVER_ERROR)
//        }
//    }

    suspend fun getCalendar(): Result<List<CalendarDate>, DataError> {
         val calendarDto = api.getCalendar()

        return when (calendarDto) {
            is Result.Success -> {
                Result.Success(calendarDto.data.map { it.getCalendarDate() })
            }

            is Result.Error -> {
                Result.Error(calendarDto.error)
            }
        }
    }

}