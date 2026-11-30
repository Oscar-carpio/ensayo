package com.example.ensayo.ui.cuenta

import com.example.ensayo.domain.model.Session

data class CuentaUiState(
    val session: Session? = null,
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val lastSync: Long? = null,
    val isSyncing: Boolean = false,
    val syncMessage: String? = null
) {
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.length >= MIN_PASSWORD && !isLoading

    companion object {
        const val MIN_PASSWORD = 8
    }
}
