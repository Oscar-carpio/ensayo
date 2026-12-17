package dev.oscarsoria.ensayo.domain.repository

import dev.oscarsoria.ensayo.domain.model.Profile
import dev.oscarsoria.ensayo.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    // null = no hay sesión iniciada
    val session: Flow<Session?>

    suspend fun login(email: String, password: String): AuthResult

    // profile es opcional: sin él, el servidor usa lo de antes de la @ como nombre
    suspend fun register(email: String, password: String, profile: Profile? = null): AuthResult

    suspend fun logout()

    suspend fun loadProfile(): ApiResult<Profile>

    suspend fun saveProfile(profile: Profile): ApiResult<Profile>
}

sealed interface AuthResult {
    data object Success : AuthResult

    data class Failure(val message: String) : AuthResult
}
