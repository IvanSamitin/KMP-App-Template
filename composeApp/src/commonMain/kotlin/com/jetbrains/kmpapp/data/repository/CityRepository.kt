package com.jetbrains.kmpapp.data.repository

import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.error_handling.onSuccess
import com.jetbrains.kmpapp.domain.model.City
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CityRepository(
    private val api: CinemaApi,
    private val preferencesDataSource: PreferencesDataSource
) {
    val mokkCity = listOf("Саратов", "Энгельс")

    suspend fun getCities(): Result<List<City>, DataError> {
        val response = api.getCity()

        println(response)

        return response
    }

    suspend fun getCity(cityId: Int): Result<City, DataError> = api.getCities(cityId)

//    suspend fun getCities(): Result<List<String>, DataError> {
//        preferencesDataSource.getCities().first()?.let {
//            return Result.Success<List<String>, DataError>(it.toList())
//        }
//
//        val response = fetchCities().onSuccess { preferencesDataSource.saveCities(it.toSet()) }
//
//        return response
//
//    }

//    suspend fun fetchCities(): Result<List<String>, DataError> {
//        return try {
//            Result.Success(mokkCity)
//        } catch (e: Exception) {
//            Result.Error(DataError.Network.SERVER_ERROR)
//        }
//    }

    fun getCurrentCity(): Flow<String?> = preferencesDataSource.getCity()

    suspend fun saveCity(city: String) = preferencesDataSource.saveCity(city)

}

