package dev.oscarsoria.ensayo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SharedSetlistDao {
    @Query("SELECT * FROM shared_setlists ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<SharedSetlistEntity>>

    @Query("SELECT * FROM shared_setlists WHERE id = :id")
    fun observeById(id: String): Flow<SharedSetlistEntity?>

    @Query("SELECT * FROM shared_songs WHERE setlistId = :setlistId ORDER BY position")
    fun observeSongs(setlistId: String): Flow<List<SharedSongEntity>>

    @Query("SELECT * FROM shared_songs WHERE setlistId = :setlistId AND songId = :songId")
    fun observeSong(setlistId: String, songId: String): Flow<SharedSongEntity?>

    @Insert
    suspend fun insertSetlists(setlists: List<SharedSetlistEntity>)

    @Insert
    suspend fun insertSongs(songs: List<SharedSongEntity>)

    // Las canciones se borran solas por el ON DELETE CASCADE
    @Query("DELETE FROM shared_setlists")
    suspend fun clear()

    @Query("DELETE FROM shared_setlists WHERE id = :id")
    suspend fun delete(id: String)

    // Todo o nada: quien esté mirando la lista nunca la ve a medio cambiar
    @Transaction
    suspend fun replaceAll(setlists: List<SharedSetlistEntity>, songs: List<SharedSongEntity>) {
        clear()
        insertSetlists(setlists)
        insertSongs(songs)
    }

    // Tras editar uno (si soy EDITOR): cambia solo ese setlist y sus canciones
    @Transaction
    suspend fun replaceOne(setlist: SharedSetlistEntity, songs: List<SharedSongEntity>) {
        delete(setlist.id)
        insertSetlists(listOf(setlist))
        insertSongs(songs)
    }
}
