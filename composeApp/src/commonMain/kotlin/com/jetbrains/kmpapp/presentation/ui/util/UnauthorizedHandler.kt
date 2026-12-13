package com.jetbrains.kmpapp.presentation.ui.util

import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.clearBearerTokenCache
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class UnauthorizedHandler(private val preferencesDataSource: PreferencesDataSource, private val client: HttpClient) {
    private val mutex = Mutex()
    private var handled = false
    private var handledToken: String? = null

    suspend fun onUnauthorized() {
        mutex.withLock {
            val token = preferencesDataSource.getAccessToken().first()
            if (handled && (token == null || token == handledToken)) return@withLock
            handled = true
            handledToken = token
            preferencesDataSource.clearAuthSession()
            client.clearBearerTokenCache()
            NavigationChannel.sendEvent(NavigationEvent.NavigateToRegistration)
        }
    }
}
