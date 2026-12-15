package dev.oscarsoria.ensayo.ui.cuenta

import dev.oscarsoria.ensayo.domain.model.Avatar
import dev.oscarsoria.ensayo.domain.model.Instrument
import dev.oscarsoria.ensayo.domain.model.Profile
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
    val pendingChanges: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    // Perfil: se rellena al crear cuenta y se puede cambiar después
    val displayName: String = "",
    val instruments: Set<Instrument> = emptySet(),
    // Guía 25: null = sin avatar (se ven tus iniciales)
    val avatar: Avatar? = null,
    val bio: String = "",
    val city: String = "",
    val isSavingProfile: Boolean = false,
    val profileMessage: String? = null
) {
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.length >= MIN_PASSWORD && !isLoading

    val canSaveProfile: Boolean
        get() = displayName.trim().length >= MIN_NAME && !isSavingProfile

    // Cuántas letras te quedan para la bio (el contador sale debajo de la caja)
    val bioRemaining: Int
        get() = Profile.MAX_BIO - bio.length

    // Lo que se manda al servidor al pulsar "Guardar perfil"
    fun toProfile() = Profile(
        displayName = displayName.trim(),
        instruments = instruments,
        avatar = avatar,
        bio = bio.trim(),
        city = city.trim()
    )

    companion object {
        const val MIN_PASSWORD = 8
        const val MIN_NAME = 2
    }
}
