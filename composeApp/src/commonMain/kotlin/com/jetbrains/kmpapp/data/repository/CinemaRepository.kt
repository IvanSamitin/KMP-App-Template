package com.jetbrains.kmpapp.data.repository

import com.jetbrains.kmpapp.data.local.InMemoryCache
import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.Cinema
import kotlinx.coroutines.flow.first


class CinemaRepository(
    private val api: CinemaApi,
    private val preferencesDataSource: PreferencesDataSource,
    private val inMemoryCache: InMemoryCache
) {
//    suspend fun getCinemas(): Result<List<Cinema>, DataError> {
//        val key = "cinema"
//
//        inMemoryCache.readCache(key)?.let { cachedResult ->
//            @Suppress("UNCHECKED_CAST")
//            return cachedResult as Result<List<Cinema>, DataError>
//        }
//
//        val result = fetchCinemas()
//
//        inMemoryCache.writeCache(key, result)
//
//        return result
//    }
//
//    suspend fun fetchCinemas(): Result<List<Cinema>, DataError> {
//        return try {
//
//            Result.Success(listOf(cinema1, cinema2))
//        } catch (e: Exception) {
//            Result.Error(DataError.Network.SERVER_ERROR)
//        }
//    }

    suspend fun getCinemas(): Result<List<Cinema>, DataError> {
        val city = preferencesDataSource.getCity().first()
        val listCinema = city?.let {
            api.getCinemas(it)
        }
        return listCinema ?: Result.Error(DataError.Network.SERVER_ERROR)

    }
}