package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.repository.SyncRepository
import dev.oscarsoria.ensayo.domain.repository.SyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSyncRepository : SyncRepository {
    private val lastSyncFlow = MutableStateFlow<Long?>(null)

    // Los tests lo cambian para simular que guardas (sube) o que se sube (baja)
    val pending = MutableStateFlow(0)

    var nextResult: SyncResult = SyncResult.Success(uploaded = 2, downloaded = 3)
    var calls = 0
        private set

    override val lastSync: Flow<Long?> = lastSyncFlow

    override val pendingChanges: Flow<Int> = pending

    override suspend fun sync(): SyncResult {
        calls++
        if (nextResult is SyncResult.Success) lastSyncFlow.value = 1_000L
        return nextResult
    }
}
