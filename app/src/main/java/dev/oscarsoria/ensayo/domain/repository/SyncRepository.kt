package dev.oscarsoria.ensayo.domain.repository

import kotlinx.coroutines.flow.Flow

interface SyncRepository {
    // Cuándo fue la última sincronización correcta (null = nunca)
    val lastSync: Flow<Long?>

    suspend fun sync(): SyncResult
}

sealed interface SyncResult {
    data class Success(val uploaded: Int, val downloaded: Int) : SyncResult

    data class Failure(val message: String) : SyncResult
}
