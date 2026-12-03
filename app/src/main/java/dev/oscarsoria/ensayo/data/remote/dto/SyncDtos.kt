package dev.oscarsoria.ensayo.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SongRequestDto(
    val title: String,
    val artist: String?,
    val musicalKey: String,
    val bpm: Int?,
    val content: String
)

@Serializable
data class SongDto(
    val id: String,
    val title: String,
    val artist: String? = null,
    val musicalKey: String,
    val bpm: Int? = null,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class SetlistItemRequestDto(val songId: String, val semitones: Int)

@Serializable
data class SetlistRequestDto(
    val name: String,
    val date: Long?,
    val items: List<SetlistItemRequestDto>
)

@Serializable
data class SetlistItemDto(val songId: String, val position: Int, val semitones: Int)

@Serializable
data class SetlistDto(
    val id: String,
    val name: String,
    val date: Long? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val items: List<SetlistItemDto> = emptyList()
)

@Serializable
data class SyncDto(
    val serverTime: Long,
    val songs: List<SongDto> = emptyList(),
    val deletedSongIds: List<String> = emptyList(),
    val setlists: List<SetlistDto> = emptyList(),
    val deletedSetlistIds: List<String> = emptyList()
)
