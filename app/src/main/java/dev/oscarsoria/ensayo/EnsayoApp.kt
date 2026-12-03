package dev.oscarsoria.ensayo

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import dev.oscarsoria.ensayo.data.local.SampleDataSeeder
import dev.oscarsoria.ensayo.data.sync.AutoSync
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Configuration.Provider: le decimos a WorkManager que cree los workers con Hilt
@HiltAndroidApp
class EnsayoApp :
    Application(),
    Configuration.Provider {
    @Inject lateinit var seeder: SampleDataSeeder

    @Inject lateinit var workerFactory: HiltWorkerFactory

    @Inject lateinit var autoSync: AutoSync

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        appScope.launch { seeder.seedIfEmpty() }
        autoSync.start(appScope)
    }
}
