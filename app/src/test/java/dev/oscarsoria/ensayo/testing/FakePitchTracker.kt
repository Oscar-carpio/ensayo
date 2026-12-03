package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.tuner.PitchTracker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow

// Un "micrófono" que dice lo que los tests le manden con emit()
class FakePitchTracker : PitchTracker {
    private val heard = MutableSharedFlow<Float?>()

    // Cuántos están escuchando ahora mismo (0 = micrófono apagado)
    val listeners: Int get() = heard.subscriptionCount.value

    var failWith: Exception? = null

    suspend fun emit(frequency: Float?) = heard.emit(frequency)

    override fun pitches(): Flow<Float?> {
        val error = failWith
        return if (error != null) flow { throw error } else heard
    }
}
