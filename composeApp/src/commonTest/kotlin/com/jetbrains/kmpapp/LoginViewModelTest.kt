package com.jetbrains.kmpapp

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.jetbrains.kmpapp.data.dto.PaymentDto
import com.jetbrains.kmpapp.data.local.InMemoryCache
import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.data.network.cinemaHttpClientConfig
import com.jetbrains.kmpapp.data.repository.CalendarRepository
import com.jetbrains.kmpapp.data.repository.CinemaRepository
import com.jetbrains.kmpapp.data.repository.CityRepository
import com.jetbrains.kmpapp.data.repository.OrderRepository
import com.jetbrains.kmpapp.data.repository.ScheduleRepository
import com.jetbrains.kmpapp.data.repository.UserRepository
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.Hall
import com.jetbrains.kmpapp.domain.model.Movie
import com.jetbrains.kmpapp.domain.model.Seat
import com.jetbrains.kmpapp.domain.model.Session
import com.jetbrains.kmpapp.domain.validator.ValidateCardDate
import com.jetbrains.kmpapp.domain.validator.ValidateCardNumber
import com.jetbrains.kmpapp.domain.validator.ValidateCvc
import com.jetbrains.kmpapp.presentation.feature_payment.PaymentAction
import com.jetbrains.kmpapp.presentation.feature_payment.PaymentViewModel
import com.jetbrains.kmpapp.presentation.feature_registration.login.LoginAction
import com.jetbrains.kmpapp.presentation.feature_registration.login.LoginViewModel
import com.jetbrains.kmpapp.presentation.listfilm_feature.ListFilmAction
import com.jetbrains.kmpapp.presentation.listfilm_feature.ListFilmViewModel
import com.jetbrains.kmpapp.presentation.session_feature.SessionAction
import com.jetbrains.kmpapp.presentation.session_feature.SessionViewModel
import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.presentation.ui.util.UnauthorizedHandler
import com.jetbrains.kmpapp.presentation.ui.util.ui_text.UiText
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kmp_app_template.composeapp.generated.resources.Res
import kmp_app_template.composeapp.generated.resources.invalid_credentials
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlin.time.TimeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.yield

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class LoginViewModelTest {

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
    fun successfulLoginStoresTokenAndReturnsToScheme() = runTest {
        val harness = Harness()
        harness.respond("/auth/login", LOGIN_OK)
        val events = collectNavigationEvents()

        val viewModel = harness.loginViewModel()
        viewModel.onAction(LoginAction.LoginChanged("demo"))
        viewModel.onAction(LoginAction.PasswordChanged("secret"))
        viewModel.onAction(LoginAction.Submit)
        awaitUntil { events.isNotEmpty() }

        assertEquals(NavigationEvent.OnNavigateBack, events.last())
        assertEquals("jwt-demo", harness.prefs.tokenState.value)
        assertTrue(harness.prefs.getIsLogin().first())
        assertFalse(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.passwordError)
    }

    @Test
    fun wrongPasswordShowsInvalidCredentialsAndNoProtectedRequestIsSent() = runTest {
        val harness = Harness()
        harness.respond(
            "/auth/login",
            """{"data":null,"message":"Invalid credentials"}""",
            HttpStatusCode.Unauthorized,
        )
        val events = collectNavigationEvents()

        val viewModel = harness.loginViewModel()
        viewModel.onAction(LoginAction.LoginChanged("demo"))
        viewModel.onAction(LoginAction.PasswordChanged("wrong"))
        viewModel.onAction(LoginAction.Submit)
        awaitUntil { viewModel.state.value.passwordError != null }

        // 401 — «неверное имя или пароль», а не отсутствие сети.
        val error = viewModel.state.value.passwordError
        assertTrue(error is UiText.StringResourceId)
        assertEquals(Res.string.invalid_credentials, error.id)
        assertNull(viewModel.state.value.generalError)
        assertFalse(viewModel.state.value.isLoading)

        // Остаёмся на экране входа, токен не сохранён, защищённых запросов нет.
        assertTrue(events.isEmpty())
        assertNull(harness.prefs.tokenState.value)
        assertEquals(listOf("/auth/login"), harness.requestedPaths.map { it.substringAfter("/api") })
    }

    @Test
    fun validation422ShowsFieldNameError() = runTest {
        val harness = Harness()
        harness.respond(
            "/auth/login",
            """{"data":null,"message":"Validation failed","errors":{"name":["Поле name обязательно."]}}""",
            HttpStatusCode.UnprocessableEntity,
        )

        val viewModel = harness.loginViewModel()
        viewModel.onAction(LoginAction.Submit)
        awaitUntil { viewModel.state.value.loginError != null }

        assertEquals(UiText.DynamicString("Поле name обязательно."), viewModel.state.value.loginError)
        assertNull(harness.prefs.tokenState.value)
    }

    @Test
    fun afterLoginPaymentOpensWithSameSessionAndSelectedSeats() = runTest {
        val harness = Harness()
        harness.respond("/session/1", sessionJson())
        harness.respond("/auth/login", LOGIN_OK)
        val events = collectNavigationEvents()

        // Схема: выбрали место и нажали «Далее», ещё не вошли.
        val sessionViewModel = harness.sessionViewModel(sessionId = 1)
        backgroundScope.launch(mainDispatcher) { sessionViewModel.state.collect {} }
        awaitUntil { sessionViewModel.state.value.sessionUi != null && !sessionViewModel.state.value.isLoading }
        val seat101 = sessionViewModel.state.value.sessionUi!!.session.listSelectedSeat.first { it.id == 101 }
        sessionViewModel.onAction(SessionAction.SelectedSeat(setOf(seat101)))
        sessionViewModel.onAction(SessionAction.ToPayment)
        awaitUntil { events.isNotEmpty() }
        assertEquals(NavigationEvent.NavigateToRegistration, events.last())
        assertEquals(setOf(seat101), sessionViewModel.state.value.selectedSeats)

        // Успешный вход: возврат на схему (выбор жив в SessionViewModel).
        val loginViewModel = harness.loginViewModel()
        loginViewModel.onAction(LoginAction.LoginChanged("demo"))
        loginViewModel.onAction(LoginAction.PasswordChanged("secret"))
        loginViewModel.onAction(LoginAction.Submit)
        awaitUntil { events.size >= 2 }
        assertEquals(NavigationEvent.OnNavigateBack, events.last())

        // Повторное «Далее»: подтверждение с прежним sessionId и теми же местами.
        sessionViewModel.onAction(SessionAction.ToPayment)
        awaitUntil { events.size >= 3 }
        val payment = events.last()
        assertTrue(payment is NavigationEvent.OnPaymentClick)
        assertEquals(1, payment.sessionId)
        assertEquals(setOf(seat101), payment.seats)
    }

    @Test
    fun payment401ClearsTokenAndNavigatesToLogin() = runTest {
        val harness = Harness()
        harness.prefs.saveAuthSession("jwt-demo", Clock.System.now().toEpochMilliseconds() + 3_600_000)
        harness.respond(
            "/order",
            """{"data":null,"message":"Unauthenticated."}""",
            HttpStatusCode.Unauthorized,
        )
        val events = collectNavigationEvents()

        val paymentViewModel = PaymentViewModel(
            sessionId = 1,
            seats = setOf(Seat(id = 101, rowNumber = 1, seatNumber = 1, price = 900, isReserved = false)),
            orderRepository = OrderRepository(harness.api),
            validateCardNumber = ValidateCardNumber(),
            validateCardDate = ValidateCardDate(),
            validateCvc = ValidateCvc(),
        )
        backgroundScope.launch(mainDispatcher) { paymentViewModel.state.collect {} }
        paymentViewModel.onAction(PaymentAction.CardNumberChange("4111111111111111"))
        paymentViewModel.onAction(PaymentAction.CardDateChange("12/30"))
        paymentViewModel.onAction(PaymentAction.CvcNumberChange("123"))
        paymentViewModel.onAction(PaymentAction.Submit)
        awaitUntil { events.any { it is NavigationEvent.NavigateToRegistration } }

        // Токен сброшен, пользователь ведётся на вход.
        assertNull(harness.prefs.tokenState.value)
        assertFalse(harness.prefs.getIsLogin().first())
        // Защищённый запрос уходил с Bearer-токеном.
        assertTrue(harness.authorizations.all { it == "Bearer jwt-demo" })
    }

    @Test
    fun me401ClearsSessionAndNavigatesToLoginOnce() = runTest {
        val harness = Harness()
        harness.prefs.saveAuthSession("jwt-demo", Clock.System.now().toEpochMilliseconds() + 3_600_000)
        harness.respond(
            "/auth/me",
            """{"data":null,"message":"Unauthenticated."}""",
            HttpStatusCode.Unauthorized,
        )
        val events = collectNavigationEvents()

        val first = harness.userRepository.me()
        assertTrue(first is Result.Error)
        assertNull(harness.prefs.tokenState.value)
        awaitUntil { events.isNotEmpty() }
        assertEquals(NavigationEvent.NavigateToRegistration, events.last())

        val second = harness.userRepository.me()
        assertTrue(second is Result.Error)

        assertEquals(1, events.count { it is NavigationEvent.NavigateToRegistration })
    }

    @Test
    fun logoutClearsTokenAndBookingRequiresLoginAgain() = runTest {
        val harness = Harness()
        harness.prefs.saveAuthSession("jwt-demo", Clock.System.now().toEpochMilliseconds() + 3_600_000)
        harness.respond("/auth/logout", """{"data":{"message":"Successfully logged out"}}""")
        harness.respond("/session/1", sessionJson())
        val events = collectNavigationEvents()

        val listFilmViewModel = harness.listFilmViewModel()
        listFilmViewModel.onAction(ListFilmAction.LogOut)
        awaitUntil { harness.prefs.tokenState.value == null }

        assertFalse(harness.prefs.getIsLogin().first())
        assertEquals("Bearer jwt-demo", harness.authorizations.first())

        val sessionViewModel = harness.sessionViewModel(sessionId = 1)
        backgroundScope.launch(mainDispatcher) { sessionViewModel.state.collect {} }
        awaitUntil { sessionViewModel.state.value.sessionUi != null && !sessionViewModel.state.value.isLoading }
        sessionViewModel.onAction(SessionAction.ToPayment)
        awaitUntil { events.isNotEmpty() }
        assertEquals(NavigationEvent.NavigateToRegistration, events.last())
    }

    @Test
    fun twoConsecutiveSessionsEachTriggerOneNavigateToRegistrationOn401() = runTest {
        val harness = Harness()
        val events = collectNavigationEvents()

        harness.respond("/auth/login", LOGIN_OK)
        assertTrue(harness.userRepository.login("demo", "secret") is Result.Success)

        harness.respond("/order", """{"data":null,"message":"Unauthenticated."}""", HttpStatusCode.Unauthorized)
        val firstPayment = harness.api.payment(PaymentDto(sessionId = 1, seatIds = listOf(101)))
        assertTrue(firstPayment is Result.Error)
        awaitUntil { events.count { it is NavigationEvent.NavigateToRegistration } == 1 }

        harness.api.payment(PaymentDto(sessionId = 1, seatIds = listOf(101)))
        yield()
        assertEquals(1, events.count { it is NavigationEvent.NavigateToRegistration })

        harness.respond("/auth/login", LOGIN_OK_NEW)
        assertTrue(harness.userRepository.login("demo", "secret") is Result.Success)

        harness.respond("/order", """{"data":null,"message":"Unauthenticated."}""", HttpStatusCode.Unauthorized)
        val secondPayment = harness.api.payment(PaymentDto(sessionId = 1, seatIds = listOf(101)))
        assertTrue(secondPayment is Result.Error)
        awaitUntil { events.count { it is NavigationEvent.NavigateToRegistration } == 2 }

        harness.api.payment(PaymentDto(sessionId = 1, seatIds = listOf(101)))
        yield()
        assertEquals(2, events.count { it is NavigationEvent.NavigateToRegistration })
    }

    private fun TestScope.collectNavigationEvents(): MutableList<NavigationEvent> {
        val events = mutableListOf<NavigationEvent>()
        backgroundScope.launch(mainDispatcher) {
            NavigationChannel.navigationEventsChannelFlow.collect { events += it }
        }
        return events
    }

    // MockEngine отвечает на реальном диспетчере Ktor — ждём в реальном времени.
    private suspend fun TestScope.awaitUntil(condition: () -> Boolean) {
        val deadline = TimeSource.Monotonic.markNow() + 5.seconds
        while (!condition()) {
            check(deadline.hasNotPassedNow()) { "Condition was not met in time" }
            runCurrent()
            yield()
        }
    }

    private class Harness {
        private val responses = mutableMapOf<String, Pair<HttpStatusCode, String>>()
        val requestedPaths = mutableListOf<String>()
        val authorizations = mutableListOf<String?>()
        val prefs = FakeAuthPreferences()

        private val engine = MockEngine { request ->
            requestedPaths += request.url.encodedPath
            authorizations += request.headers[HttpHeaders.Authorization]
            val key = request.url.encodedPath.substringAfter("/api")
            val (status, body) = responses.getValue(key)
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val client = HttpClient(engine, cinemaHttpClientConfig(prefs))
        private val unauthorizedHandler = UnauthorizedHandler(prefs, client)
        val api = CinemaApi(client, unauthorizedHandler::onUnauthorized)
        val userRepository = UserRepository(prefs, api, unauthorizedHandler)

        fun respond(path: String, body: String, status: HttpStatusCode = HttpStatusCode.OK) {
            responses[path] = status to body
        }

        fun loginViewModel(): LoginViewModel = LoginViewModel(userRepository)

        fun listFilmViewModel(): ListFilmViewModel = ListFilmViewModel(
            scheduleRepository = ScheduleRepository(api, InMemoryCache()),
            cityRepository = CityRepository(api, prefs),
            userRepository = userRepository,
            calendarRepository = CalendarRepository(api),
            cinemaRepository = CinemaRepository(api, prefs, InMemoryCache()),
        )

        fun sessionViewModel(sessionId: Int): SessionViewModel = SessionViewModel(
            sessionUi = buildSessionUi(sessionId),
            userRepository = userRepository,
            scheduleRepository = ScheduleRepository(api, InMemoryCache()),
        )
    }

    private class FakeAuthPreferences : PreferencesDataSource(NoopDataStore()) {
        val tokenState = MutableStateFlow<String?>(null)

        override suspend fun saveAuthSession(accessToken: String, expiresAtMillis: Long) {
            tokenState.value = accessToken
        }

        override fun getAccessToken(): Flow<String?> = tokenState

        override suspend fun clearAuthSession() {
            tokenState.value = null
        }

        override fun getIsLogin(): Flow<Boolean> = tokenState.map { it != null }
    }

    private class NoopDataStore : DataStore<Preferences> {
        override val data: Flow<Preferences> = MutableStateFlow(emptyPreferences())

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            emptyPreferences()
    }

    private companion object {
        val LOGIN_OK = """
            {"data":{"accessToken":"jwt-demo","tokenType":"bearer","expiresIn":3600,
            "user":{"id":1,"name":"demo","email":"demo@kino.ru","createdAt":"x","updatedAt":"y"}}}
        """.trimIndent()

        val LOGIN_OK_NEW = """
            {"data":{"accessToken":"jwt-new","tokenType":"bearer","expiresIn":3600,
            "user":{"id":1,"name":"demo","email":"demo@kino.ru","createdAt":"x","updatedAt":"y"}}}
        """.trimIndent()

        fun sessionJson(): String {
            val seatsJson = listOf(
                """{"id":101,"rowNumber":1,"seatNumber":1,"price":900,"isReserved":false}""",
                """{"id":102,"rowNumber":1,"seatNumber":2,"price":900,"isReserved":false}""",
                """{"id":103,"rowNumber":2,"seatNumber":1,"price":900,"isReserved":false}""",
                """{"id":104,"rowNumber":2,"seatNumber":2,"price":900,"isReserved":false}""",
            ).joinToString(",")
            return """{"data":{"id":1,"hallScheduleId":4,"hallId":2,""" +
                """"startTime":"2026-12-10 19:00:00","endTime":"2026-12-10 21:00:00","listSelectedSeat":[$seatsJson]}}"""
        }

        fun buildSessionUi(sessionId: Int): SessionUi = SessionUi(
            session = Session(
                id = sessionId,
                startTime = "2026-12-10 19:00:00",
                endTime = "2026-12-10 21:00:00",
                listSelectedSeat = listOf(
                    Seat(id = 101, rowNumber = 1, seatNumber = 1, price = 900, isReserved = false),
                    Seat(id = 102, rowNumber = 1, seatNumber = 2, price = 900, isReserved = false),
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
    }
}
