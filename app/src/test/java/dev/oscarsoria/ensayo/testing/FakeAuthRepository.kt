package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.model.Profile
import dev.oscarsoria.ensayo.domain.model.Session
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.AuthRepository
import dev.oscarsoria.ensayo.domain.repository.AuthResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAuthRepository : AuthRepository {
    private val sessionFlow = MutableStateFlow<Session?>(null)

    // Lo que responderá el "servidor" en la próxima llamada
    var nextResult: AuthResult = AuthResult.Success
    var calls = 0
        private set

    // El perfil que "tiene guardado el servidor"
    var storedProfile = Profile("carpio", emptySet())

    // Si no es null, saveProfile falla con este mensaje
    var saveProfileError: String? = null

    // Lo último que se mandó al registrarse (para comprobarlo en los tests)
    var lastRegisterProfile: Profile? = null
        private set

    override val session: Flow<Session?> = sessionFlow

    // Para tests que necesitan empezar ya con sesión
    fun startSession(email: String = "carpio@example.com") {
        sessionFlow.value = Session(email)
    }

    override suspend fun login(email: String, password: String): AuthResult {
        calls++
        if (nextResult == AuthResult.Success) sessionFlow.value = Session(email)
        return nextResult
    }

    override suspend fun register(email: String, password: String, profile: Profile?): AuthResult {
        lastRegisterProfile = profile
        if (profile != null && nextResult == AuthResult.Success) storedProfile = profile
        return login(email, password)
    }

    override suspend fun logout() {
        sessionFlow.value = null
    }

    override suspend fun loadProfile(): ApiResult<Profile> = ApiResult.Success(storedProfile)

    override suspend fun saveProfile(profile: Profile): ApiResult<Profile> {
        saveProfileError?.let { return ApiResult.Failure(it) }
        storedProfile = profile
        return ApiResult.Success(profile)
    }
}
