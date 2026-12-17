package dev.oscarsoria.ensayo.domain.live

import dev.oscarsoria.ensayo.domain.model.Avatar

// Un músico conectado al directo
data class LiveMusician(val id: String, val name: String, val avatar: Avatar?)

// El último estado que mandó el servidor. Llega ENTERO cada vez que algo cambia
data class LiveSession(
    // false = nadie dirige (todavía, o ya terminó)
    val live: Boolean,
    val leaderName: String?,
    // false = el líder ha perdido la conexión (el servidor le espera 10 minutos)
    val leaderOnline: Boolean,
    // La canción en la que va el líder
    val songId: String?,
    val musicians: List<LiveMusician>,
    // true = el líder soy yo
    val youLead: Boolean,
    // true = puedo dirigir (soy el dueño o EDITOR)
    val canLead: Boolean
)

// Cómo va la conexión con el servidor
enum class LiveConnection {
    OFF,
    CONNECTING,
    CONNECTED,
    RECONNECTING
}

data class LiveClientState(
    val connection: LiveConnection = LiveConnection.OFF,
    // null = aún no ha llegado ningún estado
    val session: LiveSession? = null,
    // El último aviso del servidor ("Ana ya está dirigiendo...")
    val error: String? = null
)

// Un directo activo que puedo ver, para el aviso "Unirse" de Inicio
data class ActiveLive(
    val setlistId: String,
    val setlistName: String,
    // true = el setlist es mío; false = me lo compartieron
    val yours: Boolean,
    val leaderName: String,
    val leaderAvatar: Avatar?,
    val leaderOnline: Boolean,
    val songId: String?,
    val musicians: Int,
    // true = lo estoy dirigiendo yo desde otro móvil
    val youLead: Boolean
)
