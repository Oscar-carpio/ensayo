package dev.oscarsoria.ensayo.domain.repository

// Decide CUÁNDO se sincroniza, sin saber CÓMO.
// La versión real usa WorkManager; en los tests usamos una falsa que cuenta llamadas.
interface SyncScheduler {
    // Sincronizar cada pocas horas, aunque no abras la app
    fun startPeriodic()

    // Sincronizar pronto (en cuanto haya internet)
    fun requestSync()

    // Al cerrar sesión: no sincronizar más
    fun cancelAll()
}
