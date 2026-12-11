package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.Member
import dev.oscarsoria.ensayo.domain.model.MemberRole
import dev.oscarsoria.ensayo.domain.model.Musician
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

// Un "servidor" de mentira en memoria: usuarios registrados y miembros por setlist
class FakeSharingRepository : SharingRepository {
    val users = mutableListOf<Musician>()
    val membersBySetlist = mutableMapOf<String, MutableList<Member>>()
    val shared = MutableStateFlow<List<SharedSetlist>>(emptyList())
    val sharedItems = MutableStateFlow<Map<String, List<SetlistItem>>>(emptyMap())
    val invitations = MutableStateFlow<List<Invitation>>(emptyList())
    var invitationRefreshes = 0
        private set

    // Si no es null, la próxima operación falla con este mensaje
    var nextError: String? = null
    val searches = mutableListOf<String>()

    override fun observeShared(): Flow<List<SharedSetlist>> = shared

    override fun observeSharedSetlist(id: String): Flow<SharedSetlist?> =
        shared.map { list -> list.firstOrNull { it.id == id } }

    override fun observeSharedItems(setlistId: String): Flow<List<SetlistItem>> =
        sharedItems.map { it[setlistId].orEmpty() }

    override fun observeSharedSong(setlistId: String, songId: String): Flow<Song?> =
        sharedItems.map { map -> map[setlistId]?.firstOrNull { it.song.id == songId }?.song }

    override suspend fun refreshShared(): ApiResult<Unit> = result { }

    override suspend fun leave(setlistId: String): ApiResult<Unit> = result {
        shared.value = shared.value.filterNot { it.id == setlistId }
    }

    // Lo último que mandó un editor (para comprobarlo en los tests)
    var lastUpdate: List<SetlistItem>? = null
        private set
    var lastUpdateDate: Long? = null
        private set

    override suspend fun updateShared(
        setlistId: String,
        name: String,
        date: Long?,
        items: List<SetlistItem>
    ): ApiResult<Unit> = result {
        lastUpdate = items
        lastUpdateDate = date
        sharedItems.value = sharedItems.value + (setlistId to items)
        shared.value = shared.value.map { if (it.id == setlistId) it.copy(date = date) else it }
    }

    override fun observeInvitations(): Flow<List<Invitation>> = invitations

    override suspend fun refreshInvitations(): ApiResult<Unit> = result {
        invitationRefreshes++
    }

    // Aceptar: la invitación pasa a ser un setlist compartido conmigo
    override suspend fun acceptInvitation(setlistId: String): ApiResult<Unit> = result {
        val invitation = invitations.value.first { it.setlistId == setlistId }
        invitations.value = invitations.value - invitation
        shared.value = shared.value + SharedSetlist(
            id = invitation.setlistId,
            name = invitation.setlistName,
            date = invitation.date,
            ownerName = invitation.ownerName,
            songCount = invitation.songCount,
            canEdit = invitation.role == MemberRole.EDITOR
        )
    }

    override suspend fun declineInvitation(setlistId: String): ApiResult<Unit> = result {
        invitations.value = invitations.value.filterNot { it.setlistId == setlistId }
    }

    override suspend fun search(query: String): ApiResult<List<Musician>> = result {
        searches += query
        users.filter { it.displayName.contains(query, ignoreCase = true) }
    }

    override suspend fun members(setlistId: String): ApiResult<List<Member>> = result {
        membersBySetlist[setlistId].orEmpty().toList()
    }

    override suspend fun addMember(
        setlistId: String,
        userId: String,
        role: MemberRole
    ): ApiResult<List<Member>> = result {
        val list = membersBySetlist.getOrPut(setlistId) { mutableListOf() }
        val user = users.first { it.id == userId }
        // Como el servidor: si es nuevo queda pendiente; si ya estaba, conserva su estado
        val wasPending = list.firstOrNull { it.musician.id == userId }?.pending ?: true
        list.removeAll { it.musician.id == userId }
        list += Member(user, role, pending = wasPending)
        list.toList()
    }

    override suspend fun removeMember(setlistId: String, userId: String): ApiResult<Unit> = result {
        membersBySetlist[setlistId]?.removeAll { it.musician.id == userId }
        Unit
    }

    private inline fun <T> result(block: () -> T): ApiResult<T> {
        nextError?.let {
            nextError = null
            return ApiResult.Failure(it)
        }
        return ApiResult.Success(block())
    }
}
