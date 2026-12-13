package com.jetbrains.kmpapp

import com.jetbrains.kmpapp.data.dto.CalendarDto
import com.jetbrains.kmpapp.data.dto.getCalendarDate
import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.data.repository.CityRepository
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.filterScheduleByCinemaId
import com.jetbrains.kmpapp.domain.model.Cinema
import com.jetbrains.kmpapp.domain.model.CinemaSchedule
import com.jetbrains.kmpapp.domain.model.City
import com.jetbrains.kmpapp.domain.model.Movie
import com.jetbrains.kmpapp.domain.model.Schedule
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
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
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
                        "id": 3,
                        "name": "Кинчик",
                        "address": "ул. Ленина",
                        "city": "Москва",
                        "contactNumber": "123",
                        "workingHours": "10-22",
                        "cityId": 1,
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
        assertEquals(3, cinemas[0].id)
        assertEquals(1, cinemas[0].cityId)
        assertEquals(55.75, cinemas[0].latitude, 0.001)
        assertEquals(37.61, cinemas[0].longitude, 0.001)
    }

    @Test
    fun testFilterScheduleByCinemaIdKeepsOnlySelectedCinema() {
        val cinema1 = Cinema(
            id = 1,
            name = "Кино на Арбате",
            address = "ул. Арбат, 1",
            workingHours = "09:00 - 23:00",
            contactNumber = "+7 (900) 000-00-01",
            cityId = 1,
            city = "Москва",
            latitude = 55.75,
            longitude = 37.61,
        )
        val cinema2 = Cinema(
            id = 2,
            name = "Кино на Тверской",
            address = "ул. Тверская, 2",
            workingHours = "09:00 - 23:00",
            contactNumber = "+7 (900) 000-00-02",
            cityId = 1,
            city = "Москва",
            latitude = 55.76,
            longitude = 37.62,
        )
        val schedule = Schedule(
            date = "2025-01-01",
            movie = Movie(
                image = "",
                name = "Фильм",
                description = "",
                age = "12+",
                year = 2025,
                genres = emptyList(),
                countries = emptyList(),
            ),
            listCinemaSchedule = listOf(
                CinemaSchedule(cinemaId = 1, cinema = cinema1, listHallSchedule = emptyList()),
                CinemaSchedule(cinemaId = 2, cinema = cinema2, listHallSchedule = emptyList()),
            ),
        )

        val filtered = filterScheduleByCinemaId(schedule, 1)
        assertEquals(listOf(1), filtered.map { it.cinemaId })

        val unfiltered = filterScheduleByCinemaId(schedule, null)
        assertEquals(2, unfiltered.size)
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

    @Test
    fun testLegacyCityMigrationWithSingleMatchAndDelayedCatalog() = runTest {
        val mockEngine = MockEngine { _ ->
            respond(
                content = """{"data": []}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    },
                )
            }
        }

        val catalog = listOf(
            City(id = 1, name = "Москва"),
            City(id = 2, name = "Санкт-Петербург"),
        )

        val fakePrefs = FakePreferencesDataSource()
        fakePrefs.setLegacyCity("Москва")

        val repository = CityRepository(CinemaApi(client), fakePrefs)
        val matched = repository.tryMigrateLegacyCity(catalog, "Москва")

        assertEquals(1, matched?.id)
        assertEquals("Москва", matched?.name)
    }

    @Test
    fun testLegacyCityMigrationClearsWhenNoMatchFound() = runTest {
        val mockEngine = MockEngine { _ ->
            respond(
                content = """{"data": []}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    },
                )
            }
        }

        val catalog = listOf(
            City(id = 1, name = "Москва"),
        )

        val fakePrefs = FakePreferencesDataSource()
        fakePrefs.setLegacyCity("НеизвестныйГород")

        val repository = CityRepository(CinemaApi(client), fakePrefs)
        val matched = repository.tryMigrateLegacyCity(catalog, "НеизвестныйГород")

        assertNull(matched)
    }
}

private class FakePreferencesDataSource :
    PreferencesDataSource(
        dataStore = FakeDataStore(),
    ) {
    private var savedCity: City? = null

    fun setLegacyCity(cityName: String) {
        savedCity = City(id = -1, name = cityName)
    }

    override suspend fun saveCity(city: City) {
        savedCity = city
    }

    override suspend fun clearLegacyCity() {
        savedCity = null
    }

    override fun getCity(): Flow<City?> = flowOf(savedCity)
}

private class FakeDataStore : androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences> {
    override val data: Flow<androidx.datastore.preferences.core.Preferences>
        get() = flowOf(androidx.datastore.preferences.core.emptyPreferences())

    override suspend fun updateData(
        transform:
        suspend (t: androidx.datastore.preferences.core.Preferences) -> androidx.datastore.preferences.core.Preferences,
    ): androidx.datastore.preferences.core.Preferences = androidx.datastore.preferences.core.emptyPreferences()
}
