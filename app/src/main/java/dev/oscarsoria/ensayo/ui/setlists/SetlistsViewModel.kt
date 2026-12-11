package dev.oscarsoria.ensayo.ui.setlists

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.data.share.InvalidSetlistFileException
import dev.oscarsoria.ensayo.data.share.SetlistFileCodec
import dev.oscarsoria.ensayo.data.share.SetlistTransfer
import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SetlistsViewModel @Inject constructor(
    private val repository: SetlistRepository,
    private val transfer: SetlistTransfer,
    private val sharing: SharingRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // Cada vez que cambian los setlists o lo que escribes, se vuelve a filtrar
    val setlists: StateFlow<List<Setlist>> = combine(
        repository.observeSetlists(),
        _query
    ) { all, text -> filterSetlists(all, text) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Los que me han compartido otros músicos, filtrados con el mismo buscador
    val shared: StateFlow<List<SharedSetlist>> = combine(
        sharing.observeShared(),
        _query
    ) { all, text -> filterShared(all, text) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Ids con estrella: salen en "Acceso rápido" de Inicio
    val favoriteIds: StateFlow<Set<String>> = preferences.favoriteSetlistIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet()
        )

    // Invitaciones pendientes: salen arriba del todo con Aceptar y Rechazar
    val invitations: StateFlow<List<Invitation>> = sharing.observeInvitations()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Resultado de aceptar o rechazar (null = no hay diálogo)
    private val _invitationMessage = MutableStateFlow<String?>(null)
    val invitationMessage: StateFlow<String?> = _invitationMessage.asStateFlow()

    init {
        // Al abrir la pestaña preguntamos si hay algo nuevo compartido (y nuevas invitaciones).
        // Si falla (sin internet), se queda lo que ya había en Room.
        viewModelScope.launch { sharing.refreshShared() }
    }

    fun accept(invitation: Invitation) {
        viewModelScope.launch {
            val result = sharing.acceptInvitation(invitation.setlistId)
            _invitationMessage.value = when (result) {
                is ApiResult.Success ->
                    "Ya tienes «${invitation.setlistName}» en Compartidos conmigo."
                is ApiResult.Failure -> result.message
            }
        }
    }

    fun decline(invitation: Invitation) {
        viewModelScope.launch {
            val result = sharing.declineInvitation(invitation.setlistId)
            // Si va bien no hace falta avisar: la invitación simplemente desaparece
            if (result is ApiResult.Failure) _invitationMessage.value = result.message
        }
    }

    fun dismissInvitationMessage() {
        _invitationMessage.value = null
    }

    fun onQueryChange(text: String) {
        _query.value = text
    }

    // date = null si no se eligió fecha
    fun create(name: String, date: Long? = null) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch { repository.save(Setlist(name = trimmed, date = date)) }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch { preferences.toggleFavoriteSetlist(id) }
    }

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }

    // Mensaje que se enseña al terminar de importar (null = no hay diálogo)
    private val _importMessage = MutableStateFlow<String?>(null)
    val importMessage: StateFlow<String?> = _importMessage.asStateFlow()

    fun importFile(uri: Uri) {
        viewModelScope.launch {
            _importMessage.value = try {
                SetlistFileCodec.summary(transfer.importFile(uri))
            } catch (e: InvalidSetlistFileException) {
                e.message
            } catch (e: IOException) {
                "No se pudo leer el archivo."
            } catch (e: SecurityException) {
                "Ensayo no tiene permiso para abrir ese archivo."
            }
        }
    }

    fun dismissImportMessage() {
        _importMessage.value = null
    }
}

// Función pura (sin Android ni corrutinas): fácil de testear
internal fun filterSetlists(setlists: List<Setlist>, query: String): List<Setlist> {
    val text = query.trim()
    if (text.isEmpty()) return setlists
    return setlists.filter { it.name.contains(text, ignoreCase = true) }
}

// También busca por el nombre de quien lo comparte ("lidia" encuentra los de Lidia)
internal fun filterShared(setlists: List<SharedSetlist>, query: String): List<SharedSetlist> {
    val text = query.trim()
    if (text.isEmpty()) return setlists
    return setlists.filter {
        it.name.contains(text, ignoreCase = true) || it.ownerName.contains(text, ignoreCase = true)
    }
}
