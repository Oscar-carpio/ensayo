package dev.oscarsoria.ensayo.data.sync

import dev.oscarsoria.ensayo.domain.repository.AuthRepository
import dev.oscarsoria.ensayo.domain.repository.SyncRepository
import dev.oscarsoria.ensayo.domain.repository.SyncScheduler
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Las reglas de la sincronización automática:
// - Sin sesión: nada programado.
// - Con sesión: una sync periódica y, además, una cada vez que hay cambios nuevos.
@Singleton
class AutoSync @Inject constructor(
    private val auth: AuthRepository,
    private val sync: SyncRepository,
    private val scheduler: SyncScheduler
) {
    fun start(scope: CoroutineScope) {
        scope.launch {
            auth.session
                .map { it != null }
                .distinctUntilChanged()
                // collectLatest: si cierras sesión, deja de vigilar los cambios
                .collectLatest { loggedIn ->
                    if (loggedIn) {
                        scheduler.startPeriodic()
                        watchPendingChanges()
                    } else {
                        scheduler.cancelAll()
                    }
                }
        }
    }

    // Solo pedimos sync cuando el número de pendientes SUBE (has guardado algo).
    // Mientras se sube, el número baja y no hace falta pedir otra.
    private suspend fun watchPendingChanges() {
        var previous = 0
        sync.pendingChanges.collect { count ->
            if (count > previous) scheduler.requestSync()
            previous = count
        }
    }
}
