package com.jetbrains.kmpapp.data.network

import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.AttributeKey
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

private val BearerProviderKey = AttributeKey<BearerAuthProvider>("BearerProvider")

fun cinemaHttpClientConfig(preferencesDataSource: PreferencesDataSource): HttpClientConfig<*>.() -> Unit = {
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

    val bearerProvider = BearerAuthProvider(
        refreshTokens = {
            preferencesDataSource.getAccessToken().first()?.let { BearerTokens(it, "") }
        },
        loadTokens = {
            preferencesDataSource.getAccessToken().first()?.let { BearerTokens(it, "") }
        },
        sendWithoutRequestCallback = { request ->
            isProtectedPath(request.url.build().encodedPath)
        },
        realm = null,
    )

    install(Auth) {
        providers.add(bearerProvider)
    }

    install(
        createClientPlugin("BearerProviderRegistry") {
            client.attributes.put(BearerProviderKey, bearerProvider)
        },
    )
}

fun isProtectedPath(path: String): Boolean =
    path.endsWith("/order") || path.endsWith("/auth/me") || path.endsWith("/auth/logout")

fun HttpClient.clearBearerTokenCache() {
    attributes.getOrNull(BearerProviderKey)?.clearToken()
}
