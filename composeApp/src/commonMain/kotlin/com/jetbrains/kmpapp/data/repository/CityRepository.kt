package com.jetbrains.kmpapp.data.repository

import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.City
import kotlinx.coroutines.flow.Flow

class CityRepository(private val api: CinemaApi, private val preferencesDataSource: PreferencesDataSource) {
    suspend fun getCities(): Result<List<City>, DataError> = api.getCity()

    suspend fun getCity(cityId: Int): Result<City, DataError> = api.getCities(cityId)

    fun getCurrentCity(): Flow<City?> = preferencesDataSource.getCity()

    fun getCurrentCityId(): Flow<Int?> = preferencesDataSource.getCityId()

    suspend fun saveCity(city: City) = preferencesDataSource.saveCity(city)

    suspend fun clearLegacyCity() = preferencesDataSource.clearLegacyCity()

    suspend fun tryMigrateLegacyCity(cities: List<City>, legacyCityName: String): City? {
        val matches = cities.filter { it.name.equals(legacyCityName, ignoreCase = true) }
        return if (matches.size == 1) {
            val matchedCity = matches.first()
            saveCity(matchedCity)
            matchedCity
        } else {
            clearLegacyCity()
            null
        }
    }
}
