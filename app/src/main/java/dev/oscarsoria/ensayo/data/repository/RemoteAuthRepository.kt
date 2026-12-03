package dev.oscarsoria.ensayo.data.repository

import dev.oscarsoria.ensayo.data.remote.EnsayoApi
import dev.oscarsoria.ensayo.data.remote.dto.CredentialsDto
import dev.oscarsoria.ensayo.data.remote.dto.TokenDto
import dev.oscarsoria.ensayo.data.session.TokenStore
import dev.oscarsoria.ensayo.domain.model.Session
import dev.oscarsoria.ensayo.domain.repository.AuthRepository
import dev.oscarsoria.ensayo.domain.repository.AuthResult
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class RemoteAuthRepository @Inject constructor(
    private val api: EnsayoApi,
    private val tokenStore: TokenStore
) : AuthRepository {

    override val session: Flow<Session?> =
        tokenStore.session.map { stored -> stored?.let { Session(it.email) } }

    override suspend fun login(email: String, password: String): AuthResult =
        authenticate(email) { normalized -> api.login(CredentialsDto(normalized, password)) }

    override suspend fun register(email: String, password: String): AuthResult =
        authenticate(email) { normalized -> api.register(CredentialsDto(normalized, password)) }

    override suspend fun logout() = tokenStore.clear()

    private suspend fun authenticate(
        email: String,
        call: suspend (String) -> TokenDto
    ): AuthResult {
        val normalized = email.trim().lowercase()
        return try {
            val response = call(normalized)
            tokenStore.save(response.token, normalized, response.expiresAt)
            AuthResult.Success
        } catch (e: HttpException) {
            AuthResult.Failure(authErrorMessage(e.code()))
        } catch (e: IOException) {
            AuthResult.Failure("No se puede conectar con el servidor. ¿Está arrancado?")
        }
    }
}

internal fun authErrorMessage(code: Int): String = when (code) {
    400 -> "Revisa el email y la contraseña (mínimo 8 caracteres)"
    401 -> "Email o contraseña incorrectos"
    409 -> "Ese email ya tiene cuenta. Prueba a entrar."
    else -> "Error del servidor ($code)"
}
