package dev.oscarsoria.ensayo.domain.chords

import dev.oscarsoria.ensayo.domain.chordpro.Transposer
import dev.oscarsoria.ensayo.domain.chords.ChordType.MAJOR
import dev.oscarsoria.ensayo.domain.chords.ChordType.MINOR
import dev.oscarsoria.ensayo.domain.chords.ChordType.OTHER
import dev.oscarsoria.ensayo.domain.chords.ChordType.SEVENTH

object ChordLibrary {

    // Van arriba del todo: en un object las propiedades se crean en orden, y byName las usa
    private val ROOT = Regex("^([A-G][#b]?)(.*)$")
    private val SUFFIX_ALIASES = mapOf(
        "min" to "m",
        "-" to "m",
        "min7" to "m7",
        "-7" to "m7",
        "M7" to "maj7",
        "7M" to "maj7",
        "sus" to "sus4",
        "2" to "sus2",
        "add2" to "add9"
    )

    val all: List<ChordShape> = listOf(
        // Mayores
        shape("C", MAJOR, "x32010", "032010"),
        shape("D", MAJOR, "xx0232", "000132"),
        shape("E", MAJOR, "022100", "023100"),
        shape("F", MAJOR, "133211", "134211", Barre(1, 0, 5)),
        shape("G", MAJOR, "320003", "210003"),
        shape("A", MAJOR, "x02220", "001230"),
        shape("B", MAJOR, "x24442", "012341", Barre(2, 1, 5)),
        shape("Bb", MAJOR, "x13331", "012341", Barre(1, 1, 5)),
        // Menores
        shape("Am", MINOR, "x02210", "002310"),
        shape("Bm", MINOR, "x24432", "013421", Barre(2, 1, 5)),
        shape("Cm", MINOR, "x35543", "013421", Barre(3, 1, 5)),
        shape("C#m", MINOR, "x46654", "013421", Barre(4, 1, 5)),
        shape("Dm", MINOR, "xx0231", "000231"),
        shape("Em", MINOR, "022000", "023000"),
        shape("Fm", MINOR, "133111", "134111", Barre(1, 0, 5)),
        shape("F#m", MINOR, "244222", "134111", Barre(2, 0, 5)),
        shape("Gm", MINOR, "355333", "134111", Barre(3, 0, 5)),
        // Séptimas
        shape("C7", SEVENTH, "x32310", "032410"),
        shape("D7", SEVENTH, "xx0212", "000213"),
        shape("E7", SEVENTH, "020100", "020100"),
        shape("G7", SEVENTH, "320001", "320001"),
        shape("A7", SEVENTH, "x02020", "002030"),
        shape("B7", SEVENTH, "x21202", "021304"),
        shape("Am7", SEVENTH, "x02010", "002010"),
        shape("Dm7", SEVENTH, "xx0211", "000211"),
        shape("Em7", SEVENTH, "020000", "020000"),
        // Otros: maj7, sus y add9
        shape("Cmaj7", OTHER, "x32000", "032000"),
        shape("Fmaj7", OTHER, "xx3210", "003210"),
        shape("Dsus2", OTHER, "xx0230", "000130"),
        shape("Dsus4", OTHER, "xx0233", "000134"),
        shape("Asus2", OTHER, "x02200", "001200"),
        shape("Asus4", OTHER, "x02230", "001230"),
        shape("Esus4", OTHER, "022200", "023400"),
        shape("Cadd9", OTHER, "x32030", "021030")
    )

    private val byName: Map<String, ChordShape> = all.associateBy { normalize(it.name) }

    // Busca el dibujo de un acorde. Entiende bemoles (Bb = A#), bajos (G/B -> G) y alias (Amin)
    fun find(chord: String): ChordShape? = byName[normalize(chord)]

    fun byType(type: ChordType?): List<ChordShape> =
        if (type == null) all else all.filter { it.type == type }

    internal fun normalize(chord: String): String {
        val withoutBass = chord.trim().substringBefore('/')
        val match = ROOT.find(withoutBass) ?: return withoutBass
        // transposeNote con 0 semitonos convierte el bemol en sostenido: Bb -> A#
        val root = Transposer.transposeNote(match.groupValues[1], 0)
        val suffix = match.groupValues[2]
        return root + (SUFFIX_ALIASES[suffix] ?: suffix)
    }

    // "x32010" se lee mejor que listOf(-1, 3, 2, 0, 1, 0)
    private fun shape(
        name: String,
        type: ChordType,
        frets: String,
        fingers: String,
        barre: Barre? = null
    ) = ChordShape(
        name = name,
        type = type,
        frets = frets.map { if (it == 'x') -1 else it.digitToInt() },
        fingers = fingers.map { it.digitToInt() },
        barre = barre
    )
}
