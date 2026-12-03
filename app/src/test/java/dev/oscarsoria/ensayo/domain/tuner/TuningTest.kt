package dev.oscarsoria.ensayo.domain.tuner

import org.junit.Assert.assertEquals
import org.junit.Test

class TuningTest {

    private val guitar = Tuning.GUITAR_STANDARD

    @Test
    fun `la guitarra estandar es Mi La Re Sol Si Mi`() {
        assertEquals(
            listOf("E2", "A2", "D3", "G3", "B3", "E4"),
            guitar.strings.map { it.label }
        )
    }

    @Test
    fun `reconoce que cuerda estas tocando`() {
        assertEquals(0, guitar.closestString(82f))
        assertEquals(1, guitar.closestString(111f))
        assertEquals(5, guitar.closestString(330f))
    }

    @Test
    fun `una cuerda muy floja se compara con su cuerda, no con otra nota`() {
        // La 6.ª (Mi, 82.4 Hz) muy floja, casi un semitono por debajo
        val reading = guitar.readingFor(78.5f)
        assertEquals("E2", reading.note.label)
        assertEquals(-84f, reading.cents, 1f)
    }

    @Test
    fun `drop D baja la sexta a Re`() {
        assertEquals("D2", Tuning.GUITAR_DROP_D.strings.first().label)
        assertEquals(0, Tuning.GUITAR_DROP_D.closestString(73.4f))
    }

    @Test
    fun `bajo y ukelele`() {
        assertEquals(listOf("E1", "A1", "D2", "G2"), Tuning.BASS_STANDARD.strings.map { it.label })
        assertEquals(listOf("G4", "C4", "E4", "A4"), Tuning.UKULELE.strings.map { it.label })
    }
}
