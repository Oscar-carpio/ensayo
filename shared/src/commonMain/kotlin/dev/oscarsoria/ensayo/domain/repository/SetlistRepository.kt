package dev.oscarsoria.ensayo.domain.repository

import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.UpcomingEvent
import kotlinx.coroutines.flow.Flow

interface SetlistRepository {
    fun observeSetlists(): Flow<List<Setlist>>

    fun observeSetlist(id: String): Flow<Setlist?>

    fun observeItems(setlistId: String): Flow<List<SetlistItem>>

    // Ids de los setlists donde ya está esta canción
    fun observeSetlistIdsWithSong(songId: String): Flow<Set<String>>

    // Eventos de hoy en adelante (from = hoy a medianoche, en milisegundos)
    fun observeUpcoming(from: Long): Flow<List<UpcomingEvent>>

    suspend fun save(setlist: Setlist)

    suspend fun delete(id: String)

    suspend fun addSong(setlistId: String, songId: String, semitones: Int = 0)

    suspend fun removeSong(setlistId: String, songId: String)

    suspend fun moveSong(setlistId: String, from: Int, to: Int)
}
