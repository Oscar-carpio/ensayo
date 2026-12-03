package dev.oscarsoria.ensayo.domain.chords

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordLibraryTest {

    @Test
    fun `encuentra un acorde por su nombre`() {
        assertEquals("Am", ChordLibrary.find("Am")?.name)
    }

    @Test
    fun `entiende bemoles como sostenidos`() {
        // A# y Bb son la misma nota
        assertEquals("Bb", ChordLibrary.find("A#")?.name)
        assertEquals("C#m", ChordLibrary.find("Dbm")?.name)
    }

    @Test
    fun `ignora el bajo de los acordes con barra`() {
        assertEquals("G", ChordLibrary.find("G/B")?.name)
    }

    @Test
    fun `entiende alias habituales`() {
        assertEquals("Am", ChordLibrary.find("Amin")?.name)
        assertEquals("Cmaj7", ChordLibrary.find("CM7")?.name)
        assertEquals("Dsus2", ChordLibrary.find("D2")?.name)
    }

    @Test
    fun `devuelve null si no conoce el acorde`() {
        assertNull(ChordLibrary.find("G#dim7"))
        assertNull(ChordLibrary.find("Hola"))
    }

    @Test
    fun `todos los acordes caben en el diagrama de 4 trastes`() {
        ChordLibrary.all.forEach { shape ->
            shape.frets.filter { it > 0 }.forEach { fret ->
                assertTrue("${shape.name} se sale", fret - shape.baseFret in 0..3)
            }
        }
    }

    @Test
    fun `las cuerdas sin pisar no llevan dedo`() {
        ChordLibrary.all.forEach { shape ->
            shape.frets.zip(shape.fingers).forEach { (fret, finger) ->
                if (fret <= 0) assertEquals("${shape.name} tiene un dedo de más", 0, finger)
                if (fret > 0) assertTrue("${shape.name} sin dedo", finger in 1..4)
            }
        }
    }

    @Test
    fun `no hay dos acordes con el mismo nombre`() {
        val names = ChordLibrary.all.map { ChordLibrary.normalize(it.name) }
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun `byType filtra por tipo y null devuelve todos`() {
        assertTrue(ChordLibrary.byType(ChordType.MINOR).all { it.type == ChordType.MINOR })
        assertEquals(ChordLibrary.all, ChordLibrary.byType(null))
    }

    @Test
    fun `calcula las notas que suenan`() {
        assertEquals(listOf("C", "E", "G"), ChordLibrary.find("C")?.notes())
        assertEquals(listOf("A", "E", "C"), ChordLibrary.find("Am")?.notes())
        assertEquals(listOf("D", "A", "F#"), ChordLibrary.find("D")?.notes())
    }

    @Test
    fun `baseFret es 1 arriba del todo y sube con las cejillas altas`() {
        assertEquals(1, ChordLibrary.find("F")?.baseFret)
        assertEquals(1, ChordLibrary.find("B")?.baseFret)
        assertEquals(3, ChordLibrary.find("Cm")?.baseFret)
    }
}
