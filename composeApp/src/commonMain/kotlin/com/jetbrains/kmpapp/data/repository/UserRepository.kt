package com.jetbrains.kmpapp.data.repository

import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.onSuccess
import com.jetbrains.kmpapp.domain.model.AuthSession
import com.jetbrains.kmpapp.domain.model.User
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.Flow

class UserRepository(private val preferencesDataSource: PreferencesDataSource, private val api: CinemaApi) {
    fun getIsLogin(): Flow<Boolean> = preferencesDataSource.getIsLogin()

    fun getAccessToken(): Flow<String?> = preferencesDataSource.getAccessToken()

    suspend fun saveIsLogin(isLogin: Boolean) = preferencesDataSource.saveIsLogin(isLogin)

    // KINO-17: реальный вход через POST /auth/login; токен и время истечения
    // сохраняются только при успехе. expiresIn — в секундах.
    @OptIn(ExperimentalTime::class)
    suspend fun login(name: String, password: String): Result<AuthSession, DataError> =
        api.login(name = name, password = password).onSuccess { session ->
            preferencesDataSource.saveAuthSession(
                accessToken = session.accessToken,
                expiresAtMillis = Clock.System.now().toEpochMilliseconds() + session.expiresIn * 1000,
            )
        }

    suspend fun me(): Result<User, DataError> = api.me()

    suspend fun logout(): Result<String, DataError> {
        val result = api.logout()
        clearSession()
        return result
    }

    // 401 на защищённом запросе: токен сбрасывается, пользователь ведётся на вход.
    suspend fun clearSession() {
        preferencesDataSource.clearAuthSession()
    }
}
