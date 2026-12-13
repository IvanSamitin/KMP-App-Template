package com.jetbrains.kmpapp

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.viewModelScope
import com.jetbrains.kmpapp.data.local.InMemoryCache
import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.data.repository.CalendarRepository
import com.jetbrains.kmpapp.data.repository.CinemaRepository
import com.jetbrains.kmpapp.data.repository.CityRepository
import com.jetbrains.kmpapp.data.repository.ScheduleRepository
import com.jetbrains.kmpapp.data.repository.UserRepository
import com.jetbrains.kmpapp.domain.model.City
import com.jetbrains.kmpapp.presentation.listfilm_feature.ListFilmAction
import com.jetbrains.kmpapp.presentation.listfilm_feature.ListFilmViewModel
import com.jetbrains.kmpapp.presentation.ui.util.UnauthorizedHandler
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

@OptIn(ExperimentalCoroutinesApi::class)
class ListFilmViewModelTest {

    private val mainDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun changeCityClearsCatalogAndRejectsCinemaFromPreviousCity() = runTest {
        val harness = ApiHarness()
        val prefs = InMemoryPreferences()
        prefs.saveCity(City(id = 1, name = "Москва"))
        val viewModel = harness.viewModel(prefs)
        backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }

        awaitUntil { viewModel.state.value.listCinema.size == 2 }
        val cinema11 = viewModel.state.value.listCinema.first { it.id == 11 }
        viewModel.onAction(ListFilmAction.ChangeCinema(cinema11))
        awaitUntil { viewModel.state.value.selectedCinemaId == 11 }

        // Задерживаем и запись города в DataStore, и ответ /cinema?city=2.
        prefs.saveCityGate = CompletableDeferred()
        viewModel.onAction(ListFilmAction.ChangeCity(City(id = 2, name = "Санкт-Петербург")))

        // Сразу после смены названия города каталог и выбор уже очищены,
        // хотя запись города в DataStore ещё не завершилась.
        assertEquals("Санкт-Петербург", viewModel.state.value.city)
        assertTrue(viewModel.state.value.listCinema.isEmpty())
        assertNull(viewModel.state.value.selectedCinemaId)

        // Кинотеатр 11 из предыдущего города выбрать нельзя.
        viewModel.onAction(ListFilmAction.ChangeCinema(cinema11))
        assertNull(viewModel.state.value.selectedCinemaId)

