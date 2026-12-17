package dev.oscarsoria.ensayo.domain.chords

import dev.oscarsoria.ensayo.domain.chordpro.Transposer

enum class ChordType(val label: String) {
    MAJOR("Mayores"),
    MINOR("Menores"),
    SEVENTH("Séptimas"),
    OTHER("Otros")
}

// Cejilla: un dedo pisando varias cuerdas en el mismo traste (cuerdas contadas de 0 a 5)
data class Barre(val fret: Int, val firstString: Int, val lastString: Int)

/**
 * Un acorde de guitarra. Las listas van de la 6.ª cuerda (Mi grave) a la 1.ª (Mi agudo).
 * frets: -1 = no se toca (X), 0 = al aire (O), 1 o más = traste que se pisa.
 * fingers: 0 = sin dedo, 1 = índice, 2 = corazón, 3 = anular, 4 = meñique.
 */
data class ChordShape(
    val name: String,
    val type: ChordType,
    val frets: List<Int>,
    val fingers: List<Int>,
    val barre: Barre? = null
) {
    init {
        require(frets.size == STRINGS && fingers.size == STRINGS) {
            "$name necesita 6 trastes y 6 dedos"
        }
    }

    // Primer traste que se dibuja: 1 si el acorde cabe arriba del todo, si no el más bajo pisado
    val baseFret: Int
        get() {
            val pressed = frets.filter { it > 0 }
            return if (pressed.isEmpty() || pressed.max() <= VISIBLE_FRETS) 1 else pressed.min()
        }

    // Notas que suenan, sin repetir, de grave a agudo (C x32010 -> C, E, G)
    fun notes(): List<String> = frets.mapIndexedNotNull { string, fret ->
        if (fret < 0) null else Transposer.transposeNote(OPEN_STRINGS[string], fret)
    }.distinct()

    companion object {
        const val STRINGS = 6
        const val VISIBLE_FRETS = 4
        val OPEN_STRINGS = listOf("E", "A", "D", "G", "B", "E")
    }
}
