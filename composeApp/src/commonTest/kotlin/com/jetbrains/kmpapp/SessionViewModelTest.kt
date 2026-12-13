package com.jetbrains.kmpapp

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.jetbrains.kmpapp.data.local.InMemoryCache
import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.data.repository.ScheduleRepository
import com.jetbrains.kmpapp.data.repository.UserRepository
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.Hall
import com.jetbrains.kmpapp.domain.model.Movie
import com.jetbrains.kmpapp.domain.model.Seat
import com.jetbrains.kmpapp.domain.model.Session
import com.jetbrains.kmpapp.presentation.session_feature.SessionAction
import com.jetbrains.kmpapp.presentation.session_feature.SessionState
import com.jetbrains.kmpapp.presentation.session_feature.SessionViewModel
import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
import com.jetbrains.kmpapp.presentation.ui.util.UnauthorizedHandler
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.yield
import kotlinx.serialization.json.Json

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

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
    fun getSessionRequestsSessionByIdAndParsesDataResponse() = runTest {
        val harness = Harness()
        harness.respond(12, sessionJson(sessionId = 12, reservedSeatIds = setOf(102)))

        val result = harness.api.getSession(12)

        assertTrue(result is Result.Success)
        assertEquals(listOf("/session/12"), harness.requestedPaths.map { it.substringAfter("/api") })
        val session = result.data
        assertEquals(12, session.id)
        assertEquals(4, session.hallScheduleId)
        assertEquals(2, session.hallId)
        assertEquals("2026-12-10 19:00:00", session.startTime)
        assertEquals("2026-12-10 21:00:00", session.endTime)
        assertEquals(4, session.listSelectedSeat.size)
        val seat101 = session.listSelectedSeat.first { it.id == 101 }
        assertEquals(1, seat101.rowNumber)
        assertEquals(1, seat101.seatNumber)
        assertEquals(900, seat101.price)
        assertFalse(seat101.isReserved)
        assertTrue(session.listSelectedSeat.first { it.id == 102 }.isReserved)
    }

    @Test
    fun getSessionReturnsNotFoundOn404() = runTest {
        val harness = Harness()
        harness.respond(
            sessionId = 99,
            body = """{"data":null,"message":"Not Found!"}""",
            status = HttpStatusCode.NotFound,
        )

        val result = harness.api.getSession(99)

        assertTrue(result is Result.Error)
        assertEquals(DataError.Network.NOT_FOUND, result.error)
    }

    @Test
    fun sameSeatIsReservedInSessionAAndFreeInSessionBOfSameHall() = runTest {
        val harness = Harness()
        // Одно и то же место 101 (ряд 1, место 1) занято на сеансе A и свободно на сеансе B.
        harness.respond(1, sessionJson(sessionId = 1, reservedSeatIds = setOf(101)))
        harness.respond(2, sessionJson(sessionId = 2))

        val viewModelA = harness.viewModel(sessionUi(sessionId = 1))
        backgroundScope.launch(mainDispatcher) { viewModelA.state.collect {} }
        awaitUntil { viewModelA.state.value.isSchemeLoaded() }

        val seat101InA = viewModelA.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }
        assertTrue(seat101InA.isReserved)

        val viewModelB = harness.viewModel(sessionUi(sessionId = 2))
        backgroundScope.launch(mainDispatcher) { viewModelB.state.collect {} }
        awaitUntil { viewModelB.state.value.isSchemeLoaded() }

        val seat101InB = viewModelB.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }
        assertFalse(seat101InB.isReserved)

        // Занятость взята с сервера по ID каждого сеанса, а не из снимка афиши
        // (в снимке sessionUi все места свободны).
        assertEquals(
            listOf("/session/1", "/session/2"),
            harness.requestedPaths.map { it.substringAfter("/api") },
        )
    }

    @Test
    fun reopeningSchemeShowsSeatReservedByAnotherDeviceAndClearsSelection() = runTest {
        val harness = Harness()
        harness.respond(1, sessionJson(sessionId = 1))

        val viewModel = harness.viewModel(sessionUi(sessionId = 1))
        val firstCollect = backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }
        awaitUntil { viewModel.state.value.isSchemeLoaded() }

        val freeSeat101 = viewModel.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }
        assertFalse(freeSeat101.isReserved)
        viewModel.onAction(SessionAction.SelectedSeat(setOf(freeSeat101)))
        assertEquals(setOf(freeSeat101), viewModel.state.value.selectedSeats)

        // Другое устройство забронировало место 101.
        harness.respond(1, sessionJson(sessionId = 1, reservedSeatIds = setOf(101)))

        // Быстрый возврат на экран (например, с оплаты): пауза всего 1 секунда,
        // подписка возобновляется на той же ViewModel — занятость обязана обновиться.
        firstCollect.cancel()
        advanceTimeBy(1_000.milliseconds)
        runCurrent()
        backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }
        awaitUntil {
            viewModel.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }.isReserved
        }

        val seat101 = viewModel.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }
        assertTrue(seat101.isReserved)
        // Забронированное место больше нельзя выбрать — выбор сброшен.
        assertTrue(viewModel.state.value.selectedSeats.isEmpty())
        assertEquals(0, viewModel.state.value.numberOfSelected)
        assertEquals(
            listOf("/session/1", "/session/1"),
            harness.requestedPaths.map { it.substringAfter("/api") },
        )
    }

    @Test
    fun summaryPriceIsSumOfSelectedSeatPricesAndRecalculatedOnQuickReturn() = runTest {
        val harness = Harness()
        harness.respond(1, sessionJson(sessionId = 1, prices = mapOf(102 to 1200)))

        val viewModel = harness.viewModel(sessionUi(sessionId = 1))
        val firstCollect = backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }
        awaitUntil { viewModel.state.value.isSchemeLoaded() }

        val seats = viewModel.state.value.sessionUi!!.session.listSelectedSeat
        val seat101 = seats.first { it.id == 101 }
        val seat102 = seats.first { it.id == 102 }
        viewModel.onAction(SessionAction.SelectedSeat(setOf(seat101, seat102)))

        // Сумма по ценам выбранных мест: 900 + 1200, а не 2 * минимальная цена.
        assertEquals(2100, viewModel.state.value.summaryPrice)
        assertEquals(2, viewModel.state.value.numberOfSelected)

        // Место 101 забронировано другим устройством; быстрый возврат с оплаты.
        harness.respond(
            1,
            sessionJson(sessionId = 1, reservedSeatIds = setOf(101), prices = mapOf(102 to 1200)),
        )
        firstCollect.cancel()
        advanceTimeBy(1_000.milliseconds)
        runCurrent()
        backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }
        awaitUntil {
            viewModel.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }.isReserved
        }

        // Осталось только место 102 — сумма пересчитана по его цене.
        assertEquals(1, viewModel.state.value.numberOfSelected)
        assertEquals(1200, viewModel.state.value.summaryPrice)
    }

    @Test
    fun staleFreeSeatsResponseDoesNotOverwriteNewerReservedState() = runTest {
        val harness = Harness()
        val firstResponseGate = CompletableDeferred<Unit>()
        harness.responseGates[0] = firstResponseGate
        // Первый ответ задержан: в нём место 101 ещё свободно.
        harness.respond(1, sessionJson(sessionId = 1))

        val viewModel = harness.viewModel(sessionUi(sessionId = 1))
        val firstCollect = backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }
        awaitUntil { harness.requestedPaths.size == 1 }
        assertTrue(viewModel.state.value.isLoading)

        // Быстрый возврат на экран: второй запрос сразу показывает 101 занятым.
        harness.respond(1, sessionJson(sessionId = 1, reservedSeatIds = setOf(101)))
        firstCollect.cancel()
        advanceTimeBy(1_000.milliseconds)
        runCurrent()
        backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }
        awaitUntil {
            viewModel.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }.isReserved
        }

        // Задержанный первый ответ (101 свободно) приходит после второго
        // и не должен возвращать место в свободные.
        firstResponseGate.complete(Unit)
        awaitUntil { harness.respondedCount == 2 }
        settle()

        assertTrue(viewModel.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }.isReserved)
        assertFalse(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun staleErrorResponseDoesNotOverwriteNewerSuccessfulState() = runTest {
        val harness = Harness()
        val firstResponseGate = CompletableDeferred<Unit>()
        harness.responseGates[0] = firstResponseGate
        // Первый ответ задержан и завершится ошибкой 404.
        harness.respond(
            sessionId = 1,
            body = """{"data":null,"message":"Not Found!"}""",
            status = HttpStatusCode.NotFound,
        )

        val viewModel = harness.viewModel(sessionUi(sessionId = 1))
        val firstCollect = backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }
        awaitUntil { harness.requestedPaths.size == 1 }

        // Второй запрос успешен: место 101 занято.
        harness.respond(1, sessionJson(sessionId = 1, reservedSeatIds = setOf(101)))
        firstCollect.cancel()
        advanceTimeBy(1_000.milliseconds)
        runCurrent()
        backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }
        awaitUntil {
            viewModel.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }.isReserved
        }

        // Устаревшая ошибка приходит последней и не должна затирать схему.
        firstResponseGate.complete(Unit)
        awaitUntil { harness.respondedCount == 2 }
        settle()

        assertNull(viewModel.state.value.error)
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }.isReserved)
    }

    @Test
    fun loadingStateIsShownWhileSessionIsRequested() = runTest {
        val harness = Harness()
        val gate = CompletableDeferred<Unit>()
        harness.responseGates[0] = gate
        harness.respond(1, sessionJson(sessionId = 1))

        val viewModel = harness.viewModel(sessionUi(sessionId = 1))
        backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }
        runCurrent()

        assertTrue(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.error)

        gate.complete(Unit)
        awaitUntil { viewModel.state.value.isSchemeLoaded() }
        assertFalse(viewModel.state.value.isLoading)
        assertNotNull(viewModel.state.value.sessionUi)
    }

    @Test
    fun errorStateIsShownOn404AndRetryReloadsScheme() = runTest {
        val harness = Harness()
        harness.respond(
            sessionId = 1,
            body = """{"data":null,"message":"Not Found!"}""",
            status = HttpStatusCode.NotFound,
        )

        val viewModel = harness.viewModel(sessionUi(sessionId = 1))
        backgroundScope.launch(mainDispatcher) { viewModel.state.collect {} }
        awaitUntil { viewModel.state.value.error != null }
        assertFalse(viewModel.state.value.isLoading)

        // Сеанс появился на сервере — кнопка «Обновить» перезагружает схему.
        harness.respond(1, sessionJson(sessionId = 1, reservedSeatIds = setOf(101)))
        viewModel.onAction(SessionAction.Retry)
        awaitUntil { viewModel.state.value.isSchemeLoaded() }

        assertNull(viewModel.state.value.error)
        assertTrue(viewModel.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }.isReserved)
    }

    private fun SessionState.isSchemeLoaded(): Boolean = !isLoading && error == null && sessionUi != null

    private class Harness {
        private val responses = mutableMapOf<Int, Pair<HttpStatusCode, String>>()
        val requestedPaths = mutableListOf<String>()

        // Гейты по номеру запроса (0-based): позволяют задержать конкретный
        // ответ и доставить ответы в обратном порядке.
        val responseGates = mutableMapOf<Int, CompletableDeferred<Unit>>()
        var respondedCount = 0

        private val engine = MockEngine { request ->
            val requestIndex = requestedPaths.size
            requestedPaths += request.url.encodedPath
            val sessionId = request.url.encodedPath.substringAfterLast("/").toInt()
            // Ответ фиксируется в момент запроса: последующая смена responses
            // влияет только на новые запросы.
            val (status, body) = responses.getValue(sessionId)
            responseGates[requestIndex]?.await()
            respondedCount++
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        private val client = HttpClient(engine) {
            expectSuccess = true
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        coerceInputValues = true
                    },
                    contentType = ContentType.Any,
                )
            }
        }

        val api = CinemaApi(client)

        fun respond(sessionId: Int, body: String, status: HttpStatusCode = HttpStatusCode.OK) {
            responses[sessionId] = status to body
        }

        fun viewModel(sessionUi: SessionUi): SessionViewModel = SessionViewModel(
            sessionUi = sessionUi,
            userRepository = UserRepository(
                SessionFakePreferencesDataSource(),
                api,
                UnauthorizedHandler(SessionFakePreferencesDataSource(), client),
            ),
            scheduleRepository = ScheduleRepository(api, InMemoryCache()),
        )
    }
}

