package dev.oscarsoria.ensayo.ui.directo

import dev.oscarsoria.ensayo.domain.chordpro.ChordLine

sealed interface DirectoUiState {
    data object Loading : DirectoUiState

    data object NotFound : DirectoUiState

    data class Success(
        val songId: String,
        val title: String,
        val displayKey: String,
        val lines: List<ChordLine>,
        val fontSize: Int,
        // Posición en el setlist (1, 2, 3...). Con una canción suelta: 1 de 1
        val position: Int = 1,
        val total: Int = 1,
        val nextTitle: String? = null,
        // ya no se enseña: Solo marca el tempo del metrónomo, mull=sin metronomo.
        val bpm: Int? = null
    ) : DirectoUiState
}
