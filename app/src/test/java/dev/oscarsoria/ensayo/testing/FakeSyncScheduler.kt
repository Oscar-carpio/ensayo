package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.repository.SyncScheduler

// No programa nada de verdad: solo cuenta cuántas veces la llaman
class FakeSyncScheduler : SyncScheduler {
    var periodicStarts = 0
        private set
    var requests = 0
        private set
    var cancels = 0
        private set

    override fun startPeriodic() {
        periodicStarts++
    }

    override fun requestSync() {
        requests++
    }

    override fun cancelAll() {
        cancels++
    }
}
