package dev.oscarsoria.ensayo.ui.cuenta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.model.ThemeMode
import dev.oscarsoria.ensayo.domain.repository.AuthRepository
import dev.oscarsoria.ensayo.domain.repository.AuthResult
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import dev.oscarsoria.ensayo.domain.repository.SyncRepository
import dev.oscarsoria.ensayo.domain.repository.SyncResult
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CuentaViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val sync: SyncRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {

    private val form = MutableStateFlow(CuentaUiState())

    val uiState: StateFlow<CuentaUiState> =
        combine(
            auth.session,
            sync.lastSync,
            preferences.themeMode,
            form
        ) { session, lastSync, themeMode, current ->
            current.copy(session = session, lastSync = lastSync, themeMode = themeMode)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CuentaUiState()
        )

    fun onEmailChange(value: String) = form.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = form.update { it.copy(password = value, error = null) }

    fun login() = submit { email, password -> auth.login(email, password) }

    fun register() = submit { email, password -> auth.register(email, password) }

    fun logout() {
        form.update { it.copy(syncMessage = null) }
        viewModelScope.launch { auth.logout() }
    }

    fun onThemeModeChange(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun syncNow() {
        if (form.value.isSyncing) return
        form.update { it.copy(isSyncing = true, syncMessage = null) }
        viewModelScope.launch {
            val message = when (val result = sync.sync()) {
                is SyncResult.Success ->
                    "Sincronizado: ${result.uploaded} subidos, ${result.downloaded} recibidos"
                is SyncResult.Failure -> result.message
            }
            form.update { it.copy(isSyncing = false, syncMessage = message) }
        }
    }

    private fun submit(action: suspend (String, String) -> AuthResult) {
        val current = form.value
        if (!current.canSubmit) return
        form.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = action(current.email, current.password)) {
                AuthResult.Success -> {
                    form.value = CuentaUiState()
                    // Nada más entrar, sincronizamos
                    syncNow()
                }
                is AuthResult.Failure -> form.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }
}