        prefs.saveCityGate?.complete(Unit)
        harness.cityBCinemasGate.complete(Unit)
        awaitUntil { viewModel.state.value.listCinema.map { it.id } == listOf(21) }
        val cinema21 = viewModel.state.value.listCinema.first()
        viewModel.onAction(ListFilmAction.ChangeCinema(cinema21))
        awaitUntil { viewModel.state.value.selectedCinemaId == 21 }
    }

    @Test
    fun selectedCinemaIdIsRestoredAfterViewModelRecreation() = runTest {
        val harness = ApiHarness()
        harness.cityBCinemasGate.complete(Unit)
        val prefs = InMemoryPreferences()
        prefs.saveCity(City(id = 1, name = "Москва"))

        val firstViewModel = harness.viewModel(prefs)
        val firstCollect = backgroundScope.launch(mainDispatcher) { firstViewModel.state.collect {} }
        awaitUntil { firstViewModel.state.value.listCinema.size == 2 }
        val cinema12 = firstViewModel.state.value.listCinema.first { it.id == 12 }
        firstViewModel.onAction(ListFilmAction.ChangeCinema(cinema12))
        // Ждём подтверждения выбора на экране и пересоздаём ViewModel сразу после него.
        awaitUntil { firstViewModel.state.value.selectedCinemaId == 12 }
        firstCollect.cancel()
        firstViewModel.viewModelScope.cancel()

        // Пересоздание экрана: новая ViewModel с тем же хранилищем.
        val secondViewModel = harness.viewModel(prefs)
        backgroundScope.launch(mainDispatcher) { secondViewModel.state.collect {} }
        awaitUntil {
            secondViewModel.state.value.selectedCinemaId == 12 &&
                secondViewModel.state.value.listCinema.size == 2
        }
        assertEquals(12, secondViewModel.state.value.selectedCinemaId)
    }

    @Test
    fun selectionIsConfirmedOnlyAfterPersistAndSurvivesImmediateRecreation() = runTest {
        val harness = ApiHarness()
        harness.cityBCinemasGate.complete(Unit)
        val prefs = InMemoryPreferences()
        prefs.saveCity(City(id = 1, name = "Москва"))

        val firstViewModel = harness.viewModel(prefs)
        val firstCollect = backgroundScope.launch(mainDispatcher) { firstViewModel.state.collect {} }
        awaitUntil { firstViewModel.state.value.listCinema.size == 2 }
        val cinema12 = firstViewModel.state.value.listCinema.first { it.id == 12 }

        // Запись выбранного ID задержана: выбор ещё не подтверждён в UI.
        prefs.saveCinemaGate = CompletableDeferred()
        firstViewModel.onAction(ListFilmAction.ChangeCinema(cinema12))
        assertNull(firstViewModel.state.value.selectedCinemaId)

        prefs.saveCinemaGate?.complete(Unit)
        awaitUntil { firstViewModel.state.value.selectedCinemaId == 12 }
        firstCollect.cancel()
        firstViewModel.viewModelScope.cancel()

        // Пересоздание сразу после подтверждения выбора на экране.
        val secondViewModel = harness.viewModel(prefs)
        backgroundScope.launch(mainDispatcher) { secondViewModel.state.collect {} }
        awaitUntil {
            secondViewModel.state.value.selectedCinemaId == 12 &&
                secondViewModel.state.value.listCinema.size == 2
        }
    }

    @Test
    fun cancelledPendingPersistDoesNotConfirmSelection() = runTest {
        val harness = ApiHarness()
        harness.cityBCinemasGate.complete(Unit)
        val prefs = InMemoryPreferences()
        prefs.saveCity(City(id = 1, name = "Москва"))

        val firstViewModel = harness.viewModel(prefs)
        val firstCollect = backgroundScope.launch(mainDispatcher) { firstViewModel.state.collect {} }
        awaitUntil { firstViewModel.state.value.listCinema.size == 2 }
        val cinema12 = firstViewModel.state.value.listCinema.first { it.id == 12 }

        // ViewModel уничтожается, пока запись ещё не завершилась.
        prefs.saveCinemaGate = CompletableDeferred()
        firstViewModel.onAction(ListFilmAction.ChangeCinema(cinema12))
        firstCollect.cancel()
        firstViewModel.viewModelScope.cancel()
        prefs.saveCinemaGate?.complete(Unit)

        assertNull(firstViewModel.state.value.selectedCinemaId)
        assertNull(prefs.getSelectedCinemaId().first())

        val secondViewModel = harness.viewModel(prefs)
        backgroundScope.launch(mainDispatcher) { secondViewModel.state.collect {} }
        awaitUntil { secondViewModel.state.value.listCinema.size == 2 }
        assertNull(secondViewModel.state.value.selectedCinemaId)
    }
}

private class ApiHarness {
    val cityBCinemasGate = CompletableDeferred<Unit>()

