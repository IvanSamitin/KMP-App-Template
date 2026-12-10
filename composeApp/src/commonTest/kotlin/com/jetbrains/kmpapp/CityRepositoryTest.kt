package com.jetbrains.kmpapp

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
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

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

        val mockEngine = MockEngine { request ->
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
    fun testCityModelStoresAndRetrievesIdAndName() {
        val city1 = City(id = 1, name = "Москва", latitude = 55.75, longitude = 37.61)
        val city2 = City(id = 2, name = "Санкт-Петербург", latitude = 59.93, longitude = 30.31)

        assertEquals(1, city1.id)
        assertEquals("Москва", city1.name)
        assertEquals(2, city2.id)
        assertEquals("Санкт-Петербург", city2.name)
    }
}
