package dev.oscarsoria.ensayo.ui.musicos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.model.Member
import dev.oscarsoria.ensayo.domain.model.MemberRole
import dev.oscarsoria.ensayo.domain.model.Musician
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.AuthRepository
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import dev.oscarsoria.ensayo.domain.repository.SyncRepository
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MusicosViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sharing: SharingRepository,
    private val sync: SyncRepository,
    private val auth: AuthRepository
) : ViewModel() {

    // La navegación type-safe guarda cada campo de MusicosRoute con su nombre
    private val setlistId: String = checkNotNull(savedStateHandle["setlistId"])

    private val _uiState = MutableStateFlow(
        MusicosUiState(setlistName = savedStateHandle["name"] ?: "")
    )
    val uiState: StateFlow<MusicosUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            if (auth.session.first() == null) {
                _uiState.update { it.copy(isLoading = false, needsLogin = true) }
                return@launch
            }
            // El setlist tiene que existir en el servidor para poder compartirlo:
            // si lo acabas de crear, esta sync lo sube
            sync.sync()
            loadMembers()
        }
    }

    fun onQueryChange(text: String) {
        _uiState.update { it.copy(query = text, message = null) }
        searchJob?.cancel()
        val query = text.trim()
        if (!isSearchable(query)) {
            _uiState.update { it.copy(results = emptyList(), isSearching = false) }
            return
        }
        // "Debounce": esperamos a que dejes de escribir antes de preguntar al servidor.
        // Si escribes otra letra antes, este trabajo se cancela y empieza uno nuevo.
        searchJob = viewModelScope.launch {
            delay(SEARCH_DELAY_MS)
            _uiState.update { it.copy(isSearching = true) }
            when (val result = sharing.search(query)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(results = result.value, isSearching = false)
                }
                is ApiResult.Failure -> _uiState.update {
                    it.copy(isSearching = false, message = result.message)
                }
            }
        }
    }

    // Le llega una INVITACIÓN como "solo ver"; luego el dueño puede darle permiso de edición.
    // No verá el setlist hasta que la acepte
    fun add(musician: Musician) {
        viewModelScope.launch {
            when (val result = sharing.addMember(setlistId, musician.id, MemberRole.VIEWER)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        members = result.value,
                        query = "",
                        results = emptyList(),
                        message = "Invitación enviada a ${musician.displayName}. " +
                            "Verá el setlist cuando la acepte."
                    )
                }
                is ApiResult.Failure -> _uiState.update { it.copy(message = result.message) }
            }
        }
    }

    // canEdit true = EDITOR, false = VIEWER. Es el mismo PUT que al añadir
    fun setCanEdit(member: Member, canEdit: Boolean) {
        val role = if (canEdit) MemberRole.EDITOR else MemberRole.VIEWER
        if (member.role == role) return
        viewModelScope.launch {
            when (val result = sharing.addMember(setlistId, member.musician.id, role)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        members = result.value,
                        message = if (canEdit) {
                            "${member.musician.displayName} ya puede editar este setlist"
                        } else {
                            "${member.musician.displayName} ahora solo puede verlo"
                        }
                    )
                }
                is ApiResult.Failure -> _uiState.update { it.copy(message = result.message) }
            }
        }
    }

    fun remove(member: Member) {
        val musician = member.musician
        viewModelScope.launch {
            when (val result = sharing.removeMember(setlistId, musician.id)) {
                is ApiResult.Success -> _uiState.update { state ->
                    state.copy(
                        members = state.members.filterNot { it.musician.id == musician.id },
                        message = if (member.pending) {
                            "Invitación a ${musician.displayName} cancelada"
                        } else {
                            "${musician.displayName} ya no ve este setlist"
                        }
                    )
                }
                is ApiResult.Failure -> _uiState.update { it.copy(message = result.message) }
            }
        }
    }

    private suspend fun loadMembers() {
        when (val result = sharing.members(setlistId)) {
            is ApiResult.Success -> _uiState.update {
                it.copy(isLoading = false, members = result.value)
            }
            is ApiResult.Failure -> _uiState.update {
                it.copy(isLoading = false, message = result.message)
            }
        }
    }

    companion object {
        const val SEARCH_DELAY_MS = 400L
        const val MIN_QUERY = 2

        // Con @ se busca el email exacto; sin @, un trozo del nombre de al menos 2 letras
        internal fun isSearchable(query: String): Boolean =
            query.contains('@') || query.length >= MIN_QUERY
    }
}
