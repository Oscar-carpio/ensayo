package dev.oscarsoria.ensayo.ui.cancion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.chordpro.Transposer
import dev.oscarsoria.ensayo.domain.chordpro.extractChords
import dev.oscarsoria.ensayo.domain.chordpro.renderChordPro
import dev.oscarsoria.ensayo.domain.chordpro.renderKey
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import dev.oscarsoria.ensayo.ui.navigation.CancionRoute
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CancionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: SongRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {
    private val songId = savedStateHandle.toRoute<CancionRoute>().id
    private val semitones = MutableStateFlow(0)

    val uiState: StateFlow<CancionUiState> = combine(
        repository.observeSong(songId),
        semitones,
        preferences.notation
    ) { song, steps, notation ->
        if (song == null) {
            CancionUiState.NotFound
        } else {
            CancionUiState.Success(
                song = song,
                lines = renderChordPro(song.content, steps, notation),
                semitones = steps,
                displayKey = renderKey(song.musicalKey, steps, notation),
                notation = notation,
                chords = extractChords(Transposer.transposeChordPro(song.content, steps))
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CancionUiState.Loading
    )

    val fontSize: StateFlow<Int> = preferences.fontSize.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PreferencesRepository.DEFAULT_FONT_SIZE
    )

    fun transposeUp() {
        semitones.update { normalize(it + 1) }
    }

    fun transposeDown() {
        semitones.update { normalize(it - 1) }
    }

    fun resetTranspose() {
        semitones.value = 0
    }

    fun toggleNotation() {
        val current = (uiState.value as? CancionUiState.Success)?.notation ?: return
        val next = if (current == Notation.AMERICAN) Notation.LATIN else Notation.AMERICAN
        viewModelScope.launch { preferences.setNotation(next) }
    }

    fun increaseFontSize() {
        viewModelScope.launch { preferences.setFontSize(fontSize.value + 2) }
    }

    fun decreaseFontSize() {
        viewModelScope.launch { preferences.setFontSize(fontSize.value - 2) }
    }

    // Mantiene el valor entre -5 y +6: subir 7 semitonos es lo mismo que bajar 5
    private fun normalize(steps: Int): Int = (steps + 5).mod(12) - 5
}
