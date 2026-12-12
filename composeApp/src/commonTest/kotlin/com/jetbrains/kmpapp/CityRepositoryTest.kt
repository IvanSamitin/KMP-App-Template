package com.jetbrains.kmpapp

import com.jetbrains.kmpapp.data.dto.CalendarDto
import com.jetbrains.kmpapp.data.dto.getCalendarDate
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.City
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json

class CityRepositoryTest {

    @Test
    fun testGetCityParsesLaravelDataWrapperWithTwoCities() = runTest {
        val jsonResponse = """
            {
                "data": [
                    {
                        "id": 1,
                        "name": "Москва",
                        "latitude": 55.75,
                        "longitude": 37.61,
                        "created_at": "2023-01-01T00:00:00",
                        "updated_at": "2023-01-01T00:00:00"
                    },
                    {
                        "id": 2,
                        "name": "Санкт-Петербург",
                        "latitude": 59.93,
                        "longitude": 30.31,
                        "created_at": "2023-01-01T00:00:00",
                        "updated_at": "2023-01-01T00:00:00"
                    }
                ]
            }
        """.trimIndent()

        val mockEngine = MockEngine { _ ->
            respond(
                content = jsonResponse,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        prettyPrint = true
                    },
                )
            }
        }

        val api = CinemaApi(client)
        val result = api.getCity()

        assertTrue(result is Result.Success)
        val cities = result.data
        assertEquals(2, cities.size)
        assertEquals(1, cities[0].id)
        assertEquals("Москва", cities[0].name)
        assertEquals(2, cities[1].id)
        assertEquals("Санкт-Петербург", cities[1].name)
    }

    @Test
    fun testCalendarDtoParsesDateWithoutTime() {
        val dto = CalendarDto(isSelected = true, date = "2026-12-11")
        val calendarDate = dto.getCalendarDate()

        assertEquals(11, calendarDate.date)
        assertEquals(12, calendarDate.month)
        assertEquals(2026, calendarDate.year)
        assertTrue(calendarDate.isSelected)
    }

    @Test
    fun testGetCinemasParsesLatitudeAndLongitude() = runTest {
        val jsonResponse = """
            {
                "data": [
                    {
                        "name": "Кинчик",
                        "address": "ул. Ленина",
                        "city": "Москва",
                        "contactNumber": "123",
                        "workingHours": "10-22",
                        "latitude": 55.75,
                        "longitude": 37.61
                    }
                ]
            }
        """.trimIndent()

        val mockEngine = MockEngine { _ ->
            respond(
                content = jsonResponse,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        prettyPrint = true
                    },
                )
            }
        }

        val api = CinemaApi(client)
        val result = api.getCinemas(1)

        assertTrue(result is Result.Success)
        val cinemas = result.data
        assertEquals(1, cinemas.size)
        assertEquals(55.75, cinemas[0].latitude, 0.001)
        assertEquals(37.61, cinemas[0].longitude, 0.001)
    }

    @Test
    fun testCityModelStoresAndRetrievesIdAndName() {
        val city1 = City(id = 1, name = "Москва", latitude = 55.75, longitude = 37.61)
        val city2 = City(id = 2, name = "Санкт-Петербург", latitude = 59.93, longitude = 30.31)

        assertEquals(1, city1.id)
        assertEquals("Москва", city1.name)
        assertEquals(2, city2.id)
        assertEquals("Санкт-Петербург", city2.name)
    }
}
