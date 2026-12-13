package com.jetbrains.kmpapp

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.jetbrains.kmpapp.data.dto.PaymentDto
import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.data.network.cinemaHttpClientConfig
import com.jetbrains.kmpapp.data.repository.UserRepository
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.presentation.ui.util.UnauthorizedHandler
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalTime::class)
class AuthApiTest {

    @Test
    fun loginSendsNameAndPasswordAndStoresTokenWithExpiry() = runTest {
        val harness = Harness()
        harness.respond("/auth/login", LOGIN_OK)

        val result = harness.userRepository.login(name = "demo", password = "secret")

        assertTrue(result is Result.Success)
        assertEquals("jwt-demo", result.data.accessToken)
        assertEquals(3600, result.data.expiresIn)
        assertEquals(1, result.data.user.id)
        assertEquals("demo", result.data.user.name)

        // Запрос — POST /auth/login с телом {"name","password"} (не email).
        val request = harness.requests.single()
        assertEquals("/auth/login", request.path.substringAfter("/api"))
        val body = (request.body as TextContent).text
        assertTrue(body.contains("\"name\":\"demo\""))
        assertTrue(body.contains("\"password\":\"secret\""))

        // Токен и время истечения сохранены, вход активен.
        assertEquals("jwt-demo", harness.prefs.getAccessToken().first())
        assertTrue(harness.prefs.getIsLogin().first())
        assertTrue(harness.prefs.expiresAt > Clock.System.now().toEpochMilliseconds())
    }

    @Test
    fun login401IsInvalidCredentialsAndTokenIsNotStored() = runTest {
        val harness = Harness()
        harness.respond(
            "/auth/login",
            """{"data":null,"message":"Invalid credentials"}""",
            HttpStatusCode.Unauthorized,
        )

        val result = harness.userRepository.login(name = "demo", password = "wrong")

        assertTrue(result is Result.Error)
        assertEquals(DataError.Network.INVALID_CREDENTIALS, result.error)
        assertNull(harness.prefs.getAccessToken().first())
        assertFalse(harness.prefs.getIsLogin().first())
    }

    @Test
    fun login422ParsesFieldErrorsFromRoot() = runTest {
        val harness = Harness()
        harness.respond(
            "/auth/login",
            """{"data":null,"message":"Validation failed","errors":{"name":["Поле name обязательно."]}}""",
            HttpStatusCode.UnprocessableEntity,
        )

        val result = harness.userRepository.login(name = "", password = "")

        assertTrue(result is Result.Error)
        val error = result.error
        assertTrue(error is DataError.Validation)
        assertEquals("Validation failed", error.message)
        assertEquals(listOf("Поле name обязательно."), error.fieldErrors["name"])
    }

    @Test
    fun meSendsBearerTokenAndParsesUserIdFromData() = runTest {
        val harness = Harness()
        harness.prefs.saveAuthSession("jwt-demo", Clock.System.now().toEpochMilliseconds() + 3_600_000)
        harness.respond(
            "/auth/me",
            """{"data":{"id":7,"name":"demo","email":"demo@kino.ru","createdAt":"x","updatedAt":"y"}}""",
        )

        val result = harness.userRepository.me()

        assertTrue(result is Result.Success)
        assertEquals(7, result.data.id)
        assertEquals("Bearer jwt-demo", harness.requests.single().authorization)
    }

    @Test
    fun logoutParsesDataMessageAndClearsSession() = runTest {
        val harness = Harness()
        harness.prefs.saveAuthSession("jwt-demo", Clock.System.now().toEpochMilliseconds() + 3_600_000)
        harness.respond("/auth/logout", """{"data":{"message":"Successfully logged out"}}""")

        val result = harness.userRepository.logout()

        assertTrue(result is Result.Success)
        assertEquals("Successfully logged out", result.data)
        assertEquals("Bearer jwt-demo", harness.requests.single().authorization)
        assertNull(harness.prefs.getAccessToken().first())
        assertFalse(harness.prefs.getIsLogin().first())
    }

    @Test
    fun orderRequestCarriesBearerTokenAnd401MapsToUnauthorized() = runTest {
        val harness = Harness()
        harness.prefs.saveAuthSession("jwt-demo", Clock.System.now().toEpochMilliseconds() + 3_600_000)
        harness.respond(
            "/order",
            """{"data":null,"message":"Unauthenticated."}""",
            HttpStatusCode.Unauthorized,
        )

        val result = harness.api.payment(PaymentDto(sessionId = 1, seatIds = listOf(101)))

        assertTrue(result is Result.Error)
        assertEquals(DataError.Network.UNAUTHORIZED, result.error)
        assertTrue(harness.requests.all { it.authorization == "Bearer jwt-demo" })
        assertTrue(harness.requests.all { it.path.endsWith("/order") })
    }

    @Test
    fun expiredTokenIsClearedFromLoginState() = runTest {
        val prefs = PreferencesDataSource(InMemoryDataStore())
        val now = Clock.System.now().toEpochMilliseconds()

        prefs.saveAuthSession("jwt-demo", now - 1_000)
        assertNull(prefs.getAccessToken().first())
        assertFalse(prefs.getIsLogin().first())

        prefs.saveAuthSession("jwt-fresh", now + 3_600_000)
        assertEquals("jwt-fresh", prefs.getAccessToken().first())
        assertTrue(prefs.getIsLogin().first())

        prefs.clearAuthSession()
        assertNull(prefs.getAccessToken().first())
        assertFalse(prefs.getIsLogin().first())
    }

    private class RecordedRequest(val path: String, val authorization: String?, val body: Any)

    private class Harness {
        private val responses = mutableMapOf<String, Pair<HttpStatusCode, String>>()
        val requests = mutableListOf<RecordedRequest>()
        val prefs = FakeAuthPreferences()

        private val engine = MockEngine { request ->
            requests += RecordedRequest(
                path = request.url.encodedPath,
                authorization = request.headers[HttpHeaders.Authorization],
                body = request.body,
            )
            val key = request.url.encodedPath.substringAfter("/api")
            val (status, body) = responses.getValue(key)
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val api = CinemaApi(HttpClient(engine, cinemaHttpClientConfig(prefs)))
        val userRepository = UserRepository(prefs, api, UnauthorizedHandler(prefs, HttpClient(engine)))

        fun respond(path: String, body: String, status: HttpStatusCode = HttpStatusCode.OK) {
            responses[path] = status to body
        }
    }

    private class FakeAuthPreferences : PreferencesDataSource(NoopDataStore()) {
        private val token = MutableStateFlow<String?>(null)
        var expiresAt: Long = 0

        override suspend fun saveAuthSession(accessToken: String, expiresAtMillis: Long) {
            token.value = accessToken
            expiresAt = expiresAtMillis
        }

        override fun getAccessToken(): Flow<String?> = token

        override suspend fun clearAuthSession() {
            token.value = null
        }

        override fun getIsLogin(): Flow<Boolean> = token.map { it != null }
    }

    private class NoopDataStore : DataStore<Preferences> {
        override val data: Flow<Preferences> = MutableStateFlow(emptyPreferences())

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            emptyPreferences()
    }

    private class InMemoryDataStore : DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
            val updated = transform(state.value)
            state.value = updated
            return updated
        }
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
    }
}
