package com.jetbrains.kmpapp.data.network

import com.jetbrains.kmpapp.AppConfig
import com.jetbrains.kmpapp.data.dto.CalendarDto
import com.jetbrains.kmpapp.data.dto.PaymentDto
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.Cinema
import com.jetbrains.kmpapp.domain.model.City
import com.jetbrains.kmpapp.domain.model.DataResponse
import com.jetbrains.kmpapp.domain.model.Order
import com.jetbrains.kmpapp.domain.model.Schedule
import com.jetbrains.kmpapp.domain.model.Session
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.io.IOException

class CinemaApi(private val client: HttpClient) {

    suspend fun getCity(): Result<List<City>, DataError> = safeCall {
        client.get("${AppConfig.BASE_URL}/city").body<DataResponse<List<City>>>().data
    }

    suspend fun getSchedule(cityId: Int, date: String): Result<List<Schedule>, DataError> = safeCall {
        client.get("${AppConfig.BASE_URL}/schedule") {
            parameter("city", cityId)
            parameter("date", date)
        }.body<DataResponse<List<Schedule>>>().data
    }

    suspend fun getCalendar(cityId: Int): Result<List<CalendarDto>, DataError> = safeCall {
        client.get("${AppConfig.BASE_URL}/calendar") {
            parameter("city", cityId)
        }.body<DataResponse<List<CalendarDto>>>().data
    }

    suspend fun getOrder(): Result<List<Order>, DataError> = safeCall {
        client.get("${AppConfig.BASE_URL}/order").body<DataResponse<List<Order>>>().data
    }

    suspend fun getCinemas(cityId: Int): Result<List<Cinema>, DataError> = safeCall {
        client.get("${AppConfig.BASE_URL}/cinema") {
            parameter("city", cityId)
        }.body<DataResponse<List<Cinema>>>().data
    }

    suspend fun getSession(sessionId: Int): Result<Session, DataError> = safeCall {
        client.get("${AppConfig.BASE_URL}/session/$sessionId").body<DataResponse<Session>>().data
    }

    suspend fun getCities(cityId: Int): Result<City, DataError> = safeCall {
        client.get("${AppConfig.BASE_URL}/cinema") {
            parameter("city", cityId)
        }.body<City>()
    }

    suspend fun payment(paymentDto: PaymentDto): Result<Order, DataError> = safeCall {
        client.post("${AppConfig.BASE_URL}/order") {
            contentType(ContentType.Application.Json)
            setBody(paymentDto)
        }.body<Order>()
    }

    private suspend fun <T> safeCall(apiCall: suspend () -> T): Result<T, DataError> = try {
        Result.Success(apiCall())
    } catch (e: ResponseException) {
        Result.Error(e.response.status.toNetworkError())
    } catch (e: IOException) {
        Result.Error(DataError.Network.NO_INTERNET)
    } catch (e: Exception) {
        Result.Error(DataError.Network.UNKNOWN)
    }

    private fun HttpStatusCode.toNetworkError(): DataError.Network = when (value) {
        HttpStatusCode.NotFound.value -> DataError.Network.NOT_FOUND
        in 500..599 -> DataError.Network.SERVER_ERROR
        else -> DataError.Network.UNKNOWN
    }
}
