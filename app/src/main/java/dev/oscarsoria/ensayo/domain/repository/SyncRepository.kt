package dev.oscarsoria.ensayo.domain.repository

import kotlinx.coroutines.flow.Flow

interface SyncRepository {
    // Cuándo fue la última sincronización correcta (null = nunca)
    val lastSync: Flow<Long?>

    // Cuántas canciones y setlists hay en el móvil esperando a subirse
    val pendingChanges: Flow<Int>

    suspend fun sync(): SyncResult
}

sealed interface SyncResult {
    data class Success(val uploaded: Int, val downloaded: Int) : SyncResult

    // canRetry = merece la pena volver a intentarlo más tarde
    // (sin internet, servidor caído...). Con la sesión caducada, no.
    data class Failure(val message: String, val canRetry: Boolean = false) : SyncResult
}
