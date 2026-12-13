package com.jetbrains.kmpapp.data.network

import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

// Единая конфигурация HttpClient для DI и тестов.
// KINO-17: Authorization: Bearer добавляется ко всем защищённым запросам
// (/order, /auth/me, /auth/logout) плагином Ktor Auth.
fun cinemaHttpClientConfig(preferencesDataSource: PreferencesDataSource): HttpClientConfig<*>.() -> Unit = {
    // Ошибочные статусы (401, 404, 5xx) должны бросать ResponseException,
    // а не пытаться разобрать тело ошибки как успешный ответ.
    expectSuccess = true

    install(Logging) {
        logger = Logger.SIMPLE
    }

    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            },
            contentType = ContentType.Any,
        )
    }

    install(Auth) {
        bearer {
            loadTokens {
                preferencesDataSource.getAccessToken().first()?.let { BearerTokens(it, "") }
            }
            // Своего refresh-токена нет: перечитываем сохранённый accessToken
            // (например, после входа) и повторяем запрос; если токена нет или
            // он недействителен, ответ 401 доходит до вызывающего кода.
            refreshTokens {
                preferencesDataSource.getAccessToken().first()?.let { BearerTokens(it, "") }
            }
            sendWithoutRequest { request ->
                val path = request.url.build().encodedPath
                path.endsWith("/order") || path.endsWith("/auth/me") || path.endsWith("/auth/logout")
            }
        }
    }
}
