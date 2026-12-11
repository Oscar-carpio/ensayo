package dev.oscarsoria.ensayo.data.sharing

import dev.oscarsoria.ensayo.data.local.SharedSetlistDao
import dev.oscarsoria.ensayo.data.remote.EnsayoApi
import dev.oscarsoria.ensayo.data.remote.apiCall
import dev.oscarsoria.ensayo.data.remote.defaultHttpMessage
import dev.oscarsoria.ensayo.data.remote.dto.MemberRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.SetlistItemRequestDto
import dev.oscarsoria.ensayo.data.remote.dto.SetlistRequestDto
import dev.oscarsoria.ensayo.data.session.TokenStore
import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.Member
import dev.oscarsoria.ensayo.domain.model.MemberRole
import dev.oscarsoria.ensayo.domain.model.Musician
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class RemoteSharingRepository @Inject constructor(
    private val api: EnsayoApi,
    private val dao: SharedSetlistDao,
    private val tokenStore: TokenStore,
    private val invitationStore: InvitationStore
) : SharingRepository {

    override fun observeShared(): Flow<List<SharedSetlist>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeSharedSetlist(id: String): Flow<SharedSetlist?> =
        dao.observeById(id).map { it?.toDomain() }

    override fun observeSharedItems(setlistId: String): Flow<List<SetlistItem>> =
        dao.observeSongs(setlistId).map { list -> list.map { it.toItem() } }

    override fun observeSharedSong(setlistId: String, songId: String): Flow<Song?> =
        dao.observeSong(setlistId, songId).map { it?.toSong() }

    override suspend fun refreshShared(): ApiResult<Unit> {
        // Sin sesión no hay nada que pedir: ni lo intentamos
        if (tokenStore.currentToken() == null) return ApiResult.Success(Unit)
        return apiCall {
            dao.replaceAllFrom(api.sharedSetlists())
            invitationStore.replace(api.invitations().map { it.toInvitation() })
        }
    }

    override suspend fun leave(setlistId: String): ApiResult<Unit> = apiCall {
        // Para salirme necesito saber mi id: me lo dice /api/me
        val myId = api.getProfile().id
        val response = api.removeMember(setlistId, myId)
        // 404: ya no estaba (el líder me quitó o lo borró). Para nosotros, hecho
        if (!response.isSuccessful && response.code() != 404) throw HttpException(response)
        dao.delete(setlistId)
    }

    override suspend fun updateShared(
        setlistId: String,
        name: String,
        date: Long?,
        items: List<SetlistItem>
    ): ApiResult<Unit> = apiCall(::editErrorMessage) {
        val body = SetlistRequestDto(
            name = name,
            date = date,
            items = items.map { SetlistItemRequestDto(it.song.id, it.semitones) }
        )
        // El servidor devuelve el setlist ya guardado: lo copiamos tal cual a Room
        val saved = api.updateShared(setlistId, body)
        dao.replaceOne(saved.toEntity(), saved.toSongEntities())
    }

    override fun observeInvitations(): Flow<List<Invitation>> = invitationStore.invitations

    override suspend fun refreshInvitations(): ApiResult<Unit> {
        if (tokenStore.currentToken() == null) return ApiResult.Success(Unit)
        return apiCall { invitationStore.replace(api.invitations().map { it.toInvitation() }) }
    }

    override suspend fun acceptInvitation(setlistId: String): ApiResult<Unit> {
        val result = apiCall(::invitationErrorMessage) {
            // El servidor devuelve el setlist entero: lo guardamos ya en "Compartidos"
            val accepted = api.acceptInvitation(setlistId)
            dao.replaceOne(accepted.toEntity(), accepted.toSongEntities())
            invitationStore.remove(setlistId)
        }
        // Si falló, volvemos a pedir la lista: si el dueño la había cancelado, desaparece.
        // Si no hay internet, esto también falla y la invitación se queda para luego.
        if (result is ApiResult.Failure) refreshInvitations()
        return result
    }

    override suspend fun declineInvitation(setlistId: String): ApiResult<Unit> =
        apiCall(::invitationErrorMessage) {
            val response = api.declineInvitation(setlistId)
            // 404: ya no existía (el dueño la canceló). Para nosotros, hecho
            if (!response.isSuccessful && response.code() != 404) throw HttpException(response)
            invitationStore.remove(setlistId)
        }

    override suspend fun search(query: String): ApiResult<List<Musician>> =
        apiCall { api.searchUsers(query).map { it.toMusician() } }

    override suspend fun members(setlistId: String): ApiResult<List<Member>> =
        apiCall(::membersErrorMessage) { api.getMembers(setlistId).map { it.toMember() } }

    override suspend fun addMember(
        setlistId: String,
        userId: String,
        role: MemberRole
    ): ApiResult<List<Member>> = apiCall(::membersErrorMessage) {
        api.addMember(setlistId, userId, MemberRequestDto(role.name)).map { it.toMember() }
    }

    override suspend fun removeMember(setlistId: String, userId: String): ApiResult<Unit> =
        apiCall(::membersErrorMessage) {
            val response = api.removeMember(setlistId, userId)
            if (!response.isSuccessful) throw HttpException(response)
        }
}

internal fun editErrorMessage(code: Int): String = when (code) {
    404 -> "Ya no puedes editar este setlist. Puede que el dueño te haya quitado el permiso."
    400 -> "Solo el dueño puede añadir canciones nuevas."
    else -> defaultHttpMessage(code)
}

internal fun invitationErrorMessage(code: Int): String = when (code) {
    404 -> "Esta invitación ya no existe. Puede que el dueño la haya cancelado."
    else -> defaultHttpMessage(code)
}

internal fun membersErrorMessage(code: Int): String = when (code) {
    404 -> "Este setlist aún no está en el servidor. Sincroniza en Cuenta y vuelve a intentarlo."
    400 -> "No se puede añadir a ese músico (máximo 20, y no puedes añadirte a ti)."
    else -> defaultHttpMessage(code)
}
