package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.model.Session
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

    override val session: Flow<Session?> = sessionFlow

    override suspend fun login(email: String, password: String): AuthResult {
        calls++
        if (nextResult == AuthResult.Success) sessionFlow.value = Session(email)
        return nextResult
    }

    override suspend fun register(email: String, password: String): AuthResult =
        login(email, password)

    override suspend fun logout() {
        sessionFlow.value = null
    }
}
