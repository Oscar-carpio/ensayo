package dev.oscarsoria.ensayo.ui.cuenta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.model.Avatar
import dev.oscarsoria.ensayo.domain.model.Instrument
import dev.oscarsoria.ensayo.domain.model.Profile
import dev.oscarsoria.ensayo.domain.model.ThemeMode
import dev.oscarsoria.ensayo.domain.repository.ApiResult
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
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
            sync.pendingChanges,
            preferences.themeMode,
            form
        ) { session, lastSync, pending, themeMode, current ->
            current.copy(
                session = session,
                lastSync = lastSync,
                pendingChanges = pending,
                themeMode = themeMode
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CuentaUiState()
        )

    init {
        // Cada vez que pasamos de "sin sesión" a "con sesión", traemos el perfil
        viewModelScope.launch {
            auth.session
                .map { it != null }
                .distinctUntilChanged()
                .collect { loggedIn -> if (loggedIn) loadProfile() }
        }
    }

    fun onEmailChange(value: String) = form.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = form.update { it.copy(password = value, error = null) }

    fun onDisplayNameChange(value: String) =
        form.update { it.copy(displayName = value, profileMessage = null) }

    // Si estaba marcado lo quita; si no, lo añade
    fun onInstrumentToggle(instrument: Instrument) = form.update {
        val updated = if (instrument in it.instruments) {
            it.instruments - instrument
        } else {
            it.instruments + instrument
        }
        it.copy(instruments = updated, profileMessage = null)
    }

    // null = volver a las iniciales. Se guarda al pulsar "Guardar perfil", como el resto
    fun onAvatarSelect(avatar: Avatar?) =
        form.update { it.copy(avatar = avatar, profileMessage = null) }

    // take(): si pegas un texto muy largo, se corta en el límite del servidor
    fun onBioChange(value: String) =
        form.update { it.copy(bio = value.take(Profile.MAX_BIO), profileMessage = null) }

    fun onCityChange(value: String) =
        form.update { it.copy(city = value.take(Profile.MAX_CITY), profileMessage = null) }

    fun login() = submit { email, password -> auth.login(email, password) }

    fun register() = submit { email, password ->
        val current = form.value
        auth.register(email, password, Profile(current.displayName, current.instruments))
    }

    fun logout() {
        form.value = CuentaUiState()
        viewModelScope.launch { auth.logout() }
    }

    fun onThemeModeChange(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun saveProfile() {
        val current = form.value
        if (!current.canSaveProfile) return
        form.update { it.copy(isSavingProfile = true, profileMessage = null) }
        viewModelScope.launch {
            val profile = current.toProfile()
            val message = when (val result = auth.saveProfile(profile)) {
                is ApiResult.Success -> "Perfil guardado"
                is ApiResult.Failure -> result.message
            }
            form.update { it.copy(isSavingProfile = false, profileMessage = message) }
        }
    }

    fun syncNow() {
        if (form.value.isSyncing) return
        form.update { it.copy(isSyncing = true, syncMessage = null) }
        viewModelScope.launch {
            val message = when (val result = sync.sync()) {
                is SyncResult.Success -> syncSuccessMessage(result)
                is SyncResult.Failure -> result.message
            }
            form.update { it.copy(isSyncing = false, syncMessage = message) }
        }
    }

    private suspend fun loadProfile() {
        // Si falla (sin internet), no pasa nada: se queda lo que hubiera
        val result = auth.loadProfile()
        if (result is ApiResult.Success) {
            form.update {
                it.copy(
                    displayName = result.value.displayName,
                    instruments = result.value.instruments,
                    avatar = result.value.avatar,
                    bio = result.value.bio,
                    city = result.value.city
                )
            }
        }
    }

    private fun submit(action: suspend (String, String) -> AuthResult) {
        val current = form.value
        if (!current.canSubmit) return
        form.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = action(current.email, current.password)) {
                AuthResult.Success -> {
                    // Limpiamos el formulario pero NO el perfil (puede que ya se haya cargado)
                    form.update {
                        CuentaUiState(
                            displayName = it.displayName,
                            instruments = it.instruments,
                            avatar = it.avatar,
                            bio = it.bio,
                            city = it.city
                        )
                    }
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

// Guía 31: si el servidor rechazó algo, se dice qué para que puedas revisarlo
internal fun syncSuccessMessage(result: SyncResult.Success): String {
    val base = "Sincronizado: ${result.uploaded} subidos, ${result.downloaded} recibidos"
    return if (result.rejected.isEmpty()) {
        base
    } else {
        "$base. No se pudieron subir: ${result.rejected.joinToString(", ")}"
    }
}
