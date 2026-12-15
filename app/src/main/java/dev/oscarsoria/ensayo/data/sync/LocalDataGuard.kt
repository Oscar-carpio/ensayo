package dev.oscarsoria.ensayo.data.sync

import androidx.room.withTransaction
import dev.oscarsoria.ensayo.data.local.EnsayoDatabase
import dev.oscarsoria.ensayo.data.session.TokenStore
import javax.inject.Inject

// Se asegura de que en el móvil solo haya datos de UNA cuenta.
// Se llama justo después de un login correcto y ANTES de guardar el token:
// así la sincronización automática nunca sube datos de la cuenta anterior.
class LocalDataGuard @Inject constructor(
    private val database: EnsayoDatabase,
    private val tokenStore: TokenStore
) {
    private val songDao = database.songDao()
    private val setlistDao = database.setlistDao()

    suspend fun prepareFor(email: String) {
        when (decideLocalData(tokenStore.dataOwner(), email)) {
            LocalDataAction.KEEP -> Unit
            LocalDataAction.UPLOAD_ALL -> database.withTransaction {
                songDao.markAllPending()
                setlistDao.markAllPending()
            }
            LocalDataAction.WIPE -> database.withTransaction {
                // Primero los setlists: sus filas de setlist_songs se borran solas (CASCADE)
                setlistDao.deleteAll()
                songDao.deleteAll()
            }
        }
        tokenStore.saveDataOwner(email)
    }
}
