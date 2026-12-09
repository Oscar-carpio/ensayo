package dev.oscarsoria.ensayo.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CredentialsDto(val email: String, val password: String)

// Registro: lo de siempre + nombre e instrumentos (opcionales en el servidor)
@Serializable
data class RegisterDto(
    val email: String,
    val password: String,
    val displayName: String?,
    val instruments: List<String>
)

@Serializable
data class TokenDto(val token: String, val expiresAt: Long)
