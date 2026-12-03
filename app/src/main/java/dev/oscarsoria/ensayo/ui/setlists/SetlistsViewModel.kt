package dev.oscarsoria.ensayo.ui.setlists

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.data.share.InvalidSetlistFileException
import dev.oscarsoria.ensayo.data.share.SetlistFileCodec
import dev.oscarsoria.ensayo.data.share.SetlistTransfer
import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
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
    private val transfer: SetlistTransfer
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

    fun onQueryChange(text: String) {
        _query.value = text
    }

    // date = null si no se eligió fecha
    fun create(name: String, date: Long? = null) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch { repository.save(Setlist(name = trimmed, date = date)) }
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
