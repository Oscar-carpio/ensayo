package dev.oscarsoria.ensayo.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CredentialsDto(val email: String, val password: String)

@Serializable
data class TokenDto(val token: String, val expiresAt: Long)
