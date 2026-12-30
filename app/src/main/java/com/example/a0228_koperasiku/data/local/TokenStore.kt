package com.example.a0228_koperasiku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "koperasiku_session")

data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val role: String = "",
    val userId: Int = 0,
    val nama: String = ""
)

class TokenStore(private val context: Context) {
    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val ROLE = stringPreferencesKey("role")
        val USER_ID = intPreferencesKey("user_id")
        val NAMA = stringPreferencesKey("nama")
    }

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[Keys.ACCESS_TOKEN].orEmpty(),
            refreshToken = prefs[Keys.REFRESH_TOKEN].orEmpty(),
            role = prefs[Keys.ROLE].orEmpty(),
            userId = prefs[Keys.USER_ID] ?: 0,
            nama = prefs[Keys.NAMA].orEmpty()
        )
    }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        role: String,
        userId: Int,
        nama: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            prefs[Keys.ROLE] = role
            prefs[Keys.USER_ID] = userId
            prefs[Keys.NAMA] = nama
        }
    }

    suspend fun updateAccessToken(accessToken: String) {
        context.dataStore.edit { prefs -> prefs[Keys.ACCESS_TOKEN] = accessToken }
    }

    suspend fun getAccessToken(): String = sessionFlow.first().accessToken
    suspend fun getRefreshToken(): String = sessionFlow.first().refreshToken
    suspend fun clear() { context.dataStore.edit { it.clear() } }
}


