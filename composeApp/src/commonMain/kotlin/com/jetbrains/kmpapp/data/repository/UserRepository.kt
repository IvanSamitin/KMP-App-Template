package com.jetbrains.kmpapp.data.repository


import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import kotlinx.coroutines.flow.Flow


class UserRepository(
    private val preferencesDataSource: PreferencesDataSource,
    private val api: CinemaApi
) {
    fun getIsLogin(): Flow<Boolean> = preferencesDataSource.getIsLogin()

    suspend fun saveIsLogin(isLogin: Boolean) = preferencesDataSource.saveIsLogin(isLogin)

}