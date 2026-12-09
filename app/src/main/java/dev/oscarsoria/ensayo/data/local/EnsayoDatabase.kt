package dev.oscarsoria.ensayo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        SongEntity::class,
        SetlistEntity::class,
        SetlistSongEntity::class,
        SharedSetlistEntity::class,
        SharedSongEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class EnsayoDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao

    abstract fun setlistDao(): SetlistDao

    abstract fun sharedSetlistDao(): SharedSetlistDao
}
