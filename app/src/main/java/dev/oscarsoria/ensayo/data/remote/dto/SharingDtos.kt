package dev.oscarsoria.ensayo.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val id: String,
    val email: String,
    val displayName: String,
    val instruments: List<String> = emptyList()
)

@Serializable
data class ProfileRequestDto(val displayName: String, val instruments: List<String>)

// Otro usuario: el servidor nunca manda su email entero
@Serializable
data class UserSummaryDto(
    val id: String,
    val displayName: String,
    val maskedEmail: String,
    val instruments: List<String> = emptyList()
)

// Un músico con acceso a mi setlist: como UserSummaryDto + su rol
@Serializable
data class MemberDto(
    val id: String,
    val displayName: String,
    val maskedEmail: String,
    val instruments: List<String> = emptyList(),
    val role: String = "VIEWER"
)

@Serializable
data class MemberRequestDto(val role: String)

@Serializable
data class SharedSongDto(val position: Int, val semitones: Int, val song: SongDto)

@Serializable
data class SharedSetlistDto(
    val id: String,
    val name: String,
    val date: Long? = null,
    val updatedAt: Long,
    val owner: UserSummaryDto,
    // Mi rol en este setlist: "VIEWER" o "EDITOR"
    val myRole: String? = null,
    val songs: List<SharedSongDto> = emptyList()
)
