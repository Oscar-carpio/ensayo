package com.example.ensayo.di

import com.example.ensayo.data.preferences.DataStorePreferencesRepository
import com.example.ensayo.data.repository.OfflineSetlistRepository
import com.example.ensayo.data.repository.OfflineSongRepository
import com.example.ensayo.data.repository.RemoteAuthRepository
import com.example.ensayo.data.sync.RemoteSyncRepository
import com.example.ensayo.domain.repository.AuthRepository
import com.example.ensayo.domain.repository.PreferencesRepository
import com.example.ensayo.domain.repository.SetlistRepository
import com.example.ensayo.domain.repository.SongRepository
import com.example.ensayo.domain.repository.SyncRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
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
}
