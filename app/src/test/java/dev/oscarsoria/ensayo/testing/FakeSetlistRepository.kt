package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.UpcomingEvent
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

// Versión en memoria: guarda los setlists y sus canciones en listas normales
class FakeSetlistRepository : SetlistRepository {
    private val setlists = MutableStateFlow<List<Setlist>>(emptyList())
    private val items = MutableStateFlow<Map<String, List<SetlistItem>>>(emptyMap())

    fun emit(list: List<Setlist>) {
        setlists.value = list
    }

    fun setItems(setlistId: String, list: List<SetlistItem>) {
        items.update { it + (setlistId to list) }
    }

    override fun observeSetlists(): Flow<List<Setlist>> = setlists

    override fun observeSetlist(id: String): Flow<Setlist?> =
        setlists.map { list -> list.find { it.id == id } }

    override fun observeItems(setlistId: String): Flow<List<SetlistItem>> =
        items.map { it[setlistId].orEmpty() }

    override fun observeSetlistIdsWithSong(songId: String): Flow<Set<String>> = items.map { map ->
        map.filterValues { list -> list.any { it.song.id == songId } }.keys
    }

    // Hace lo mismo que la consulta SQL: con fecha >= from, ordenados por fecha
    override fun observeUpcoming(from: Long): Flow<List<UpcomingEvent>> =
        combine(setlists, items) { list, songs ->
            list.filter { (it.date ?: Long.MIN_VALUE) >= from }
                .sortedBy { it.date }
                .map { UpcomingEvent(it, songs[it.id].orEmpty().size) }
        }

    override suspend fun save(setlist: Setlist) {
        setlists.update { list -> list.filterNot { it.id == setlist.id } + setlist }
    }

    override suspend fun delete(id: String) {
        setlists.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun addSong(setlistId: String, songId: String, semitones: Int) = Unit

    override suspend fun removeSong(setlistId: String, songId: String) = Unit

    override suspend fun moveSong(setlistId: String, from: Int, to: Int) = Unit
}
