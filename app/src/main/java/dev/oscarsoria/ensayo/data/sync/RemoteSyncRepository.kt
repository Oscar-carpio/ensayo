package dev.oscarsoria.ensayo.data.sync

import androidx.room.withTransaction
import dev.oscarsoria.ensayo.data.local.EnsayoDatabase
import dev.oscarsoria.ensayo.data.remote.EnsayoApi
import dev.oscarsoria.ensayo.data.session.TokenStore
import dev.oscarsoria.ensayo.data.sharing.InvitationStore
import dev.oscarsoria.ensayo.data.sharing.replaceAllFrom
import dev.oscarsoria.ensayo.data.sharing.toInvitation
import dev.oscarsoria.ensayo.domain.repository.SyncRepository
import dev.oscarsoria.ensayo.domain.repository.SyncResult
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

@Singleton
class RemoteSyncRepository @Inject constructor(
    private val api: EnsayoApi,
    private val database: EnsayoDatabase,
    private val tokenStore: TokenStore,
    private val invitationStore: InvitationStore
) : SyncRepository {

    private val songDao = database.songDao()
    private val setlistDao = database.setlistDao()
    private val sharedSetlistDao = database.sharedSetlistDao()

    // Si pulsas el botón dos veces seguidas, la segunda espera a que acabe la primera
    private val mutex = Mutex()

    override val lastSync: Flow<Long?> = tokenStore.lastSync

    override val pendingChanges: Flow<Int> = combine(
        songDao.observePendingCount(),
        setlistDao.observePendingCount()
    ) { songs, setlists -> songs + setlists }

    override suspend fun sync(): SyncResult = mutex.withLock {
        val session = tokenStore.session.first()
        if (session == null) {
            SyncResult.Failure("Entra en tu cuenta para sincronizar")
        } else {
            // Si ya tenías sesión antes de la guía 30, esta cuenta pasa a ser la dueña
            tokenStore.adoptDataOwner(session.email)
            try {
                val outcome = PushOutcome()
                pushSongs(outcome)
                pushSetlists(outcome)
                val downloaded = pull()
                // 4) Lo que me han compartido otros: se pide entero y se reemplaza
                sharedSetlistDao.replaceAllFrom(api.sharedSetlists())
                // 5) Invitaciones pendientes: así el aviso de Inicio se actualiza al sincronizar
                invitationStore.replace(api.invitations().map { it.toInvitation() })
                SyncResult.Success(
                    uploaded = outcome.uploaded,
                    downloaded = downloaded,
                    rejected = outcome.rejected
                )
            } catch (e: HttpException) {
                SyncResult.Failure(
                    syncErrorMessage(e.code()),
                    canRetry = isRetryable(e.code())
                )
            } catch (e: IOException) {
                SyncResult.Failure(
                    "Sin conexión con el servidor. Lo pendiente se subirá la próxima vez.",
                    canRetry = true
                )
            }
        }
    }

    // 1) Subir canciones (antes que los setlists: el servidor comprueba que existen)
    private suspend fun pushSongs(outcome: PushOutcome) {
        for (song in songDao.getPending()) {
            outcome.tryUpload(song.title) {
                if (song.deleted) {
                    val response = api.deleteSong(song.id)
                    // 404: el servidor nunca la tuvo o ya estaba borrada. Para nosotros, hecho
                    if (!response.isSuccessful && response.code() != 404) {
                        throw HttpException(response)
                    }
                } else {
                    api.putSong(song.id, song.toRequestDto())
                }
                songDao.markSynced(song.id, song.updatedAt)
            }
        }
    }

    // 2) Subir setlists con sus canciones en orden
    private suspend fun pushSetlists(outcome: PushOutcome) {
        for (setlist in setlistDao.getPending()) {
            outcome.tryUpload(setlist.name) {
                if (setlist.deleted) {
                    val response = api.deleteSetlist(setlist.id)
                    if (!response.isSuccessful && response.code() != 404) {
                        throw HttpException(response)
                    }
                } else {
                    val items = setlistDao.getEntries(setlist.id)
                    api.putSetlist(setlist.id, setlist.toRequestDto(items))
                }
                setlistDao.markSynced(setlist.id, setlist.updatedAt)
            }
        }
    }

    // 3) Bajar lo que cambió en el servidor desde la última vez
    private suspend fun pull(): Int {
        val since = tokenStore.lastSync.first() ?: 0L
        val changes = api.sync(since)

        // Todo o nada: si algo falla a mitad, Room deshace lo que se había guardado
        database.withTransaction {
            for (remote in changes.songs) {
                if (shouldApplyRemote(songDao.getById(remote.id)?.pendingSync)) {
                    songDao.upsert(remote.toEntity())
                }
            }
            changes.deletedSongIds.forEach { songDao.applyRemoteDelete(it) }

            for (remote in changes.setlists) {
                if (shouldApplyRemote(setlistDao.getById(remote.id)?.pendingSync)) {
                    setlistDao.upsert(remote.toEntity())
                    // Solo canciones que existen en el móvil, o la clave foránea fallaría
                    val known = songDao.existingIds(remote.items.map { it.songId }).toSet()
                    val items = remote.items.filter { it.songId in known }
                    setlistDao.replaceSongs(remote.id, items.map { it.toEntity(remote.id) })
                }
            }
            changes.deletedSetlistIds.forEach { setlistDao.applyRemoteDelete(it) }
        }

        tokenStore.saveLastSync(changes.serverTime)
        return changes.songs.size + changes.deletedSongIds.size +
            changes.setlists.size + changes.deletedSetlistIds.size
    }
}

internal fun syncErrorMessage(code: Int): String = when (code) {
    401 -> "Tu sesión ha caducado. Cierra sesión y vuelve a entrar."
    400 -> "El servidor rechazó algún dato. Revisa tus canciones y setlists."
    else -> "Error del servidor ($code)"
}
