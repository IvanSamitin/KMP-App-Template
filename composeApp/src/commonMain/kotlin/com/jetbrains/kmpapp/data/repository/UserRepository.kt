package com.jetbrains.kmpapp.data.repository

import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.onSuccess
import com.jetbrains.kmpapp.domain.model.AuthSession
import com.jetbrains.kmpapp.domain.model.User
import com.jetbrains.kmpapp.presentation.ui.util.UnauthorizedHandler
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.Flow

class UserRepository(
    private val preferencesDataSource: PreferencesDataSource,
    private val api: CinemaApi,
    private val unauthorizedHandler: UnauthorizedHandler,
) {
    fun getIsLogin(): Flow<Boolean> = preferencesDataSource.getIsLogin()

    fun getAccessToken(): Flow<String?> = preferencesDataSource.getAccessToken()

    suspend fun saveIsLogin(isLogin: Boolean) = preferencesDataSource.saveIsLogin(isLogin)

    @OptIn(ExperimentalTime::class)
    suspend fun login(name: String, password: String): Result<AuthSession, DataError> =
        api.login(name = name, password = password).onSuccess { session ->
            preferencesDataSource.saveAuthSession(
                accessToken = session.accessToken,
                expiresAtMillis = Clock.System.now().toEpochMilliseconds() + session.expiresIn * 1000,
            )
            api.invalidateTokenCache()
            unauthorizedHandler.reset()
        }

    suspend fun me(): Result<User, DataError> = api.me()

    suspend fun logout(): Result<String, DataError> {
        val result = api.logout()
        clearSession()
        return result
    }

    suspend fun clearSession() {
        preferencesDataSource.clearAuthSession()
        api.invalidateTokenCache()
        unauthorizedHandler.reset()
    }
}
