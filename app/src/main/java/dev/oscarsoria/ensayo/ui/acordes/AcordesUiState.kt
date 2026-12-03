package dev.oscarsoria.ensayo.ui.acordes

import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.chords.ChordLibrary
import dev.oscarsoria.ensayo.domain.chords.ChordShape
import dev.oscarsoria.ensayo.domain.chords.ChordType

data class AcordesUiState(
    val chords: List<ChordShape> = ChordLibrary.all,
    // null = "Todos"
    val selectedType: ChordType? = null,
    val notation: Notation = Notation.AMERICAN,
    // El acorde abierto en la hoja de detalle (null = ninguno)
    val selected: ChordShape? = null
)
