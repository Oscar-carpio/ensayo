package dev.oscarsoria.ensayo.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.oscarsoria.ensayo.data.local.EnsayoDatabase
import dev.oscarsoria.ensayo.data.local.MIGRATION_1_2
import dev.oscarsoria.ensayo.data.local.MIGRATION_2_3
import dev.oscarsoria.ensayo.data.local.MIGRATION_3_4
import dev.oscarsoria.ensayo.data.local.SetlistDao
import dev.oscarsoria.ensayo.data.local.SharedSetlistDao
import dev.oscarsoria.ensayo.data.local.SongDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): EnsayoDatabase =
        Room.databaseBuilder(context, EnsayoDatabase::class.java, "ensayo.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .build()

    @Provides
    fun provideSongDao(database: EnsayoDatabase): SongDao = database.songDao()

    @Provides
    fun provideSetlistDao(database: EnsayoDatabase): SetlistDao = database.setlistDao()

    @Provides
    fun provideSharedSetlistDao(database: EnsayoDatabase): SharedSetlistDao =
        database.sharedSetlistDao()
}
