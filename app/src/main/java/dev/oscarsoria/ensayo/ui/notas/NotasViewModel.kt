package dev.oscarsoria.ensayo.ui.notas

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.model.SetlistNote
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.AuthRepository
import dev.oscarsoria.ensayo.domain.repository.NotesRepository
import dev.oscarsoria.ensayo.domain.repository.SyncRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class NotasViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val notes: NotesRepository,
    private val sync: SyncRepository,
    private val auth: AuthRepository
) : ViewModel() {

    // La navegación type-safe guarda cada campo de NotasRoute con su nombre
    private val setlistId: String = checkNotNull(savedStateHandle["setlistId"])

    private val _uiState = MutableStateFlow(
        NotasUiState(setlistName = savedStateHandle["name"] ?: "")
    )
    val uiState: StateFlow<NotasUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            if (auth.session.first() == null) {
                _uiState.update { it.copy(isLoading = false, needsLogin = true) }
                return@launch
            }
            // Si falla puede ser que el setlist sea tuyo y aún no esté en el servidor
            // (lo acabas de crear): sincronizamos una vez y lo volvemos a intentar
            if (load() is ApiResult.Failure) {
                sync.sync()
                load()
            }
        }
    }

    // Botón "Actualizar": por si alguien ha escrito mientras tenías la pantalla abierta
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            load()
        }
    }

    fun onDraftChange(text: String) {
        // No dejamos escribir más de lo que acepta el servidor
        if (text.length <= NotesRepository.MAX_LENGTH) {
            _uiState.update { it.copy(draft = text) }
        }
    }

    fun send() {
        val state = _uiState.value
        if (!state.canSend) return
        _uiState.update { it.copy(isSending = true, message = null) }
        viewModelScope.launch {
            when (val result = notes.add(setlistId, state.draft)) {
                // La nota nueva va arriba: el tablón va de la más nueva a la más vieja
                is ApiResult.Success -> _uiState.update {
                    it.copy(notes = listOf(result.value) + it.notes, draft = "", isSending = false)
                }
                // Si falla, el texto se queda escrito para volver a intentarlo
                is ApiResult.Failure -> _uiState.update {
                    it.copy(isSending = false, message = result.message)
                }
            }
        }
    }

    fun delete(note: SetlistNote) {
        viewModelScope.launch {
            when (val result = notes.delete(setlistId, note.id)) {
                is ApiResult.Success -> _uiState.update { state ->
                    state.copy(notes = state.notes.filterNot { it.id == note.id })
                }
                is ApiResult.Failure -> _uiState.update { it.copy(message = result.message) }
            }
        }
    }

    fun dismissMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private suspend fun load(): ApiResult<List<SetlistNote>> {
        val result = notes.notes(setlistId)
        when (result) {
            is ApiResult.Success -> _uiState.update {
                it.copy(isLoading = false, notes = result.value, message = null)
            }
            is ApiResult.Failure -> _uiState.update {
                it.copy(isLoading = false, message = result.message)
            }
        }
        return result
    }
}
