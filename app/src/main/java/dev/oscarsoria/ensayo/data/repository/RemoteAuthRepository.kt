package dev.oscarsoria.ensayo.data.repository

import dev.oscarsoria.ensayo.data.local.SharedSetlistDao
import dev.oscarsoria.ensayo.data.remote.EnsayoApi
import dev.oscarsoria.ensayo.data.remote.apiCall
import dev.oscarsoria.ensayo.data.remote.dto.CredentialsDto
import dev.oscarsoria.ensayo.data.remote.dto.ProfileRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.RegisterDto
import dev.oscarsoria.ensayo.data.remote.dto.TokenDto
import dev.oscarsoria.ensayo.data.session.TokenStore
import dev.oscarsoria.ensayo.data.sharing.InvitationStore
import dev.oscarsoria.ensayo.data.sharing.toNames
import dev.oscarsoria.ensayo.data.sharing.toProfile
import dev.oscarsoria.ensayo.data.sync.LocalDataGuard
import dev.oscarsoria.ensayo.domain.model.Profile
import dev.oscarsoria.ensayo.domain.model.Session
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.AuthRepository
import dev.oscarsoria.ensayo.domain.repository.AuthResult
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class RemoteAuthRepository @Inject constructor(
    private val api: EnsayoApi,
    private val tokenStore: TokenStore,
    private val sharedSetlistDao: SharedSetlistDao,
    private val invitationStore: InvitationStore,
    private val localDataGuard: LocalDataGuard
) : AuthRepository {

    override val session: Flow<Session?> =
        tokenStore.session.map { stored -> stored?.let { Session(it.email) } }

    override suspend fun login(email: String, password: String): AuthResult =
        authenticate(email) { normalized -> api.login(CredentialsDto(normalized, password)) }

    override suspend fun register(email: String, password: String, profile: Profile?): AuthResult =
        authenticate(email) { normalized ->
            api.register(
                RegisterDto(
                    email = normalized,
                    password = password,
                    // En blanco = que el servidor ponga el nombre por defecto
                    displayName = profile?.displayName?.trim()?.ifBlank { null },
                    instruments = profile?.instruments.orEmpty().toNames()
                )
            )
        }

    // Lo que me compartieron y mis invitaciones son de esta cuenta: al salir, fuera del móvil
    override suspend fun logout() {
        tokenStore.clear()
        sharedSetlistDao.clear()
        invitationStore.clear()
    }

    override suspend fun loadProfile(): ApiResult<Profile> =
        apiCall { api.getProfile().toProfile() }

    // Sin avatar se manda "" (= quítalo); la bio y la ciudad, sin espacios en los lados
    override suspend fun saveProfile(profile: Profile): ApiResult<Profile> = apiCall {
        api.putProfile(
            ProfileRequestDto(
                displayName = profile.displayName.trim(),
                instruments = profile.instruments.toNames(),
                avatar = profile.avatar?.name.orEmpty(),
                bio = profile.bio.trim(),
                city = profile.city.trim()
            )
        ).toProfile()
    }

    private suspend fun authenticate(
        email: String,
        call: suspend (String) -> TokenDto
    ): AuthResult {
        val normalized = email.trim().lowercase()
        return try {
            val response = call(normalized)
            // Antes de guardar el token: si es otra cuenta, se limpian los datos del móvil
            localDataGuard.prepareFor(normalized)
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
