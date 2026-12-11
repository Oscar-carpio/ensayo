package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.model.ThemeMode
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakePreferencesRepository : PreferencesRepository {
    private val fontSizeFlow = MutableStateFlow(PreferencesRepository.DEFAULT_FONT_SIZE)
    private val notationFlow = MutableStateFlow(Notation.AMERICAN)
    private val favoritesFlow = MutableStateFlow<Set<String>>(emptySet())
    private val favoriteSetlistsFlow = MutableStateFlow<Set<String>>(emptySet())
    private val themeModeFlow = MutableStateFlow(ThemeMode.SYSTEM)

    override val fontSize: Flow<Int> = fontSizeFlow
    override val notation: Flow<Notation> = notationFlow
    override val favoriteSongIds: Flow<Set<String>> = favoritesFlow
    override val favoriteSetlistIds: Flow<Set<String>> = favoriteSetlistsFlow
    override val themeMode: Flow<ThemeMode> = themeModeFlow

    override suspend fun setFontSize(size: Int) {
        fontSizeFlow.value = size
    }

    override suspend fun setNotation(notation: Notation) {
        notationFlow.value = notation
    }

    override suspend fun toggleFavorite(songId: String) {
        favoritesFlow.update { if (songId in it) it - songId else it + songId }
    }

    override suspend fun toggleFavoriteSetlist(setlistId: String) {
        favoriteSetlistsFlow.update { if (setlistId in it) it - setlistId else it + setlistId }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        themeModeFlow.value = mode
    }
}
