package dev.oscarsoria.ensayo.ui.repertorio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import dev.oscarsoria.ensayo.domain.search.SongSearch
import dev.oscarsoria.ensayo.domain.search.SongSort
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Todo lo que el usuario elige en la pantalla, junto en un solo objeto
data class SongFilters(
    val query: String = "",
    val key: String? = null,
    val onlyFavorites: Boolean = false,
    val sort: SongSort = SongSort.TITLE_ASC
)

@HiltViewModel
class RepertorioViewModel @Inject constructor(
    repository: SongRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {
    private val filters = MutableStateFlow(SongFilters())

    val uiState: StateFlow<RepertorioUiState> =
        combine(
            repository.observeSongs(),
            filters,
            preferences.favoriteSongIds
        ) { songs, current, favorites ->
            if (songs.isEmpty()) {
                RepertorioUiState.Empty
            } else {
                val result = filterSongs(
                    songs = songs,
                    query = current.query,
                    key = current.key,
                    onlyFavorites = current.onlyFavorites,
                    favoriteIds = favorites,
                    sort = current.sort
                )
                RepertorioUiState.Success(
                    songs = result,
                    query = current.query,
                    selectedKey = current.key,
                    availableKeys = songs.map { it.musicalKey }.distinct().sorted(),
                    favoriteIds = favorites,
                    onlyFavorites = current.onlyFavorites,
                    sort = current.sort,
                    snippets = result.mapNotNull { song ->
                        SongSearch.lyricSnippet(song, current.query)?.let { song.id to it }
                    }.toMap()
                )
            }
        }
            .catch { emit(RepertorioUiState.Error(it.message ?: "Error desconocido")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = RepertorioUiState.Loading
            )

    fun onQueryChange(value: String) {
        filters.update { it.copy(query = value) }
    }

    fun onKeySelected(key: String) {
        filters.update { it.copy(key = if (it.key == key) null else key) }
    }

    fun onToggleOnlyFavorites() {
        filters.update { it.copy(onlyFavorites = !it.onlyFavorites) }
    }

    // Cada toque pasa al siguiente orden: A-Z -> Z-A -> Recientes -> A-Z...
    fun onCycleSort() {
        filters.update { it.copy(sort = it.sort.next()) }
    }

    fun onToggleFavorite(songId: String) {
        viewModelScope.launch { preferences.toggleFavorite(songId) }
    }

    private fun SongSort.next(): SongSort = SongSort.entries[(ordinal + 1) % SongSort.entries.size]
}

internal fun filterSongs(
    songs: List<Song>,
    query: String,
    key: String?,
    onlyFavorites: Boolean = false,
    favoriteIds: Set<String> = emptySet(),
    sort: SongSort = SongSort.TITLE_ASC
): List<Song> {
    val filtered = songs.filter { song ->
        val matchesQuery = SongSearch.matches(song, query)
        val matchesKey = key == null || song.musicalKey == key
        val matchesFavorite = !onlyFavorites || song.id in favoriteIds
        matchesQuery && matchesKey && matchesFavorite
    }
    return SongSearch.sort(filtered, sort)
}
