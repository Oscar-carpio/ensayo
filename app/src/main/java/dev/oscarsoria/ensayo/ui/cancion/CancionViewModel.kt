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
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import dev.oscarsoria.ensayo.domain.setlist.SetlistMembership
import dev.oscarsoria.ensayo.ui.navigation.CancionRoute
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CancionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: SongRepository,
    sharing: SharingRepository,
    private val setlistRepository: SetlistRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {
    private val route = savedStateHandle.toRoute<CancionRoute>()
    private val sharedSetlistId = route.sharedSetlistId

    // Si viene de un setlist compartido, la canción sale de esa copia; si no, de mi repertorio
    private val songFlow = if (sharedSetlistId != null) {
        sharing.observeSharedSong(sharedSetlistId, route.id)
    } else {
        repository.observeSong(route.id)
    }
    private val semitones = MutableStateFlow(0)

    val uiState: StateFlow<CancionUiState> = combine(
        songFlow,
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
                chords = extractChords(Transposer.transposeChordPro(song.content, steps)),
                canEdit = sharedSetlistId == null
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

    // Mis setlists, marcando en cuáles está ya esta canción (para las casillas)
    val setlistChoices: StateFlow<List<SetlistChoice>> = combine(
        setlistRepository.observeSetlists(),
        setlistRepository.observeSetlistIdsWithSong(route.id)
    ) { setlists, containing ->
        setlists.map { SetlistChoice(it, containsSong = it.id in containing) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    // Avisos de una sola vez ("Añadida a 2 setlists"): Channel, como en exportar
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    // selected = las casillas marcadas al pulsar Guardar
    fun saveSetlists(selected: Set<String>) {
        viewModelScope.launch {
            // Preguntamos a Room dónde está AHORA, por si algo cambió con la hoja abierta
            val current = setlistRepository.observeSetlistIdsWithSong(route.id).first()
            val change = SetlistMembership.plan(current, selected)
            if (change.isEmpty) return@launch
            change.toAdd.forEach { setlistRepository.addSong(it, route.id) }
            change.toRemove.forEach { setlistRepository.removeSong(it, route.id) }
            SetlistMembership.summary(change)?.let { _messages.send(it) }
        }
    }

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
