package com.example.ensayo.data.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class StoredSession(val token: String, val email: String)

class TokenStore @Inject constructor(private val dataStore: DataStore<Preferences>) {

    val session: Flow<StoredSession?> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val token = prefs[TOKEN]
            val email = prefs[EMAIL]
            val expiresAt = prefs[EXPIRES_AT] ?: 0L
            // Un token caducado es como no tener ninguno
            if (token != null && email != null && expiresAt > System.currentTimeMillis()) {
                StoredSession(token, email)
            } else {
                null
            }
        }

    suspend fun currentToken(): String? = session.first()?.token

    suspend fun save(token: String, email: String, expiresAt: Long) {
        dataStore.edit { prefs ->
            prefs[TOKEN] = token
            prefs[EMAIL] = email
            prefs[EXPIRES_AT] = expiresAt
        }
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(TOKEN)
            prefs.remove(EMAIL)
            prefs.remove(EXPIRES_AT)
        }
    }

    private companion object {
        val TOKEN = stringPreferencesKey("auth_token")
        val EMAIL = stringPreferencesKey("auth_email")
        val EXPIRES_AT = longPreferencesKey("auth_expires_at")
    }
}
