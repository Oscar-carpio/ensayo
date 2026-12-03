package dev.oscarsoria.ensayo.ui.cuenta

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
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.length >= MIN_PASSWORD && !isLoading

    companion object {
        const val MIN_PASSWORD = 8
    }
}
