package dev.oscarsoria.ensayo.domain.tuner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteTest {

    @Test
    fun `nombres y octavas`() {
        assertEquals("A4", Note(69).label)
        assertEquals("La", Note(69).solfege)
        assertEquals("E2", Note(40).label)
        assertEquals("Mi", Note(40).solfege)
        assertEquals("C4", Note(60).label)
        assertEquals("C#4", Note(61).label)
    }

    @Test
    fun `frecuencias de referencia`() {
        assertEquals(440f, Note(69).frequency(), 0.01f)
        assertEquals(82.41f, Note(40).frequency(), 0.01f)
        assertEquals(329.63f, Note(64).frequency(), 0.01f)
        // Con el La a 442 (algunas orquestas) todo sube un poco
        assertEquals(442f, Note(69).frequency(a4 = 442f), 0.01f)
    }

    @Test
    fun `una octava son 1200 cents y un semitono 100`() {
        assertEquals(1_200f, centsBetween(880f, 440f), 0.01f)
        assertEquals(100f, centsBetween(Note(70).frequency(), Note(69).frequency()), 0.01f)
    }

    @Test
    fun `lectura cromatica`() {
        val afinado = readingFor(440f)
        assertEquals("A4", afinado.note.label)
        assertEquals(0f, afinado.cents, 0.01f)
        assertTrue(afinado.isInTune)

        val alto = readingFor(445f)
        assertEquals("A4", alto.note.label)
        assertEquals(19.56f, alto.cents, 0.05f)
        assertFalse(alto.isInTune)

        // Casi un semitono por encima: ya es La#
        assertEquals("A#4", readingFor(460f).note.label)
    }
}
