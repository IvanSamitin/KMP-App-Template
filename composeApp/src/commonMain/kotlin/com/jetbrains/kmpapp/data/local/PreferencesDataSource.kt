package com.jetbrains.kmpapp.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.jetbrains.kmpapp.domain.model.City
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

open class PreferencesDataSource(private val dataStore: DataStore<Preferences>) {
    open suspend fun saveCity(city: City) {
        dataStore.edit { preferences ->
            preferences[CITY_ID_KEY] = city.id
            preferences[CITY_NAME_KEY] = city.name
            preferences.remove(LEGACY_CITY_KEY)
            preferences.remove(SELECTED_CINEMA_ID_KEY)
        }
    }

    open suspend fun clearLegacyCity() {
        dataStore.edit { preferences ->
            preferences.remove(LEGACY_CITY_KEY)
            preferences.remove(CITY_ID_KEY)
            preferences.remove(CITY_NAME_KEY)
            preferences.remove(SELECTED_CINEMA_ID_KEY)
        }
    }

    open fun getCity(): Flow<City?> = dataStore.data.map { preferences ->
        val id = preferences[CITY_ID_KEY]
        val name = preferences[CITY_NAME_KEY]
        val legacyName = preferences[LEGACY_CITY_KEY]
        if (id != null && name != null) {
            City(id = id, name = name)
        } else if (!legacyName.isNullOrBlank()) {
            City(id = -1, name = legacyName)
        } else {
            null
        }
    }

    open fun getCityId(): Flow<Int?> = dataStore.data.map { preferences ->
        preferences[CITY_ID_KEY]
    }

    open suspend fun saveSelectedCinemaId(cinemaId: Int?) {
        dataStore.edit { preferences ->
            if (cinemaId != null) {
                preferences[SELECTED_CINEMA_ID_KEY] = cinemaId
            } else {
                preferences.remove(SELECTED_CINEMA_ID_KEY)
            }
        }
    }

    open fun getSelectedCinemaId(): Flow<Int?> = dataStore.data.map { preferences ->
        preferences[SELECTED_CINEMA_ID_KEY]
    }

    open suspend fun saveCities(name: Set<String>) {
        dataStore.edit { preferences ->
            preferences[CITIES_KEY] = name
        }
    }

    open fun getCities(): Flow<Set<String>?> {
        val preferences = dataStore.data
        return preferences.map { it[CITIES_KEY] }
    }

    open fun getIsLogin(): Flow<Boolean> {
        val preferences = dataStore.data
        return preferences.map { it[IS_LOGIN_KEY] ?: false }
    }

    open suspend fun saveIsLogin(isLogin: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_LOGIN_KEY] = isLogin
        }
    }

    companion object Companion {
        private val CITY_ID_KEY = intPreferencesKey("city_id")
        private val SELECTED_CINEMA_ID_KEY = intPreferencesKey("selected_cinema_id")
        private val CITY_NAME_KEY = stringPreferencesKey("city_name")
        private val LEGACY_CITY_KEY = stringPreferencesKey("city")
        private val CITIES_KEY = stringSetPreferencesKey("cities")
        private val IS_LOGIN_KEY = booleanPreferencesKey("is_login")
    }
}
