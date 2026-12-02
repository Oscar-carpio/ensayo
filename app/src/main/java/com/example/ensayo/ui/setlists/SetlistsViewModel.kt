package com.example.ensayo.ui.setlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ensayo.domain.model.Setlist
import com.example.ensayo.domain.repository.SetlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SetlistsViewModel @Inject constructor(private val repository: SetlistRepository) :
    ViewModel() {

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
}

// Función pura (sin Android ni corrutinas): fácil de testear
internal fun filterSetlists(setlists: List<Setlist>, query: String): List<Setlist> {
    val text = query.trim()
    if (text.isEmpty()) return setlists
    return setlists.filter { it.name.contains(text, ignoreCase = true) }
}
