package dev.oscarsoria.ensayo.domain.tuner

import kotlin.math.abs

// Una afinación: las cuerdas en el orden en que se dibujan (de la 6.ª a la 1.ª)
data class Tuning(val name: String, val strings: List<Note>) {

    // La cuerda que (probablemente) estás tocando: la más cercana en cents
    fun closestString(frequency: Float, a4: Float = Note.A4): Int =
        strings.indices.minBy { abs(centsBetween(frequency, strings[it].frequency(a4))) }

    // Lectura comparando con ESA cuerda (no con la nota más cercana):
    // si tocas la 6.ª muy floja, te dice "Mi, -80 cents" y no "Re#"
    fun readingFor(frequency: Float, a4: Float = Note.A4): TunerReading {
        val note = strings[closestString(frequency, a4)]
        return TunerReading(frequency, note, centsBetween(frequency, note.frequency(a4)))
    }

    companion object {
        private fun notes(vararg midi: Int) = midi.map { Note(it) }

        val GUITAR_STANDARD = Tuning("Guitarra estándar", notes(40, 45, 50, 55, 59, 64))
        val GUITAR_DROP_D = Tuning("Guitarra Drop D", notes(38, 45, 50, 55, 59, 64))
        val BASS_STANDARD = Tuning("Bajo 4 cuerdas", notes(28, 33, 38, 43))
        val UKULELE = Tuning("Ukelele", notes(67, 60, 64, 69))

        val ALL = listOf(GUITAR_STANDARD, GUITAR_DROP_D, BASS_STANDARD, UKULELE)
    }
}
