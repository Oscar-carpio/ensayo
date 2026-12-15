package dev.oscarsoria.ensayo.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import dev.oscarsoria.ensayo.domain.util.moved
import kotlinx.coroutines.flow.Flow

@Dao
interface SetlistDao {
    @Query("SELECT * FROM setlists WHERE deleted = 0 ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<SetlistEntity>>

    // Setlists con fecha desde :from (hoy), el más cercano primero, con su nº de canciones
    @Query(
        """
        SELECT setlists.*, (
            SELECT COUNT(*) FROM setlist_songs
            INNER JOIN songs ON songs.id = setlist_songs.songId
            WHERE setlist_songs.setlistId = setlists.id AND songs.deleted = 0
        ) AS songCount
        FROM setlists
        WHERE deleted = 0 AND date IS NOT NULL AND date >= :from
        ORDER BY date
        """
    )
    fun observeUpcoming(from: Long): Flow<List<SetlistWithCount>>

    @Query("SELECT * FROM setlists WHERE id = :id")
    fun observeById(id: String): Flow<SetlistEntity?>

    @Query(
        """
        SELECT songs.*, setlist_songs.position AS position, setlist_songs.semitones AS semitones
        FROM setlist_songs
        INNER JOIN songs ON songs.id = setlist_songs.songId
        WHERE setlist_songs.setlistId = :setlistId AND songs.deleted = 0
        ORDER BY setlist_songs.position
        """
    )
    fun observeSongs(setlistId: String): Flow<List<SetlistSongWithSong>>

    // En qué setlists (sin borrar) está ya una canción
    @Query(
        """
        SELECT setlist_songs.setlistId FROM setlist_songs
        INNER JOIN setlists ON setlists.id = setlist_songs.setlistId
        WHERE setlist_songs.songId = :songId AND setlists.deleted = 0
        """
    )
    fun observeSetlistIdsWithSong(songId: String): Flow<List<String>>

    @Upsert
    suspend fun upsert(setlist: SetlistEntity)

    @Query(
        "UPDATE setlists SET deleted = 1, updatedAt = :timestamp, pendingSync = 1 WHERE id = :id"
    )
    suspend fun markDeleted(id: String, timestamp: Long)

    @Upsert
    suspend fun upsertSongs(items: List<SetlistSongEntity>)

    @Query("DELETE FROM setlist_songs WHERE setlistId = :setlistId AND songId = :songId")
    suspend fun removeSong(setlistId: String, songId: String)

    @Query(
        "SELECT COALESCE(MAX(position), -1) + 1 FROM setlist_songs WHERE setlistId = :setlistId"
    )
    suspend fun nextPosition(setlistId: String): Int

    @Query(
        """
        SELECT setlist_songs.* FROM setlist_songs
        INNER JOIN songs ON songs.id = setlist_songs.songId
        WHERE setlist_songs.setlistId = :setlistId AND songs.deleted = 0
        ORDER BY setlist_songs.position
        """
    )
    suspend fun getEntries(setlistId: String): List<SetlistSongEntity>

    // Todo o nada: si algo falla a mitad, no quedan posiciones a medio escribir
    @Transaction
    suspend fun move(setlistId: String, from: Int, to: Int) {
        val reordered = getEntries(setlistId).moved(from, to)
        upsertSongs(reordered.mapIndexed { index, entry -> entry.copy(position = index) })
    }

    // ----- Sincronización -----

    // Añadir, quitar o mover canciones también es "cambiar el setlist"
    @Query("UPDATE setlists SET updatedAt = :timestamp, pendingSync = 1 WHERE id = :id")
    suspend fun touch(id: String, timestamp: Long)

    @Query("SELECT * FROM setlists WHERE pendingSync = 1")
    suspend fun getPending(): List<SetlistEntity>

    @Query("SELECT COUNT(*) FROM setlists WHERE pendingSync = 1")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM setlists WHERE id = :id")
    suspend fun getById(id: String): SetlistEntity?

    @Query("UPDATE setlists SET pendingSync = 0 WHERE id = :id AND updatedAt = :updatedAt")
    suspend fun markSynced(id: String, updatedAt: Long)

    @Query("UPDATE setlists SET deleted = 1 WHERE id = :id AND pendingSync = 0")
    suspend fun applyRemoteDelete(id: String)

    @Query("DELETE FROM setlist_songs WHERE setlistId = :setlistId")
    suspend fun clearSongs(setlistId: String)

    // Cambia todas las canciones del setlist por las que manda el servidor
    @Transaction
    suspend fun replaceSongs(setlistId: String, items: List<SetlistSongEntity>) {
        clearSongs(setlistId)
        upsertSongs(items)
    }

    // ----- Cambio de cuenta (guía 30) -----

    @Query("UPDATE setlists SET pendingSync = 1 WHERE deleted = 0")
    suspend fun markAllPending()

    // Las filas de setlist_songs se borran solas por el ON DELETE CASCADE
    @Query("DELETE FROM setlists")
    suspend fun deleteAll()
}
