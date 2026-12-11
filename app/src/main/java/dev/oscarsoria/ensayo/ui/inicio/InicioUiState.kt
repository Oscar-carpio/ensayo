package dev.oscarsoria.ensayo.ui.inicio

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
    val songCount: Int = 0
)