// Даёт реальному диспетчеру Ktor доставить уже отправленный ответ
// (наблюдаемого эффекта у «проигнорированного» ответа нет).
@OptIn(ExperimentalCoroutinesApi::class)
private suspend fun TestScope.settle() {
    val deadline = TimeSource.Monotonic.markNow() + 300.milliseconds
    while (deadline.hasNotPassedNow()) {
        runCurrent()
        yield()
    }
}

// MockEngine отвечает на реальном диспетчере Ktor, поэтому ждём в реальном
// времени, прокручивая очередь тестового планировщика.
@OptIn(ExperimentalCoroutinesApi::class)
private suspend fun TestScope.awaitUntil(condition: () -> Boolean) {
    val deadline = TimeSource.Monotonic.markNow() + 5.seconds
    while (!condition()) {
        check(deadline.hasNotPassedNow()) { "Condition was not met in time" }
        runCurrent()
        yield()
    }
}

private fun seatJson(id: Int, row: Int, number: Int, reserved: Boolean, price: Int = 900): String =
    """{"id":$id,"rowNumber":$row,"seatNumber":$number,"price":$price,"isReserved":$reserved}"""

private fun sessionJson(
    sessionId: Int,
    reservedSeatIds: Set<Int> = emptySet(),
    prices: Map<Int, Int> = emptyMap(),
): String {
    val seats = listOf(
        seatJson(101, 1, 1, 101 in reservedSeatIds, prices[101] ?: 900),
        seatJson(102, 1, 2, 102 in reservedSeatIds, prices[102] ?: 900),
        seatJson(103, 2, 1, 103 in reservedSeatIds, prices[103] ?: 900),
        seatJson(104, 2, 2, 104 in reservedSeatIds, prices[104] ?: 900),
    ).joinToString(",")
    return """{"data":{"id":$sessionId,"hallScheduleId":4,"hallId":2,""" +
        """"startTime":"2026-12-10 19:00:00","endTime":"2026-12-10 21:00:00","listSelectedSeat":[$seats]}}"""
}