    private val engine = MockEngine { request ->
        val path = request.url.encodedPath
        val city = request.url.parameters["city"]
        val content = when {
            path.endsWith("/city") -> citiesJson
            path.endsWith("/cinema") && city == "2" -> {
                cityBCinemasGate.await()
                cinemasCityBJson
            }

            path.endsWith("/cinema") -> cinemasCityAJson
            path.endsWith("/schedule") && city == "2" -> scheduleCityBJson
            path.endsWith("/schedule") -> scheduleCityAJson
            else -> """{"data":[]}"""
        }
        respond(
            content = content,
            status = HttpStatusCode.OK,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }

    private val client = HttpClient(engine) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    fun viewModel(prefs: PreferencesDataSource): ListFilmViewModel {
        val api = CinemaApi(client)
        val cache = InMemoryCache()
        return ListFilmViewModel(
            scheduleRepository = ScheduleRepository(api, cache),
            cityRepository = CityRepository(api, prefs),
            userRepository = UserRepository(prefs, api, UnauthorizedHandler(prefs, HttpClient(engine))),
            calendarRepository = CalendarRepository(api),
            cinemaRepository = CinemaRepository(api, prefs, cache),
        )
    }
}

private class InMemoryPreferences : PreferencesDataSource(NoOpDataStore()) {
    private val city = MutableStateFlow<City?>(null)
    private val selectedCinemaId = MutableStateFlow<Int?>(null)

    var saveCityGate: CompletableDeferred<Unit>? = null
    var saveCinemaGate: CompletableDeferred<Unit>? = null

    override suspend fun saveCity(city: City) {
        saveCityGate?.await()
        this.city.value = city
        selectedCinemaId.value = null
    }

    override suspend fun clearLegacyCity() {
        city.value = null
        selectedCinemaId.value = null
    }

    override fun getCity(): Flow<City?> = city

    override fun getCityId(): Flow<Int?> = city.map { it?.id }

    override suspend fun saveSelectedCinemaId(cinemaId: Int?) {
        saveCinemaGate?.await()
        selectedCinemaId.value = cinemaId
    }

    override fun getSelectedCinemaId(): Flow<Int?> = selectedCinemaId

    override fun getIsLogin(): Flow<Boolean> = flowOf(false)
}

private class NoOpDataStore : DataStore<Preferences> {
    override val data: Flow<Preferences> = flowOf(emptyPreferences())

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        emptyPreferences()
}

private suspend fun awaitUntil(timeoutMillis: Long = 10_000, condition: suspend () -> Boolean) {
    withContext(Dispatchers.Default) {
        val start = TimeSource.Monotonic.markNow()
        while (!condition()) {
            if (start.elapsedNow() > timeoutMillis.milliseconds) {
                error("Condition was not met within $timeoutMillis ms")
            }
            delay(20)
        }
    }
}

private fun cinemaJson(id: Int, cityId: Int, cityName: String): String =
    """{"id":$id,"name":"Кинотеатр $id","address":"ул. Ленина, $id","workingHours":"09:00 - 23:00",""" +
        """"contactNumber":"+7 (900) 000-00-0$id","cityId":$cityId,"city":"$cityName",""" +
        """"latitude":55.7,"longitude":37.6}"""

private const val MOVIE_JSON =
    """{"image":"","name":"Фильм","description":"","age":"12+","year":2025,"genres":[],"countries":[]}"""

private val citiesJson =
    """{"data":[{"id":1,"name":"Москва"},{"id":2,"name":"Санкт-Петербург"}]}"""

private val cinemasCityAJson =
    """{"data":[${cinemaJson(11, 1, "Москва")},${cinemaJson(12, 1, "Москва")}]}"""

private val cinemasCityBJson =
    """{"data":[${cinemaJson(21, 2, "Санкт-Петербург")}]}"""

private val scheduleCityAJson =
    """{"data":[{"id":1,"date":"2025-01-01","movieId":1,"movie":$MOVIE_JSON,"listCinemaSchedule":[""" +
        """{"cinemaId":11,"cinema":${cinemaJson(11, 1, "Москва")},"listHallSchedule":[]},""" +
        """{"cinemaId":12,"cinema":${cinemaJson(12, 1, "Москва")},"listHallSchedule":[]}]}]}"""

private val scheduleCityBJson =
    """{"data":[{"id":2,"date":"2025-01-01","movieId":1,"movie":$MOVIE_JSON,"listCinemaSchedule":[""" +
        """{"cinemaId":21,"cinema":${cinemaJson(21, 2, "Санкт-Петербург")},"listHallSchedule":[]}]}]}"""
