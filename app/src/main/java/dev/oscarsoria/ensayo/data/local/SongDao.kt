package dev.oscarsoria.ensayo.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Query("SELECT * FROM songs WHERE deleted = 0 ORDER BY title COLLATE NOCASE")
    fun observeAll(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE id = :id AND deleted = 0")
    fun observeById(id: String): Flow<SongEntity?>

    @Upsert
    suspend fun upsert(song: SongEntity)

    @Query("UPDATE songs SET deleted = 1, updatedAt = :timestamp, pendingSync = 1 WHERE id = :id")
    suspend fun markDeleted(id: String, timestamp: Long)

    @Query("SELECT COUNT(*) FROM songs")
    suspend fun count(): Int

    // ----- Sincronización -----

    @Query("SELECT * FROM songs WHERE pendingSync = 1")
    suspend fun getPending(): List<SongEntity>

    // Room vuelve a emitir cada vez que cambia la tabla songs
    @Query("SELECT COUNT(*) FROM songs WHERE pendingSync = 1")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM songs WHERE id = :id")
    suspend fun getById(id: String): SongEntity?

    // Solo si nadie la ha vuelto a editar mientras se subía
    @Query("UPDATE songs SET pendingSync = 0 WHERE id = :id AND updatedAt = :updatedAt")
    suspend fun markSynced(id: String, updatedAt: Long)

    // Borrada en otro dispositivo: la borramos aquí, salvo que tenga cambios sin subir
    @Query("UPDATE songs SET deleted = 1 WHERE id = :id AND pendingSync = 0")
    suspend fun applyRemoteDelete(id: String)

    @Query("SELECT id FROM songs WHERE id IN (:ids)")
    suspend fun existingIds(ids: List<String>): List<String>

    // ----- Cambio de cuenta (guía 30) -----

    // Primera vez que se entra: todo lo que hay (sin borrar) se sube a la cuenta
    @Query("UPDATE songs SET pendingSync = 1 WHERE deleted = 0")
    suspend fun markAllPending()

    // Se entra con otra cuenta: fuera todo lo de la anterior
    @Query("DELETE FROM songs")
    suspend fun deleteAll()
}
