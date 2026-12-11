package dev.oscarsoria.ensayo.ui.cancion

import dev.oscarsoria.ensayo.domain.chordpro.ChordLine
import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.Song

sealed interface CancionUiState {
    data object Loading : CancionUiState

    data object NotFound : CancionUiState

    data class Success(
        val song: Song,
        val lines: List<ChordLine>,
        val semitones: Int = 0,
        val displayKey: String = song.musicalKey,
        val notation: Notation = Notation.AMERICAN,
        // Acordes de la canción, ya transportados y en notación americana
        val chords: List<String> = emptyList(),
        // false = canción de un setlist compartido: se ve, pero no se edita
        val canEdit: Boolean = true
    ) : CancionUiState
}

// Una fila de «Añadir a setlist…»: el setlist y si la canción ya está dentro
data class SetlistChoice(val setlist: Setlist, val containsSong: Boolean)
