package dev.oscarsoria.ensayo.ui.cuenta

import dev.oscarsoria.ensayo.domain.model.Instrument
import dev.oscarsoria.ensayo.domain.model.Session
import dev.oscarsoria.ensayo.domain.model.ThemeMode

data class CuentaUiState(
    val session: Session? = null,
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val lastSync: Long? = null,
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    // Perfil: se rellena al crear cuenta y se puede cambiar después
    val displayName: String = "",
    val instruments: Set<Instrument> = emptySet(),
    val isSavingProfile: Boolean = false,
    val profileMessage: String? = null
) {
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.length >= MIN_PASSWORD && !isLoading

    val canSaveProfile: Boolean
        get() = displayName.trim().length >= MIN_NAME && !isSavingProfile

    companion object {
        const val MIN_PASSWORD = 8
        const val MIN_NAME = 2
    }
}
