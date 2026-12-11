package dev.oscarsoria.ensayo.data.repository

import dev.oscarsoria.ensayo.data.local.SetlistDao
import dev.oscarsoria.ensayo.data.local.SetlistEntity
import dev.oscarsoria.ensayo.data.local.SetlistSongEntity
import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.UpcomingEvent
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineSetlistRepository @Inject constructor(private val dao: SetlistDao) :
    SetlistRepository {

    override fun observeSetlists(): Flow<List<Setlist>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeSetlist(id: String): Flow<Setlist?> =
        dao.observeById(id).map { it?.toDomain() }

    override fun observeItems(setlistId: String): Flow<List<SetlistItem>> =
        dao.observeSongs(setlistId).map { list ->
            list.map { row ->
                SetlistItem(
                    song = row.song.toDomain(),
                    position = row.position,
                    semitones = row.semitones
                )
            }
        }

    override fun observeSetlistIdsWithSong(songId: String): Flow<Set<String>> =
        dao.observeSetlistIdsWithSong(songId).map { it.toSet() }

    override fun observeUpcoming(from: Long): Flow<List<UpcomingEvent>> =
        dao.observeUpcoming(from).map { rows ->
            rows.map { UpcomingEvent(setlist = it.setlist.toDomain(), songCount = it.songCount) }
        }

    override suspend fun save(setlist: Setlist) {
        dao.upsert(setlist.toEntity(updatedAt = System.currentTimeMillis()))
    }

    override suspend fun delete(id: String) {
        dao.markDeleted(id, System.currentTimeMillis())
    }

    override suspend fun addSong(setlistId: String, songId: String, semitones: Int) {
        val position = dao.nextPosition(setlistId)
        dao.upsertSongs(listOf(SetlistSongEntity(setlistId, songId, position, semitones)))
        dao.touch(setlistId, System.currentTimeMillis())
    }

    override suspend fun removeSong(setlistId: String, songId: String) {
        dao.removeSong(setlistId, songId)
        dao.touch(setlistId, System.currentTimeMillis())
    }

    override suspend fun moveSong(setlistId: String, from: Int, to: Int) {
        dao.move(setlistId, from, to)
        dao.touch(setlistId, System.currentTimeMillis())
    }
}

private fun SetlistEntity.toDomain() = Setlist(
    id = id,
    name = name,
    date = date,
    createdAt = createdAt
)

private fun Setlist.toEntity(updatedAt: Long) = SetlistEntity(
    id = id,
    name = name,
    date = date,
    createdAt = createdAt,
    updatedAt = updatedAt,
    pendingSync = true
)
