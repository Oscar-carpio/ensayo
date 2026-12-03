package dev.oscarsoria.ensayo.domain.tuner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class YinPitchDetectorTest {

    private val detector = YinPitchDetector(SAMPLE_RATE)

    private fun assertDetects(expected: Float, samples: FloatArray) {
        val detected = detector.detect(samples)
        assertNotNull("No detectó nada para $expected Hz", detected)
        // Menos de 2 cents de error: imperceptible
        val cents = centsBetween(detected!!, expected)
        assertEquals("Esperaba $expected Hz y detectó $detected Hz", 0f, cents, 2f)
    }

    @Test
    fun `detecta el La de referencia`() {
        assertDetects(440f, tone(440f))
    }

    @Test
    fun `detecta las seis cuerdas de la guitarra`() {
        Tuning.GUITAR_STANDARD.strings.forEach { note ->
            assertDetects(note.frequency(), tone(note.frequency()))
        }
    }

    @Test
    fun `con armonicos fuertes no se equivoca de octava`() {
        // Una cuerda grave real tiene el 2.º armónico casi tan fuerte como la nota
        assertDetects(82.41f, tone(82.41f, harmonics = listOf(0.9f, 0.6f, 0.3f)))
        assertDetects(110f, tone(110f, harmonics = listOf(0.8f, 0.5f)))
    }

    @Test
    fun `detecta el Mi grave del bajo`() {
        assertDetects(41.2f, tone(41.2f, harmonics = listOf(0.7f)))
    }

    @Test
    fun `distingue una cuerda un poco desafinada`() {
        // La cuerda La 10 cents alta
        val sharp = 110f * 1.005793f
        assertDetects(sharp, tone(sharp, harmonics = listOf(0.5f)))
    }

    @Test
    fun `aguanta algo de ruido de fondo`() {
        val clean = tone(196f, harmonics = listOf(0.5f))
        val hiss = noise(amplitude = 0.05f)
        assertDetects(196f, FloatArray(BUFFER_SIZE) { clean[it] + hiss[it] })
    }

    @Test
    fun `el silencio no es ninguna nota`() {
        assertNull(detector.detect(FloatArray(BUFFER_SIZE)))
        assertNull(detector.detect(tone(440f, amplitude = 0.001f)))
    }

    @Test
    fun `el ruido puro no es ninguna nota`() {
        assertNull(detector.detect(noise(amplitude = 0.5f)))
    }
}
