package dev.oscarsoria.ensayo.data.remote

import dev.oscarsoria.ensayo.data.live.LiveSessionDto
import dev.oscarsoria.ensayo.data.remote.dto.CredentialsDto
import dev.oscarsoria.ensayo.data.remote.dto.InvitationDto
import dev.oscarsoria.ensayo.data.remote.dto.MemberDto
import dev.oscarsoria.ensayo.data.remote.dto.MemberRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.NoteDto
import dev.oscarsoria.ensayo.data.remote.dto.NoteRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.ProfileDto
import dev.oscarsoria.ensayo.data.remote.dto.ProfileRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.RegisterDto
import dev.oscarsoria.ensayo.data.remote.dto.SetlistDto
import dev.oscarsoria.ensayo.data.remote.dto.SetlistRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.SharedSetlistDto
import dev.oscarsoria.ensayo.data.remote.dto.SongDto
import dev.oscarsoria.ensayo.data.remote.dto.SongRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.SyncDto
import dev.oscarsoria.ensayo.data.remote.dto.TokenDto
import dev.oscarsoria.ensayo.data.remote.dto.UserSummaryDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface EnsayoApi {
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterDto): TokenDto

    @POST("api/auth/login")
    suspend fun login(@Body body: CredentialsDto): TokenDto

    @PUT("api/songs/{id}")
    suspend fun putSong(@Path("id") id: String, @Body body: SongRequestDto): SongDto

    @DELETE("api/songs/{id}")
    suspend fun deleteSong(@Path("id") id: String): Response<Unit>

    @PUT("api/setlists/{id}")
    suspend fun putSetlist(@Path("id") id: String, @Body body: SetlistRequestDto): SetlistDto

    @DELETE("api/setlists/{id}")
    suspend fun deleteSetlist(@Path("id") id: String): Response<Unit>

    @GET("api/sync")
    suspend fun sync(@Query("since") since: Long): SyncDto

    // ----- Perfil -----
    @GET("api/me")
    suspend fun getProfile(): ProfileDto

    // Guía 28: directos activos que puedo ver (para el aviso "Unirse")
    @GET("api/live")
    suspend fun liveSessions(): List<LiveSessionDto>

    @PUT("api/me")
    suspend fun putProfile(@Body body: ProfileRequestDto): ProfileDto

    // ----- Compartir setlists -----
    @GET("api/users/search")
    suspend fun searchUsers(@Query("q") query: String): List<UserSummaryDto>

    @GET("api/setlists/{id}/members")
    suspend fun getMembers(@Path("id") setlistId: String): List<MemberDto>

    // Añadir o cambiar el rol: el mismo PUT
    @PUT("api/setlists/{id}/members/{userId}")
    suspend fun addMember(
        @Path("id") setlistId: String,
        @Path("userId") userId: String,
        @Body body: MemberRequestDto
    ): List<MemberDto>

    @DELETE("api/setlists/{id}/members/{userId}")
    suspend fun removeMember(
        @Path("id") setlistId: String,
        @Path("userId") userId: String
    ): Response<Unit>

    @GET("api/shared/setlists")
    suspend fun sharedSetlists(): List<SharedSetlistDto>

    // Solo editores: mismo cuerpo que putSetlist
    @PUT("api/shared/setlists/{id}")
    suspend fun updateShared(
        @Path("id") setlistId: String,
        @Body body: SetlistRequestDto
    ): SharedSetlistDto

    // ----- Invitaciones (guía 24) -----
    @GET("api/invitations")
    suspend fun invitations(): List<InvitationDto>

    @POST("api/invitations/{setlistId}/accept")
    suspend fun acceptInvitation(@Path("setlistId") setlistId: String): SharedSetlistDto

    @DELETE("api/invitations/{setlistId}")
    suspend fun declineInvitation(@Path("setlistId") setlistId: String): Response<Unit>

    // ----- Notas de grupo (guía 24) -----
    @GET("api/setlists/{id}/notes")
    suspend fun notes(@Path("id") setlistId: String): List<NoteDto>

    @POST("api/setlists/{id}/notes")
    suspend fun addNote(@Path("id") setlistId: String, @Body body: NoteRequestDto): NoteDto

    @DELETE("api/setlists/{id}/notes/{noteId}")
    suspend fun deleteNote(
        @Path("id") setlistId: String,
        @Path("noteId") noteId: String
    ): Response<Unit>
}
