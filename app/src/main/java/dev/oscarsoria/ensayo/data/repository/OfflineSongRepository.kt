package dev.oscarsoria.ensayo.data.repository

import dev.oscarsoria.ensayo.data.local.SongDao
import dev.oscarsoria.ensayo.data.local.SongEntity
import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineSongRepository @Inject constructor(private val dao: SongDao) : SongRepository {
    override fun observeSongs(): Flow<List<Song>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    override fun observeSong(id: String): Flow<Song?> = dao.observeById(id).map { it?.toDomain() }

    override suspend fun save(song: Song) =
        dao.upsert(song.toEntity(updatedAt = System.currentTimeMillis()))

    override suspend fun delete(id: String) = dao.markDeleted(id, System.currentTimeMillis())
}

internal fun SongEntity.toDomain() = Song(
    id = id,
    title = title,
    artist = artist,
    musicalKey = musicalKey,
    bpm = bpm,
    content = content,
    createdAt = createdAt
)

private fun Song.toEntity(updatedAt: Long) = SongEntity(
    id = id,
    title = title,
    artist = artist,
    musicalKey = musicalKey,
    bpm = bpm,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt,
    pendingSync = true
)
