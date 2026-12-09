package dev.oscarsoria.ensayo.ui.musicos

import dev.oscarsoria.ensayo.domain.model.Member
import dev.oscarsoria.ensayo.domain.model.Musician

data class MusicosUiState(
    val setlistName: String = "",
    val isLoading: Boolean = true,
    // Compartir necesita cuenta: sin sesión enseñamos un aviso
    val needsLogin: Boolean = false,
    val members: List<Member> = emptyList(),
    val query: String = "",
    val results: List<Musician> = emptyList(),
    val isSearching: Boolean = false,
    val message: String? = null
) {
    // En los resultados no repetimos a quien ya tiene acceso
    val newResults: List<Musician>
        get() = results.filter { result -> members.none { it.musician.id == result.id } }
}
