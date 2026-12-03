package dev.oscarsoria.ensayo.data.remote

import dev.oscarsoria.ensayo.data.remote.dto.CredentialsDto
import dev.oscarsoria.ensayo.data.remote.dto.SetlistDto
import dev.oscarsoria.ensayo.data.remote.dto.SetlistRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.SongDto
import dev.oscarsoria.ensayo.data.remote.dto.SongRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.SyncDto
import dev.oscarsoria.ensayo.data.remote.dto.TokenDto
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
    suspend fun register(@Body body: CredentialsDto): TokenDto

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
}
