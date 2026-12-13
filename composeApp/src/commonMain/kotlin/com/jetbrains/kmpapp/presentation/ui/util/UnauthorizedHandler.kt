package com.jetbrains.kmpapp.presentation.ui.util

import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.clearBearerTokenCache
import io.ktor.client.HttpClient
import kotlin.concurrent.Volatile
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class UnauthorizedHandler(private val preferencesDataSource: PreferencesDataSource, private val client: HttpClient) {
    private val mutex = Mutex()

    @Volatile
    private var handled = false

    fun reset() {
        handled = false
    }

    suspend fun onUnauthorized() {
        mutex.withLock {
            if (handled) return@withLock
            handled = true
            preferencesDataSource.clearAuthSession()
            client.clearBearerTokenCache()
            NavigationChannel.sendEvent(NavigationEvent.NavigateToRegistration)
        }
    }
}
