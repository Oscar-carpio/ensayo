package dev.oscarsoria.ensayo.data.sync

import dev.oscarsoria.ensayo.data.local.SetlistEntity
import dev.oscarsoria.ensayo.data.local.SetlistSongEntity
import dev.oscarsoria.ensayo.data.local.SongEntity
import dev.oscarsoria.ensayo.data.remote.dto.SetlistDto
import dev.oscarsoria.ensayo.data.remote.dto.SetlistItemDto
import dev.oscarsoria.ensayo.data.remote.dto.SetlistItemRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.SetlistRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.SongDto
import dev.oscarsoria.ensayo.data.remote.dto.SongRequestDto

// Si en el móvil hay cambios sin subir, no dejamos que el servidor los pise
internal fun shouldApplyRemote(localPending: Boolean?): Boolean = localPending != true

internal fun SongEntity.toRequestDto() = SongRequestDto(
    title = title,
    artist = artist.ifBlank { null },
    musicalKey = musicalKey,
    // El servidor acepta de 1 a 999
    bpm = bpm?.takeIf { it in 1..999 },
    content = content
)

internal fun SongDto.toEntity() = SongEntity(
    id = id,
    title = title,
    artist = artist ?: "",
    musicalKey = musicalKey,
    bpm = bpm,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deleted = false,
    pendingSync = false
)

internal fun SetlistEntity.toRequestDto(items: List<SetlistSongEntity>) = SetlistRequestDto(
    name = name,
    date = date,
    // El orden de la lista ES la posición para el servidor
    items = items.sortedBy { it.position }.map {
        SetlistItemRequestDto(songId = it.songId, semitones = it.semitones.coerceIn(-11, 11))
    }
)

internal fun SetlistDto.toEntity() = SetlistEntity(
    id = id,
    name = name,
    date = date,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deleted = false,
    pendingSync = false
)

internal fun SetlistItemDto.toEntity(setlistId: String) = SetlistSongEntity(
    setlistId = setlistId,
    songId = songId,
    position = position,
    semitones = semitones
)
