package dev.oscarsoria.ensayo.ui.acordes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.chords.ChordLibrary
import dev.oscarsoria.ensayo.domain.chords.ChordShape
import dev.oscarsoria.ensayo.domain.chords.ChordType
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AcordesViewModel @Inject constructor(private val preferences: PreferencesRepository) :
    ViewModel() {
    private val selectedType = MutableStateFlow<ChordType?>(null)
    private val selected = MutableStateFlow<ChordShape?>(null)

    val uiState: StateFlow<AcordesUiState> = combine(
        selectedType,
        selected,
        preferences.notation
    ) { type, chord, notation ->
        AcordesUiState(
            chords = ChordLibrary.byType(type),
            selectedType = type,
            notation = notation,
            selected = chord
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AcordesUiState()
    )

    fun onTypeSelected(type: ChordType?) {
        selectedType.value = type
    }

    fun onChordClick(shape: ChordShape) {
        selected.value = shape
    }

    fun onDismissDetail() {
        selected.value = null
    }

    // Comparte el ajuste con la ficha de canción: si cambias aquí, cambia allí
    fun toggleNotation() {
        val next = if (uiState.value.notation == Notation.AMERICAN) {
            Notation.LATIN
        } else {
            Notation.AMERICAN
        }
        viewModelScope.launch { preferences.setNotation(next) }
    }
}
