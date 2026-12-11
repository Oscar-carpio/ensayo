package dev.oscarsoria.ensayo.ui.inicio

import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.model.UpcomingEvent

data class InicioUiState(
    val isLoading: Boolean = true,
    val greeting: String = "",
    // El evento más cercano (null si no hay ninguno con fecha)
    val nextEvent: UpcomingEvent? = null,
    // Los siguientes, para la lista "Más adelante"
    val laterEvents: List<UpcomingEvent> = emptyList(),
    val favorites: List<Song> = emptyList(),
    // Setlists con estrella, para abrirlos de un toque
    val quickSetlists: List<QuickSetlist> = emptyList(),
    val songCount: Int = 0,
    // Invitaciones para entrar a setlists de otros músicos (aviso arriba del todo)
    val invitations: List<Invitation> = emptyList()
) {
    // "Tienes 1 invitación" / "Tienes 3 invitaciones"
    val invitationsTitle: String
        get() = if (invitations.size == 1) {
            "Tienes 1 invitación"
        } else {
            "Tienes ${invitations.size} invitaciones"
        }
}
