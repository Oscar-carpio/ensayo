package dev.oscarsoria.ensayo.ui.setlist

import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.search.SongSearch
import dev.oscarsoria.ensayo.domain.search.SongSort

// Un resultado del buscador. snippet = la línea de la letra donde salió (o null)
data class SongMatch(val song: Song, val snippet: String? = null)

/**
 * El buscador de «Añadir canciones» dentro de un setlist.
 * Reutiliza SongSearch (guía 13): busca en título, artista y letra, sin tildes.
 * Función pura: sin Android ni corrutinas, así se prueba en un test normal.
 */
object AddSongSearch {
    fun search(available: List<Song>, query: String): List<SongMatch> {
        val found = available.filter { SongSearch.matches(it, query) }
        return SongSearch.sort(found, SongSort.TITLE_ASC)
            .map { SongMatch(it, SongSearch.lyricSnippet(it, query)) }
    }
}
