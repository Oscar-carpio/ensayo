package dev.oscarsoria.ensayo.domain.repository

import dev.oscarsoria.ensayo.domain.live.ActiveLive
import dev.oscarsoria.ensayo.domain.live.LiveClientState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow

interface LiveRepository {
    // GET /api/live: directos activos de mis setlists o de los que me compartieron
    suspend fun activeSessions(): ApiResult<List<ActiveLive>>

    // Una conexión en tiempo real con el directo de un setlist.
    // scope: la conexión vive mientras viva el scope (el del ViewModel)
    fun openSession(setlistId: String, scope: CoroutineScope): LiveSessionClient
}

interface LiveSessionClient {
    val state: StateFlow<LiveClientState>

    // Conecta. autoLeadSongId != null: "si nadie dirige, dirijo yo empezando por esta canción"
    fun connect(autoLeadSongId: String? = null)

    // Solo si soy el líder: los demás pasan a esta canción
    fun goTo(songId: String)

    // Solo si soy el líder: termina el directo para todos
    fun end()

    // Cierra la conexión (sin terminar el directo de los demás)
    fun close()
}
