package dev.oscarsoria.ensayo.domain.repository

import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.Member
import dev.oscarsoria.ensayo.domain.model.MemberRole
import dev.oscarsoria.ensayo.domain.model.Musician
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import dev.oscarsoria.ensayo.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface SharingRepository {
    // ----- Lo que me han compartido (guardado en Room: se ve sin internet) -----
    fun observeShared(): Flow<List<SharedSetlist>>

    fun observeSharedSetlist(id: String): Flow<SharedSetlist?>

    fun observeSharedItems(setlistId: String): Flow<List<SetlistItem>>

    fun observeSharedSong(setlistId: String, songId: String): Flow<Song?>

    // Vuelve a pedir al servidor todo lo compartido (y las invitaciones) y reemplaza lo guardado
    suspend fun refreshShared(): ApiResult<Unit>

    // Dejar de ver un setlist que me compartieron
    suspend fun leave(setlistId: String): ApiResult<Unit>

    // Solo si soy EDITOR: guarda el setlist entero (nombre, fecha y canciones en orden)
    suspend fun updateShared(
        setlistId: String,
        name: String,
        date: Long?,
        items: List<SetlistItem>
    ): ApiResult<Unit>

    // ----- Invitaciones que me han mandado (en memoria: se piden al abrir la app) -----
    fun observeInvitations(): Flow<List<Invitation>>

    suspend fun refreshInvitations(): ApiResult<Unit>

    // Al aceptar, el setlist pasa a "Compartidos conmigo"
    suspend fun acceptInvitation(setlistId: String): ApiResult<Unit>

    suspend fun declineInvitation(setlistId: String): ApiResult<Unit>

    // ----- Lo que yo comparto (siempre online) -----
    suspend fun search(query: String): ApiResult<List<Musician>>

    suspend fun members(setlistId: String): ApiResult<List<Member>>

    // Invita al músico o, si ya estaba (o ya estaba invitado), le cambia el rol
    suspend fun addMember(
        setlistId: String,
        userId: String,
        role: MemberRole = MemberRole.VIEWER
    ): ApiResult<List<Member>>

    // Quitar a un músico o cancelar su invitación
    suspend fun removeMember(setlistId: String, userId: String): ApiResult<Unit>
}
