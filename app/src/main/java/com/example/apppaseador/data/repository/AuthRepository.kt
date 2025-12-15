package com.example.apppaseador.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class AuthRepository(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
        private val AVAILABILITY_KEY = stringPreferencesKey("walker_availability")
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }

    fun getToken(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[TOKEN_KEY]
        }
    }

    suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
            preferences.remove(AVAILABILITY_KEY)
        }
    }

    suspend fun saveAvailability(available: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AVAILABILITY_KEY] = available.toString()
        }
    }

    fun getAvailability(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[AVAILABILITY_KEY]?.toBoolean() ?: false
        }
    }
}

