package dev.oscarsoria.ensayo.domain.chords

// Las teclas de un acorde en el piano. No hace falta dibujar cada acorde a mano
// (como en la guitarra): se calculan con teoría musical, raíz + intervalos.
object PianoChords {
    // El teclado que dibujamos: dos octavas desde el Do central (C4 = 60)
    const val FIRST_KEY = 60
    const val KEY_COUNT = 24

    private val ROOT = Regex("^([A-G]#?)(.*)$")
    private val NOTES = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

    // Semitonos desde la raíz. Ejemplo: mayor = raíz, +4 (3.ª mayor), +7 (5.ª)
    private val INTERVALS = mapOf(
        "" to listOf(0, 4, 7),
        "m" to listOf(0, 3, 7),
        "7" to listOf(0, 4, 7, 10),
        "m7" to listOf(0, 3, 7, 10),
        "maj7" to listOf(0, 4, 7, 11),
        "6" to listOf(0, 4, 7, 9),
        "m6" to listOf(0, 3, 7, 9),
        "sus2" to listOf(0, 2, 7),
        "sus4" to listOf(0, 5, 7),
        "7sus4" to listOf(0, 5, 7, 10),
        // En piano el 9 se suele tocar pegado a la raíz (como un 2): así cabe en una mano
        "add9" to listOf(0, 2, 4, 7),
        "dim" to listOf(0, 3, 6),
        "dim7" to listOf(0, 3, 6, 9),
        "m7b5" to listOf(0, 3, 6, 10),
        "aug" to listOf(0, 4, 8)
    )

    // Teclas (números MIDI) en posición fundamental, de grave a agudo.
    // Entiende lo mismo que el glosario de guitarra: Bb = A#, G/B -> G, Amin -> Am.
    // null si no conocemos ese tipo de acorde.
    fun keysFor(chord: String): List<Int>? {
        val match = ROOT.find(ChordLibrary.normalize(chord)) ?: return null
        val root = NOTES.indexOf(match.groupValues[1])
        val intervals = INTERVALS[match.groupValues[2]] ?: return null
        return intervals.map { FIRST_KEY + root + it }
    }

    // "C", "E", "G"
    fun noteNames(keys: List<Int>): List<String> = keys.map { NOTES[it % 12] }

    // ¿Es una tecla negra? (C#, D#, F#, G#, A#)
    fun isBlack(key: Int): Boolean = NOTES[key % 12].endsWith("#")
}
