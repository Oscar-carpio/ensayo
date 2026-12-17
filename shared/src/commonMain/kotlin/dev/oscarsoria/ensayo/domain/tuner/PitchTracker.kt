package dev.oscarsoria.ensayo.domain.tuner

import kotlinx.coroutines.flow.Flow

// Escucha y va diciendo qué frecuencia suena (null = silencio o ruido).
// La versión real usa el micrófono; en los tests, una falsa que emite lo que queramos.
interface PitchTracker {
    // El micrófono solo está encendido mientras alguien recoge (collect) este Flow
    fun pitches(): Flow<Float?>
}
