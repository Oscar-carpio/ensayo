package dev.oscarsoria.ensayo.domain.tuner

// El micrófono da lecturas que bailan un poco (y alguna loca, una octava arriba).
// La mediana de las últimas lecturas es estable y no se deja engañar por una loca.
class PitchSmoother(private val size: Int = 5, private val maxSilentFrames: Int = 3) {
    private val recent = ArrayDeque<Float>()
    private var silentFrames = 0

    // Devuelve la frecuencia suavizada, o null si llevamos un rato en silencio
    fun add(frequency: Float?): Float? {
        if (frequency == null) {
            silentFrames++
            if (silentFrames >= maxSilentFrames) recent.clear()
            return if (recent.isEmpty()) null else median()
        }
        silentFrames = 0
        recent.addLast(frequency)
        if (recent.size > size) recent.removeFirst()
        return median()
    }

    fun reset() {
        recent.clear()
        silentFrames = 0
    }

    private fun median(): Float {
        val sorted = recent.sorted()
        val middle = sorted.size / 2
        return if (sorted.size % 2 == 1) {
            sorted[middle]
        } else {
            (sorted[middle - 1] + sorted[middle]) / 2
        }
    }
}
