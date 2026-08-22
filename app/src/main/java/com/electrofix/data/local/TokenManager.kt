package com.electrofix.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.authDataStore by preferencesDataStore(name = "electrofix_auth")

/**
 * Menyimpan JWT access/refresh token + info role secara lokal (DataStore),
 * supaya user tidak perlu login ulang setiap buka app.
 */
class TokenManager(private val context: Context) {

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_ROLE = stringPreferencesKey("user_role")
        val USER_NAME = stringPreferencesKey("user_name")
    }

    val accessTokenFlow: Flow<String?> = context.authDataStore.data.map { it[Keys.ACCESS_TOKEN] }
    val userRoleFlow: Flow<String?> = context.authDataStore.data.map { it[Keys.USER_ROLE] }
    val isLoggedInFlow: Flow<Boolean> = context.authDataStore.data.map { !it[Keys.ACCESS_TOKEN].isNullOrBlank() }

    suspend fun getAccessToken(): String? = context.authDataStore.data.first()[Keys.ACCESS_TOKEN]
    suspend fun getRefreshToken(): String? = context.authDataStore.data.first()[Keys.REFRESH_TOKEN]
    suspend fun getUserId(): String? = context.authDataStore.data.first()[Keys.USER_ID]
    suspend fun getUserRole(): String? = context.authDataStore.data.first()[Keys.USER_ROLE]

    suspend fun saveSession(accessToken: String, refreshToken: String, userId: String, role: String, name: String) {
        context.authDataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            prefs[Keys.USER_ID] = userId
            prefs[Keys.USER_ROLE] = role
            prefs[Keys.USER_NAME] = name
        }
    }

    suspend fun updateAccessToken(accessToken: String) {
        context.authDataStore.edit { prefs -> prefs[Keys.ACCESS_TOKEN] = accessToken }
    }

    suspend fun clearSession() {
        context.authDataStore.edit { it.clear() }
    }
}
