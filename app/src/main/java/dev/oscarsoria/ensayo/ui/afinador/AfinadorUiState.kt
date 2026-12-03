package dev.oscarsoria.ensayo.ui.afinador

import dev.oscarsoria.ensayo.domain.tuner.TunerReading
import dev.oscarsoria.ensayo.domain.tuner.Tuning
import dev.oscarsoria.ensayo.domain.tuner.readingFor

data class AfinadorUiState(
    // null = modo cromático (cualquier nota)
    val tuning: Tuning? = Tuning.GUITAR_STANDARD,
    val reading: TunerReading? = null,
    val isListening: Boolean = false,
    val error: String? = null
) {
    // La cuerda que estás tocando, para resaltarla (solo con una afinación elegida)
    val activeString: Int?
        get() {
            val current = reading ?: return null
            return tuning?.strings?.indexOf(current.note)?.takeIf { it >= 0 }
        }

    fun readingOf(frequency: Float): TunerReading =
        tuning?.readingFor(frequency) ?: readingFor(frequency)
}
