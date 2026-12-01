package com.example.ensayo.ui.acordes

import com.example.ensayo.domain.chordpro.Notation
import com.example.ensayo.domain.chords.ChordLibrary
import com.example.ensayo.domain.chords.ChordShape
import com.example.ensayo.domain.chords.ChordType

data class AcordesUiState(
    val chords: List<ChordShape> = ChordLibrary.all,
    // null = "Todos"
    val selectedType: ChordType? = null,
    val notation: Notation = Notation.AMERICAN,
    // El acorde abierto en la hoja de detalle (null = ninguno)
    val selected: ChordShape? = null
)
