package com.example.ensayo.ui.repertorio

import com.example.ensayo.domain.model.Song

sealed interface RepertorioUiState {
    data object Loading : RepertorioUiState
    data object Empty : RepertorioUiState
    data class Success(
        val songs: List<Song>,
        val query: String = "",
        val selectedKey: String? = null,
        val availableKeys: List<String> = emptyList(),
        val favoriteIds: Set<String> = emptySet(),
        val onlyFavorites: Boolean = false
    ) : RepertorioUiState {
        // Sin búsqueda ni filtros, las favoritas salen en su propia sección arriba
        val showFavoritesSection: Boolean
            get() = query.isBlank() &&
                selectedKey == null &&
                !onlyFavorites &&
                songs.any { it.id in favoriteIds }
    }
    data class Error(val message: String) : RepertorioUiState
}
