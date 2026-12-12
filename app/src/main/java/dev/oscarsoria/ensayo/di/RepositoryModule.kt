package dev.oscarsoria.ensayo.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.oscarsoria.ensayo.data.live.RemoteLiveRepository
import dev.oscarsoria.ensayo.data.notes.RemoteNotesRepository
import dev.oscarsoria.ensayo.data.preferences.DataStorePreferencesRepository
import dev.oscarsoria.ensayo.data.repository.OfflineSetlistRepository
import dev.oscarsoria.ensayo.data.repository.OfflineSongRepository
import dev.oscarsoria.ensayo.data.repository.RemoteAuthRepository
import dev.oscarsoria.ensayo.data.sharing.RemoteSharingRepository
import dev.oscarsoria.ensayo.data.sync.RemoteSyncRepository
import dev.oscarsoria.ensayo.data.sync.WorkManagerSyncScheduler
import dev.oscarsoria.ensayo.domain.repository.AuthRepository
import dev.oscarsoria.ensayo.domain.repository.LiveRepository
import dev.oscarsoria.ensayo.domain.repository.NotesRepository
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import dev.oscarsoria.ensayo.domain.repository.SyncRepository
import dev.oscarsoria.ensayo.domain.repository.SyncScheduler
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSongRepository(impl: OfflineSongRepository): SongRepository

    @Binds
    @Singleton
    abstract fun bindSetlistRepository(impl: OfflineSetlistRepository): SetlistRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: RemoteAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(
        impl: DataStorePreferencesRepository
    ): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindSyncRepository(impl: RemoteSyncRepository): SyncRepository

    @Binds
    @Singleton
    abstract fun bindLiveRepository(impl: RemoteLiveRepository): LiveRepository

    @Binds
    @Singleton
    abstract fun bindSyncScheduler(impl: WorkManagerSyncScheduler): SyncScheduler

    @Binds
    @Singleton
    abstract fun bindSharingRepository(impl: RemoteSharingRepository): SharingRepository

    @Binds
    @Singleton
    abstract fun bindNotesRepository(impl: RemoteNotesRepository): NotesRepository
}
