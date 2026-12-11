package dev.oscarsoria.ensayo.ui.setlist

import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SetlistItem

sealed interface SetlistDetailUiState {
    data object Loading : SetlistDetailUiState

    data object NotFound : SetlistDetailUiState

    data class Success(
        val setlist: Setlist,
        val items: List<SetlistItem>,
        // Canciones de mi repertorio que todavía no están en este setlist
        val availableCount: Int,
        // Las de arriba, filtradas con lo que escribes en el buscador
        val searchResults: List<SongMatch>,
        // Para que la vista previa use Do-Re-Mi si es lo que tienes puesto
        val notation: Notation = Notation.AMERICAN
    ) : SetlistDetailUiState
}
