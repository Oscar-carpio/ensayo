package dev.oscarsoria.ensayo.ui.setlist

import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.Song

sealed interface SetlistDetailUiState {
    data object Loading : SetlistDetailUiState

    data object NotFound : SetlistDetailUiState

    data class Success(
        val setlist: Setlist,
        val items: List<SetlistItem>,
        val availableSongs: List<Song>
    ) : SetlistDetailUiState
}
