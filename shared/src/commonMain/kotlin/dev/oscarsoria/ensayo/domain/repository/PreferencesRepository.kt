package dev.oscarsoria.ensayo.domain.repository

import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val fontSize: Flow<Int>
    val notation: Flow<Notation>

    // Ids de las canciones marcadas con estrella en este móvil
    val favoriteSongIds: Flow<Set<String>>

    // Ids de los setlists con estrella (míos o compartidos): acceso rápido en Inicio
    val favoriteSetlistIds: Flow<Set<String>>

    // Claro, oscuro o lo que diga el móvil
    val themeMode: Flow<ThemeMode>

    suspend fun setFontSize(size: Int)

    suspend fun setNotation(notation: Notation)

    suspend fun toggleFavorite(songId: String)

    suspend fun toggleFavoriteSetlist(setlistId: String)

    suspend fun setThemeMode(mode: ThemeMode)

    companion object {
        const val DEFAULT_FONT_SIZE = 16
        const val MIN_FONT_SIZE = 12
        const val MAX_FONT_SIZE = 28
    }
}
