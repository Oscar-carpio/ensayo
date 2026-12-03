package dev.oscarsoria.ensayo.domain.repository

import dev.oscarsoria.ensayo.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    // null = no hay sesión iniciada
    val session: Flow<Session?>

    suspend fun login(email: String, password: String): AuthResult

    suspend fun register(email: String, password: String): AuthResult

    suspend fun logout()
}

sealed interface AuthResult {
    data object Success : AuthResult

    data class Failure(val message: String) : AuthResult
}
