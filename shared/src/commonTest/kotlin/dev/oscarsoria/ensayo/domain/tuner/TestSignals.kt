package dev.oscarsoria.ensayo.domain.tuner

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

const val SAMPLE_RATE = 44_100
const val BUFFER_SIZE = 4_096

// Un "sonido inventado": la frecuencia base y, si queremos, armónicos
// (las cuerdas reales suenan así: la nota + el doble + el triple...)
fun tone(
    frequency: Float,
    harmonics: List<Float> = emptyList(),
    amplitude: Float = 0.5f,
    size: Int = BUFFER_SIZE
): FloatArray = FloatArray(size) { i ->
    val t = i.toDouble() / SAMPLE_RATE
    var value = sin(2 * PI * frequency * t)
    harmonics.forEachIndexed { index, strength ->
        value += strength * sin(2 * PI * frequency * (index + 2) * t)
    }
    (amplitude * value).toFloat()
}

fun noise(amplitude: Float, seed: Int = 1): FloatArray {
    val random = Random(seed)
    return FloatArray(BUFFER_SIZE) { (random.nextFloat() * 2 - 1) * amplitude }
}
