package dev.oscarsoria.ensayo.domain.search

import dev.oscarsoria.ensayo.domain.model.Song
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

enum class SongSort(val label: String) {
    TITLE_ASC("A-Z"),
    TITLE_DESC("Z-A"),
    RECENT("Recientes")
}

object SongSearch {
    private val CHORD_TAG = Regex("\\[[^\\]]*]")
    private val ACCENTS = Regex("\\p{Mn}+")

    // Ordena como un diccionario español: "Ángel" va con la A y "ñ" después de "n"
    private val spanish: Collator = Collator.getInstance(Locale.forLanguageTag("es")).apply {
        strength = Collator.PRIMARY
    }

    // "Jesús" -> "jesus": sin mayúsculas ni tildes, para que buscar "jesus" lo encuentre
    fun normalize(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace(ACCENTS, "")
        .lowercase()

    // Solo la letra: quita los acordes [G] y las líneas de directivas {title: ...}
    fun lyricsOnly(content: String): String = content.lines()
        .filterNot { it.trimStart().startsWith("{") }
        .joinToString("\n") { it.replace(CHORD_TAG, "") }

    fun matches(song: Song, query: String): Boolean {
        val needle = normalize(query.trim())
        if (needle.isEmpty()) return true
        return normalize(song.title).contains(needle) ||
            normalize(song.artist).contains(needle) ||
            normalize(lyricsOnly(song.content)).contains(needle)
    }

    /**
     * Si la canción se ha encontrado SOLO por la letra, devuelve la línea donde aparece,
     * para enseñarla debajo del título. Si coincide el título o el artista, null.
     */
    fun lyricSnippet(song: Song, query: String): String? {
        val needle = normalize(query.trim())
        if (needle.isEmpty()) return null
        if (normalize(song.title).contains(needle) || normalize(song.artist).contains(needle)) {
            return null
        }
        return lyricsOnly(song.content)
            .lines()
            .map { it.trim() }
            .firstOrNull { normalize(it).contains(needle) }
    }

    fun sort(songs: List<Song>, sort: SongSort): List<Song> = when (sort) {
        SongSort.TITLE_ASC -> songs.sortedWith(compareBy(spanish) { it.title })
        SongSort.TITLE_DESC -> songs.sortedWith(compareByDescending(spanish) { it.title })
        SongSort.RECENT -> songs.sortedByDescending { it.createdAt }
    }
}
