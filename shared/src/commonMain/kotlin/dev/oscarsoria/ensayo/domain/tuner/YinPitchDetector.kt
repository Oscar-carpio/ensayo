package dev.oscarsoria.ensayo.domain.tuner

import kotlin.math.sqrt

// Detecta la frecuencia (Hz) de un trozo de sonido con el algoritmo YIN
// (de Cheveigné y Kawahara, 2002), el clásico de los afinadores.
// Idea: buscar cada cuánto se repite la onda. Si se repite cada 401 muestras
// y grabamos 44 100 muestras por segundo, la nota es 44 100 / 401 ≈ 110 Hz (La).
class YinPitchDetector(
    private val sampleRate: Int,
    minFrequency: Float = 30f, // por debajo del Mi grave del bajo (41 Hz)
    maxFrequency: Float = 1_500f,
    // Cuánto "parecido" exigimos (0 = idéntico). 0.15 es lo típico
    private val threshold: Float = 0.15f,
    // Por debajo de este volumen consideramos que es silencio
    private val minVolume: Float = 0.01f
) {
    private val minLag = (sampleRate / maxFrequency).toInt()
    private val maxLag = (sampleRate / minFrequency).toInt()

    // Devuelve null si hay silencio o no se distingue ninguna nota clara
    fun detect(samples: FloatArray): Float? {
        if (volume(samples) < minVolume) return null
        val window = samples.size / 2
        val lastLag = minOf(maxLag, window - 1)
        if (lastLag <= minLag) return null

        val d = normalizedDifference(samples, window, lastLag)
        val lag = firstDip(d, lastLag) ?: return null
        return sampleRate / refine(d, lag, lastLag)
    }

    // Pasos 1 y 2 de YIN: cuánto se diferencia la onda de sí misma desplazada `lag`
    // muestras, normalizado para que un 0 sea "se repite perfectamente".
    private fun normalizedDifference(x: FloatArray, window: Int, lastLag: Int): FloatArray {
        val d = FloatArray(lastLag + 1)
        d[0] = 1f
        var runningSum = 0f
        for (lag in 1..lastLag) {
            var sum = 0f
            for (i in 0 until window) {
                val delta = x[i] - x[i + lag]
                sum += delta * delta
            }
            runningSum += sum
            d[lag] = if (runningSum == 0f) 1f else sum * lag / runningSum
        }
        return d
    }

    // Paso 3: el primer valle que baja del umbral (el primero evita errores de octava)
    private fun firstDip(d: FloatArray, lastLag: Int): Int? {
        var lag = minLag.coerceAtLeast(2)
        while (lag < lastLag) {
            if (d[lag] < threshold) {
                // Bajamos hasta el fondo del valle
                while (lag + 1 < lastLag && d[lag + 1] < d[lag]) lag++
                return lag
            }
            lag++
        }
        return null
    }

    // Paso 4: interpolación parabólica para afinar entre dos muestras.
    // Sin esto, a 110 Hz solo podríamos distinguir saltos de ~0,3 Hz.
    private fun refine(d: FloatArray, lag: Int, lastLag: Int): Float {
        if (lag < 1 || lag + 1 > lastLag) return lag.toFloat()
        val left = d[lag - 1]
        val center = d[lag]
        val right = d[lag + 1]
        val denominator = left + right - 2 * center
        if (denominator == 0f) return lag.toFloat()
        return lag + (left - right) / (2 * denominator)
    }

    // Volumen medio (RMS) del trozo
    private fun volume(samples: FloatArray): Float {
        if (samples.isEmpty()) return 0f
        var sum = 0f
        for (s in samples) sum += s * s
        return sqrt(sum / samples.size)
    }
}
