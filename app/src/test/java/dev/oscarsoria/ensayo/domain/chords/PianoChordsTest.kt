package dev.oscarsoria.ensayo.domain.chords

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PianoChordsTest {

    @Test
    fun `do mayor son do mi sol`() {
        val keys = PianoChords.keysFor("C")!!
        assertEquals(listOf(60, 64, 67), keys)
        assertEquals(listOf("C", "E", "G"), PianoChords.noteNames(keys))
    }

    @Test
    fun `menores septimas y maj7`() {
        assertEquals(listOf("A", "C", "E"), names("Am"))
        assertEquals(listOf("G", "B", "D", "F"), names("G7"))
        assertEquals(listOf("A", "C", "E", "G"), names("Am7"))
        assertEquals(listOf("C", "E", "G", "B"), names("Cmaj7"))
    }

    @Test
    fun `sus y add9`() {
        assertEquals(listOf("D", "E", "A"), names("Dsus2"))
        assertEquals(listOf("D", "G", "A"), names("Dsus4"))
        assertEquals(listOf("C", "D", "E", "G"), names("Cadd9"))
    }

    @Test
    fun `entiende bemoles bajos y alias como la guitarra`() {
        assertEquals(PianoChords.keysFor("A#"), PianoChords.keysFor("Bb"))
        assertEquals(PianoChords.keysFor("G"), PianoChords.keysFor("G/B"))
        assertEquals(PianoChords.keysFor("Am"), PianoChords.keysFor("Amin"))
    }

    @Test
    fun `acordes que no conocemos`() {
        assertNull(PianoChords.keysFor("C13b9"))
        assertNull(PianoChords.keysFor("hola"))
    }

    @Test
    fun `todos los acordes del glosario caben en el teclado`() {
        val last = PianoChords.FIRST_KEY + PianoChords.KEY_COUNT - 1
        ChordLibrary.all.forEach { shape ->
            val keys = PianoChords.keysFor(shape.name)
            assertNotNull("Falta ${shape.name}", keys)
            assertTrue("${shape.name} se sale", keys!!.all { it in PianoChords.FIRST_KEY..last })
        }
    }

    @Test
    fun `lo que suena en la guitarra esta en el piano`() {
        // La guitarra a veces se salta una nota (C7 no toca el Sol), así que
        // comprobamos que todas sus notas están en el acorde de piano
        ChordLibrary.all.forEach { shape ->
            val piano = PianoChords.noteNames(PianoChords.keysFor(shape.name)!!).toSet()
            assertTrue(shape.name, piano.containsAll(shape.notes()))
        }
    }

    @Test
    fun `teclas negras`() {
        assertTrue(PianoChords.isBlack(61)) // C#
        assertFalse(PianoChords.isBlack(64)) // E
    }

    private fun names(chord: String) = PianoChords.noteNames(PianoChords.keysFor(chord)!!)
}
