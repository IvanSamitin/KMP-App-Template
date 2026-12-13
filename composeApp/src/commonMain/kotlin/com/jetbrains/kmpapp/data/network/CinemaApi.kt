package com.jetbrains.kmpapp.data.network

import com.jetbrains.kmpapp.AppConfig
import com.jetbrains.kmpapp.data.dto.AuthErrorDto
import com.jetbrains.kmpapp.data.dto.CalendarDto
import com.jetbrains.kmpapp.data.dto.LoginRequestDto
import com.jetbrains.kmpapp.data.dto.LogoutMessageDto
import com.jetbrains.kmpapp.data.dto.PaymentDto
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.AuthSession
import com.jetbrains.kmpapp.domain.model.Cinema
import com.jetbrains.kmpapp.domain.model.City
import com.jetbrains.kmpapp.domain.model.DataResponse
import com.jetbrains.kmpapp.domain.model.Order
import com.jetbrains.kmpapp.domain.model.Schedule
import com.jetbrains.kmpapp.domain.model.Session
import com.jetbrains.kmpapp.domain.model.User
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.auth.AuthCircuitBreaker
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

    // KINO-17: вход по имени пользователя. 401 — неверные данные (не «нет сети»),
    // 422 — ошибки полей из корня ответа.
    suspend fun login(name: String, password: String): Result<AuthSession, DataError> = try {
        val response = client.post("${AppConfig.BASE_URL}/auth/login") {
            // Вход не должен обрабатываться плагином Auth: 401 здесь —
            // неверные данные, а не повод повторять запрос с токеном.
            attributes.put(AuthCircuitBreaker, Unit)
            contentType(ContentType.Application.Json)
            setBody(LoginRequestDto(name = name, password = password))
        }
        Result.Success(response.body<DataResponse<AuthSession>>().data)
    } catch (e: ResponseException) {
        when (e.response.status.value) {
            HttpStatusCode.Unauthorized.value -> Result.Error(DataError.Network.INVALID_CREDENTIALS)
            HttpStatusCode.UnprocessableEntity.value -> Result.Error(
                runCatching { e.response.body<AuthErrorDto>() }
                    .map { DataError.Validation(message = it.message, fieldErrors = it.errors) }
                    .getOrElse { DataError.Validation(message = null) },
            )

            else -> Result.Error(e.response.status.toNetworkError())
        }
    } catch (e: IOException) {
        Result.Error(DataError.Network.NO_INTERNET)
    } catch (e: Exception) {
        Result.Error(DataError.Network.UNKNOWN)
    }

    suspend fun me(): Result<User, DataError> = safeCall {
        client.get("${AppConfig.BASE_URL}/auth/me").body<DataResponse<User>>().data
    }

    suspend fun logout(): Result<String, DataError> = safeCall {
        client.post("${AppConfig.BASE_URL}/auth/logout").body<DataResponse<LogoutMessageDto>>().data.message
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
        HttpStatusCode.Unauthorized.value -> DataError.Network.UNAUTHORIZED
        in 500..599 -> DataError.Network.SERVER_ERROR
        else -> DataError.Network.UNKNOWN
    }
}
