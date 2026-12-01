package com.example.ensayo.domain.repository

import com.example.ensayo.domain.chordpro.Notation
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val fontSize: Flow<Int>
    val notation: Flow<Notation>

    // Ids de las canciones marcadas con estrella en este móvil
    val favoriteSongIds: Flow<Set<String>>

    suspend fun setFontSize(size: Int)

    suspend fun setNotation(notation: Notation)

    suspend fun toggleFavorite(songId: String)

    companion object {
        const val DEFAULT_FONT_SIZE = 16
        const val MIN_FONT_SIZE = 12
        const val MAX_FONT_SIZE = 28
    }
}
