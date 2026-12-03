package dev.oscarsoria.ensayo.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.oscarsoria.ensayo.domain.repository.SyncRepository

// El trabajo que WorkManager ejecuta en segundo plano, aunque la app esté cerrada.
// Context y WorkerParameters los pone WorkManager (@Assisted); el resto, Hilt.
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val sync: SyncRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = when (decideSync(sync.sync(), runAttemptCount)) {
        SyncDecision.DONE -> Result.success()
        SyncDecision.RETRY -> Result.retry()
        SyncDecision.GIVE_UP -> Result.failure()
    }
}
