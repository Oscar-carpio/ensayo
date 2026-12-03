package dev.oscarsoria.ensayo.domain.tuner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PitchSmootherTest {

    @Test
    fun `una lectura loca no mueve la aguja`() {
        val smoother = PitchSmoother(size = 5)
        listOf(110f, 110.2f, 109.9f, 220f).forEach { smoother.add(it) }
        // Mediana de 110, 110.2, 109.9 y 220 = (110 + 110.2) / 2
        assertEquals(110.1f, smoother.add(null)!!, 0.01f)
        assertEquals(110.2f, smoother.add(110.3f)!!, 0.01f)
    }

    @Test
    fun `solo recuerda las ultimas lecturas`() {
        val smoother = PitchSmoother(size = 3)
        listOf(100f, 100f, 100f, 200f, 200f).forEach { smoother.add(it) }
        assertEquals(200f, smoother.add(200f)!!, 0.01f)
    }

    @Test
    fun `tras un rato en silencio se olvida de la nota`() {
        val smoother = PitchSmoother(maxSilentFrames = 3)
        smoother.add(110f)
        assertEquals(110f, smoother.add(null)!!, 0.01f)
        assertEquals(110f, smoother.add(null)!!, 0.01f)
        assertNull(smoother.add(null))
    }
}
