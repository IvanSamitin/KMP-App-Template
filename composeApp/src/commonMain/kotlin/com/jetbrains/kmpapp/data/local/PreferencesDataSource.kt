package com.jetbrains.kmpapp.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PreferencesDataSource(
    private val dataStore: DataStore<Preferences>
) {
    suspend fun saveCity(name: String) {
        dataStore.edit { preferences ->
            preferences[CITY_KEY] = name
        }
    }

    fun getCity(): Flow<String?> {
        val preferences = dataStore.data
        return preferences.map { it[CITY_KEY] }
    }

    suspend fun saveCities(name: Set<String>) {
        dataStore.edit { preferences ->
            preferences[CITIES_KEY] = name
        }
    }

    fun getCities(): Flow<Set<String>?> {
        val preferences = dataStore.data
        return preferences.map { it[CITIES_KEY] }
    }

    fun getIsLogin(): Flow<Boolean> {
        val preferences = dataStore.data
        return preferences.map { it[IS_LOGIN_KEY] ?: false }
    }

    suspend fun saveIsLogin(isLogin: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_LOGIN_KEY] = isLogin
        }
    }

    companion object Companion {
        private val CITY_KEY = stringPreferencesKey("city")

        private val CITIES_KEY = stringSetPreferencesKey("cities")

        private val IS_LOGIN_KEY = booleanPreferencesKey("is_login")
    }
}