package com.example.ensayo.ui.cuenta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ensayo.domain.repository.AuthRepository
import com.example.ensayo.domain.repository.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CuentaViewModel @Inject constructor(private val auth: AuthRepository) : ViewModel() {

    // Lo que el usuario escribe vive aquí; la sesión viene del repositorio
    private val form = MutableStateFlow(CuentaUiState())

    val uiState: StateFlow<CuentaUiState> =
        combine(auth.session, form) { session, current -> current.copy(session = session) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = CuentaUiState()
            )

    fun onEmailChange(value: String) = form.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = form.update { it.copy(password = value, error = null) }

    fun login() = submit { email, password -> auth.login(email, password) }

    fun register() = submit { email, password -> auth.register(email, password) }

    fun logout() {
        viewModelScope.launch { auth.logout() }
    }

    private fun submit(action: suspend (String, String) -> AuthResult) {
        val current = form.value
        if (!current.canSubmit) return
        form.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = action(current.email, current.password)) {
                AuthResult.Success -> form.value = CuentaUiState()
                is AuthResult.Failure -> form.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }
}
