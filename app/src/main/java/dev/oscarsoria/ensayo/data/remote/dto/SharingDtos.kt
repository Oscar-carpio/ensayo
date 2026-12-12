package dev.oscarsoria.ensayo.data.remote.dto

import kotlinx.serialization.Serializable

// Guía 25: avatar, bio y city pueden venir a null (no rellenados) o no venir (servidor viejo)
@Serializable
data class ProfileDto(
    val id: String,
    val email: String,
    val displayName: String,
    val instruments: List<String> = emptyList(),
    val avatar: String? = null,
    val bio: String? = null,
    val city: String? = null
)

// La app nueva SIEMPRE manda los tres textos: "" significa "bórralo".
// (Si no los mandara, el servidor entendería "no lo toques", que es lo que hace la app vieja)
@Serializable
data class ProfileRequestDto(
    val displayName: String,
    val instruments: List<String>,
    val avatar: String,
    val bio: String,
    val city: String
)

// Otro usuario: el servidor nunca manda su email entero
@Serializable
data class UserSummaryDto(
    val id: String,
    val displayName: String,
    val maskedEmail: String,
    val instruments: List<String> = emptyList(),
    val avatar: String? = null,
    val city: String? = null,
    val bio: String? = null
)

// Un músico con acceso a mi setlist: como UserSummaryDto + su rol.
// pending = true: invitado, todavía no ha aceptado
@Serializable
data class MemberDto(
    val id: String,
    val displayName: String,
    val maskedEmail: String,
    val instruments: List<String> = emptyList(),
    val role: String = "VIEWER",
    val pending: Boolean = false,
    val avatar: String? = null,
    val city: String? = null,
    val bio: String? = null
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

// Una invitación que me han mandado (GET /api/invitations)
@Serializable
data class InvitationDto(
    val setlistId: String,
    val setlistName: String,
    val date: Long? = null,
    val songCount: Int = 0,
    val owner: UserSummaryDto,
    val role: String = "VIEWER",
    val createdAt: Long
)

// Una nota del tablón (GET/POST /api/setlists/{id}/notes)
@Serializable
data class NoteDto(
    val id: String,
    val text: String,
    val createdAt: Long,
    val authorId: String,
    val authorName: String,
    val canDelete: Boolean = false,
    val authorAvatar: String? = null
)

@Serializable
data class NoteRequestDto(val text: String)