// Снимок афиши: все места свободны — занятость должна приходить с сервера.
private fun sessionUi(sessionId: Int): SessionUi = SessionUi(
    session = Session(
        id = sessionId,
        startTime = "2026-12-10 19:00:00",
        endTime = "2026-12-10 21:00:00",
        listSelectedSeat = listOf(
            Seat(id = 101, rowNumber = 1, seatNumber = 1, price = 900, isReserved = false),
            Seat(id = 102, rowNumber = 1, seatNumber = 2, price = 900, isReserved = false),
            Seat(id = 103, rowNumber = 2, seatNumber = 1, price = 900, isReserved = false),
            Seat(id = 104, rowNumber = 2, seatNumber = 2, price = 900, isReserved = false),
        ),
    ),
    hall = Hall(name = "IMAX Зал", rowNumber = 2, seatNumber = 2),
    movie = Movie(
        image = "",
        name = "Интерстеллар",
        description = "",
        age = "12+",
        year = 2025,
        genres = listOf("Фантастика"),
        countries = listOf("США"),
    ),
)

private class SessionFakePreferencesDataSource : PreferencesDataSource(dataStore = SessionFakeDataStore()) {
    override fun getIsLogin(): Flow<Boolean> = flowOf(false)
}

private class SessionFakeDataStore : DataStore<Preferences> {
    override val data: Flow<Preferences>
        get() = flowOf(emptyPreferences())

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        emptyPreferences()
}
