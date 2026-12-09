package dev.oscarsoria.ensayo.ui.compartido

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import dev.oscarsoria.ensayo.domain.util.moved
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CompartidoUiState {
    data object Loading : CompartidoUiState

    data object NotFound : CompartidoUiState

    data class Success(val setlist: SharedSetlist, val items: List<SetlistItem>) :
        CompartidoUiState
}

@HiltViewModel
class CompartidoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sharing: SharingRepository
) : ViewModel() {

    val setlistId: String = checkNotNull(savedStateHandle["id"])

    // Todo sale de Room: se ve aunque no haya internet (en el local de ensayo, por ejemplo)
    val uiState: StateFlow<CompartidoUiState> = combine(
        sharing.observeSharedSetlist(setlistId),
        sharing.observeSharedItems(setlistId)
    ) { setlist, items ->
        if (setlist == null) {
            CompartidoUiState.NotFound
        } else {
            CompartidoUiState.Success(setlist, items)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CompartidoUiState.Loading
    )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // true cuando te has salido: la pantalla vuelve atrás sola
    private val _left = MutableStateFlow(false)
    val left: StateFlow<Boolean> = _left.asStateFlow()

    fun leave() {
        viewModelScope.launch {
            when (val result = sharing.leave(setlistId)) {
                is ApiResult.Success -> _left.value = true
                is ApiResult.Failure -> _message.value = result.message
            }
        }
    }

    // ----- Solo si soy EDITOR -----
    // Cada cambio se manda al momento al servidor (necesita internet).
    // Room se actualiza con la respuesta y la pantalla se redibuja sola.

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    fun moveUp(index: Int) = edit { items -> items.moved(index, index - 1) }

    fun moveDown(index: Int) = edit { items -> items.moved(index, index + 1) }

    fun removeSong(songId: String) = edit { items -> items.filterNot { it.song.id == songId } }

    fun setDate(millis: Long?) = edit(date = { millis }) { it }

    private fun edit(
        date: (Long?) -> Long? = { it },
        change: (List<SetlistItem>) -> List<SetlistItem>
    ) {
        val current = uiState.value as? CompartidoUiState.Success ?: return
        if (!current.setlist.canEdit || _isSaving.value) return
        _isSaving.value = true
        viewModelScope.launch {
            val result = sharing.updateShared(
                setlistId = setlistId,
                name = current.setlist.name,
                date = date(current.setlist.date),
                items = change(current.items)
            )
            if (result is ApiResult.Failure) _message.value = result.message
            _isSaving.value = false
        }
    }

    fun dismissMessage() {
        _message.value = null
    }
}
