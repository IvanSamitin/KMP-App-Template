package com.jetbrains.kmpapp.data.network

import com.jetbrains.kmpapp.data.dto.CalendarDto
import com.jetbrains.kmpapp.data.dto.PaymentDto
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.Cinema
import com.jetbrains.kmpapp.domain.model.City
import com.jetbrains.kmpapp.domain.model.Order
import com.jetbrains.kmpapp.domain.model.Schedule
import com.jetbrains.kmpapp.domain.model.ScheduleResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class CinemaApi(private val client: HttpClient) {

    suspend fun getCity(): Result<List<City>, DataError> {
        return safeCall {
            client.get("$BASE_URL/city").body<List<City>>()
        }
    }

    suspend fun getSchedule(cityId: Int, date: String): Result<List<Schedule>, DataError> {
        return safeCall {
            val test = client.get("$BASE_URL/schedule") {
                parameter("city", cityId)
                parameter("date", "2023-01-01")
            }
            println(test)

            val response = test.body<ScheduleResponse>()

            response.data
        }
    }

    suspend fun getCalendar(): Result<List<CalendarDto>, DataError> {
        return safeCall { client.get("$BASE_URL/calendar").body<List<CalendarDto>>() }
    }

    suspend fun getOrder(): Result<List<Order>, DataError> {
        return safeCall { client.get("$BASE_URL/order").body<List<Order>>() }
    }

    suspend fun getCinemas(city: String): Result<List<Cinema>, DataError> {
        return safeCall {
            client.get("$BASE_URL/cinema") {
                parameter("city", city)
            }.body<List<Cinema>>()
        }
    }

    suspend fun getCities(cityId: Int): Result<City, DataError> {
        return safeCall {
            client.get("$BASE_URL/cinema") {
                parameter("city", cityId)
            }.body<City>()
        }
    }

    suspend fun payment(paymentDto: PaymentDto): Result<Order, DataError> {
        return safeCall {
            client.post("$BASE_URL/order") {
                contentType(ContentType.Application.Json)
                setBody(paymentDto)

            }.body<Order>()
        }
    }

    private suspend fun <T> safeCall(apiCall: suspend () -> T): Result<T, DataError> {
        return try {
            Result.Success(apiCall())
        } catch (e: Exception) {
            Result.Error(DataError.Network.NO_INTERNET)
        }
    }


    companion object Companion {
        private const val BASE_URL = "http://192.168.1.141:8000/api"
    }
}
