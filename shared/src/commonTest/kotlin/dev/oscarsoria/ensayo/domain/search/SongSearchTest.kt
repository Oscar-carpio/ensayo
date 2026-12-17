package dev.oscarsoria.ensayo.domain.search

import dev.oscarsoria.ensayo.domain.model.Song
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SongSearchTest {

    private val sublime = Song(
        title = "Sublime gracia",
        artist = "John Newton",
        musicalKey = "G",
        content = "{title: Sublime gracia}\n[G]Sublime [G7]gracia del [C]Se[G]ñor\n" +
            "que a un in[G]feliz [D]salvó",
        createdAt = 1_000
    )
    private val angel = Song(
        title = "Ángel de luz",
        musicalKey = "D",
        content = "[D]Canta con[A]migo, Je[D]sús",
        createdAt = 3_000
    )
    private val noche =
        Song(title = "Noche de paz", musicalKey = "C", content = "", createdAt = 2_000)

    @Test
    fun `normalize quita tildes y mayúsculas`() {
        assertEquals("jesus angel", SongSearch.normalize("Jesús ÁNGEL"))
    }

    @Test
    fun `lyricsOnly quita acordes y directivas`() {
        assertEquals(
            "Sublime gracia del Señor\nque a un infeliz salvó",
            SongSearch.lyricsOnly(sublime.content)
        )
    }

    @Test
    fun `encuentra por la letra aunque haya un acorde en medio de la palabra`() {
        // En el ChordPro es "Se[G]ñor": sin quitar acordes no lo encontraría
        assertTrue(SongSearch.matches(sublime, "señor"))
        assertTrue(SongSearch.matches(sublime, "infeliz"))
    }

    @Test
    fun `encuentra sin escribir tildes`() {
        assertTrue(SongSearch.matches(angel, "jesus"))
        assertTrue(SongSearch.matches(angel, "angel"))
    }

    @Test
    fun `no encuentra lo que no está`() {
        assertFalse(SongSearch.matches(sublime, "aleluya"))
    }

    @Test
    fun `el fragmento sale solo si se encontró por la letra`() {
        assertEquals("que a un infeliz salvó", SongSearch.lyricSnippet(sublime, "infeliz"))
        assertNull(SongSearch.lyricSnippet(sublime, "newton"))
        assertNull(SongSearch.lyricSnippet(sublime, ""))
    }

    @Test
    fun `A-Z ordena como un diccionario español`() {
        val sorted = SongSearch.sort(listOf(sublime, noche, angel), SongSort.TITLE_ASC)
        assertEquals(listOf(angel, noche, sublime), sorted)
    }

    @Test
    fun `Z-A es al revés`() {
        val sorted = SongSearch.sort(listOf(angel, noche, sublime), SongSort.TITLE_DESC)
        assertEquals(listOf(sublime, noche, angel), sorted)
    }

    @Test
    fun `Recientes pone primero la última creada`() {
        val sorted = SongSearch.sort(listOf(sublime, noche, angel), SongSort.RECENT)
        assertEquals(listOf(angel, noche, sublime), sorted)
    }

    @Test
    fun `la enye va despues de toda la n y las tildes no cuentan`() {
        val titles = listOf("Oración", "ñandú", "Nube", "Ángel", "nada")
        val sorted = titles.sortedBy { SongSearch.sortKey(it) }
        assertEquals(listOf("Ángel", "nada", "Nube", "ñandú", "Oración"), sorted)
    }

    @Test
    fun `normalize tambien quita dieresis y enyes`() {
        assertEquals("pinguino nino", SongSearch.normalize("Pingüino Niño"))
    }
}
