package dev.oscarsoria.ensayo.ui.directo

import dev.oscarsoria.ensayo.domain.live.LiveClientState
import dev.oscarsoria.ensayo.domain.live.LiveConnection
import dev.oscarsoria.ensayo.domain.live.LiveSession
import dev.oscarsoria.ensayo.domain.model.SetlistItem

// El botón de la barra "en vivo" del directo
enum class LiveAction(val label: String) {
    START("En vivo"),
    LEAD("Dirigir"),
    FOLLOW("Seguir"),
    END("Terminar"),
    LEAVE("Desconectar")
}

// Lo que enseña la barra: un texto, un botón y el punto rojo de "en el aire"
data class LiveUi(
    val text: String? = null,
    val action: LiveAction? = null,
    val onAir: Boolean = false
)

object LiveFollow {

    // ¿A qué canción hay que saltar para seguir al líder? null = a ninguna
    fun target(session: LiveSession?, following: Boolean, queue: List<SetlistItem>?): String? {
        val songId = leaderSong(session, following) ?: return null
        return songId.takeIf { id -> queue.orEmpty().any { it.song.id == id } }
    }

    // El líder está en una canción que este móvil no tiene (setlist sin sincronizar)
    fun isMissing(session: LiveSession?, following: Boolean, queue: List<SetlistItem>?): Boolean {
        val songId = leaderSong(session, following) ?: return false
        return queue != null && queue.none { it.song.id == songId }
    }

    private fun leaderSong(session: LiveSession?, following: Boolean): String? =
        session?.takeIf { it.live && !it.youLead && following }?.songId

    // Traduce el estado de la conexión a lo que se ve. Pura: fácil de probar
    fun ui(state: LiveClientState, following: Boolean, queue: List<SetlistItem>?): LiveUi {
        val session = state.session
        return when {
            state.connection == LiveConnection.OFF ->
                LiveUi(text = state.error, action = LiveAction.START)
            state.connection == LiveConnection.RECONNECTING ->
                LiveUi(text = "Sin conexión. Reconectando…", action = LiveAction.LEAVE)
            session == null ->
                LiveUi(text = "Conectando…", action = LiveAction.LEAVE)
            !session.live -> LiveUi(
                text = state.error ?: "Esperando a que alguien dirija…",
                action = if (session.canLead) LiveAction.LEAD else LiveAction.LEAVE
            )
            session.youLead -> LiveUi(
                text = "Diriges tú · ${connectedLabel(session.musicians.size)}",
                action = LiveAction.END,
                onAir = true
            )
            !session.leaderOnline -> LiveUi(
                text = "${session.leaderName} ha perdido la conexión. Esperando…",
                action = LiveAction.LEAVE
            )
            isMissing(session, following, queue) -> LiveUi(
                text = "${session.leaderName} va por una canción que aún no tienes",
                action = LiveAction.LEAVE,
                onAir = true
            )
            following -> LiveUi(
                text = "Siguiendo a ${session.leaderName}",
                action = LiveAction.LEAVE,
                onAir = true
            )
            else -> LiveUi(
                text = "${session.leaderName} va por «${titleOf(session.songId, queue)}»",
                action = LiveAction.FOLLOW,
                onAir = true
            )
        }
    }

    private fun titleOf(songId: String?, queue: List<SetlistItem>?): String =
        queue?.firstOrNull { it.song.id == songId }?.song?.title ?: "otra canción"

    // "1 conectado" / "3 conectados" (contándote a ti)
    fun connectedLabel(count: Int): String = if (count == 1) "1 conectado" else "$count conectados"
}
