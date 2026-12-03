package dev.oscarsoria.ensayo.domain.tuner

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

// Una nota concreta: midi 69 = La4 = 440 Hz. Cada semitono suma 1.
data class Note(val midi: Int) {
    val name: String get() = NAMES[Math.floorMod(midi, 12)]
    val solfege: String get() = SOLFEGE[Math.floorMod(midi, 12)]
    val octave: Int get() = Math.floorDiv(midi, 12) - 1

    // "E2", "A#3"...
    val label: String get() = "$name$octave"

    fun frequency(a4: Float = A4): Float = a4 * 2f.pow((midi - 69) / 12f)

    companion object {
        const val A4 = 440f
        private val NAMES =
            listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
        private val SOLFEGE =
            listOf("Do", "Do#", "Re", "Re#", "Mi", "Fa", "Fa#", "Sol", "Sol#", "La", "La#", "Si")
    }
}

// Lo que enseña el afinador: qué nota es y cuánto le falta o le sobra
data class TunerReading(val frequency: Float, val note: Note, val cents: Float) {
    // ±5 cents: el oído humano ya casi no lo distingue
    val isInTune: Boolean get() = abs(cents) <= IN_TUNE_CENTS

    companion object {
        const val IN_TUNE_CENTS = 5f
    }
}

// Cuántos cents (centésimas de semitono) separan dos frecuencias.
// Positivo = más agudo (hay que aflojar); negativo = más grave (hay que apretar).
fun centsBetween(frequency: Float, reference: Float): Float =
    (1_200.0 * ln(frequency.toDouble() / reference) / ln(2.0)).toFloat()

// La nota más cercana a una frecuencia cualquiera (modo cromático)
fun readingFor(frequency: Float, a4: Float = Note.A4): TunerReading {
    val exactMidi = 69 + centsBetween(frequency, a4) / 100f
    val note = Note(exactMidi.roundToInt())
    return TunerReading(frequency, note, centsBetween(frequency, note.frequency(a4)))
}
