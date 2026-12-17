package dev.oscarsoria.ensayo.domain.search

import dev.oscarsoria.ensayo.domain.model.Song

enum class SongSort(val label: String) {
    TITLE_ASC("A-Z"),
    TITLE_DESC("Z-A"),
    RECENT("Recientes")
}

object SongSearch {
    private val CHORD_TAG = Regex("\\[[^\\]]*]")

    // Letra con tilde -> letra sin tilde. java.text.Normalizer no existe en commonMain,
    // así que lo hacemos a mano (cubre español, catalán y portugués).
    private val PLAIN =
        mapOf(
            'á' to 'a',
            'à' to 'a',
            'â' to 'a',
            'ä' to 'a',
            'ã' to 'a',
            'é' to 'e',
            'è' to 'e',
            'ê' to 'e',
            'ë' to 'e',
            'í' to 'i',
            'ì' to 'i',
            'î' to 'i',
            'ï' to 'i',
            'ó' to 'o',
            'ò' to 'o',
            'ô' to 'o',
            'ö' to 'o',
            'õ' to 'o',
            'ú' to 'u',
            'ù' to 'u',
            'û' to 'u',
            'ü' to 'u',
            'ñ' to 'n',
            'ç' to 'c'
        )

    // "Jesús" -> "jesus": sin mayúsculas ni tildes, para que buscar "jesus" lo encuentre
    fun normalize(text: String): String = buildString(text.length) {
        for (c in text.lowercase()) append(PLAIN[c] ?: c)
    }

    /**
     * Clave para ordenar como un diccionario español (antes lo hacía java.text.Collator):
     * "Ángel" va con la A, mayúsculas y minúsculas dan igual, y la "ñ" va DESPUÉS de toda la "n".
     * Truco: la ñ se convierte en "n" + el carácter más alto que existe (\uFFFF), así
     * "nube" < "ñandú" (n\uFFFFandu) < "oración".
     */
    fun sortKey(text: String): String = buildString(text.length) {
        for (c in text.lowercase()) {
            if (c == 'ñ') append("n\uFFFF") else append(PLAIN[c] ?: c)
        }
    }

    // Solo la letra: quita los acordes [G] y las líneas de directivas {title: ...}
    fun lyricsOnly(content: String): String = content
        .lines()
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
        SongSort.TITLE_ASC -> songs.sortedBy { sortKey(it.title) }
        SongSort.TITLE_DESC -> songs.sortedByDescending { sortKey(it.title) }
        SongSort.RECENT -> songs.sortedByDescending { it.createdAt }
    }
}
