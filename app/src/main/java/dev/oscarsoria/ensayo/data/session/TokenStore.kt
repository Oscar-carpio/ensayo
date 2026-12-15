package dev.oscarsoria.ensayo.data.session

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

    private val safeData: Flow<Preferences> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }

    val session: Flow<StoredSession?> = safeData.map { prefs ->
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

    // El serverTime de la última sincronización correcta (null = nunca)
    val lastSync: Flow<Long?> = safeData.map { prefs -> prefs[LAST_SYNC] }

    suspend fun currentToken(): String? = session.first()?.token

    // De qué cuenta son las canciones y setlists del móvil (null = de ninguna todavía).
    // OJO: clear() no lo borra. Así, al entrar, sabemos si es la misma cuenta u otra.
    suspend fun dataOwner(): String? = safeData.first()[DATA_OWNER]

    suspend fun saveDataOwner(email: String) {
        dataStore.edit { prefs -> prefs[DATA_OWNER] = email }
    }

    // Para móviles que ya tenían sesión antes de esta guía: la cuenta actual es la dueña
    suspend fun adoptDataOwner(email: String) {
        dataStore.edit { prefs -> if (prefs[DATA_OWNER] == null) prefs[DATA_OWNER] = email }
    }

    suspend fun save(token: String, email: String, expiresAt: Long) {
        dataStore.edit { prefs ->
            prefs[TOKEN] = token
            prefs[EMAIL] = email
            prefs[EXPIRES_AT] = expiresAt
        }
    }

    suspend fun saveLastSync(serverTime: Long) {
        dataStore.edit { prefs -> prefs[LAST_SYNC] = serverTime }
    }

    // Al cerrar sesión olvidamos también la última sync: la próxima cuenta empieza de cero
    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(TOKEN)
            prefs.remove(EMAIL)
            prefs.remove(EXPIRES_AT)
            prefs.remove(LAST_SYNC)
        }
    }

    private companion object {
        val TOKEN = stringPreferencesKey("auth_token")
        val EMAIL = stringPreferencesKey("auth_email")
        val EXPIRES_AT = longPreferencesKey("auth_expires_at")
        val LAST_SYNC = longPreferencesKey("last_sync")
        val DATA_OWNER = stringPreferencesKey("data_owner")
    }
}
