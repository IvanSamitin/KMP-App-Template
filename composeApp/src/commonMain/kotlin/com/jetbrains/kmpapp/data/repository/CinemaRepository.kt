package com.jetbrains.kmpapp.data.repository

import com.jetbrains.kmpapp.data.local.InMemoryCache
import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.Cinema
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CinemaRepository(
    private val api: CinemaApi,
    private val preferencesDataSource: PreferencesDataSource,
    private val inMemoryCache: InMemoryCache,
) {
    suspend fun getCinemas(cityId: Int? = null): Result<List<Cinema>, DataError> {
        val resolvedCityId = cityId ?: preferencesDataSource.getCityId().first()
        val listCinema = resolvedCityId?.let {
            api.getCinemas(it)
        }
        return listCinema ?: Result.Error(DataError.Network.SERVER_ERROR)
    }

    suspend fun saveSelectedCinemaId(cinemaId: Int?) {
        preferencesDataSource.saveSelectedCinemaId(cinemaId)
    }

    fun getSelectedCinemaId(): Flow<Int?> = preferencesDataSource.getSelectedCinemaId()
}
