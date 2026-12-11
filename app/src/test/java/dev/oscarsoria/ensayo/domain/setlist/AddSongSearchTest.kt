package dev.oscarsoria.ensayo.ui.setlist

import dev.oscarsoria.ensayo.domain.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AddSongSearchTest {
    private val sublime = Song(
        title = "Sublime gracia",
        artist = "John Newton",
        musicalKey = "G",
        content = "[G]Sublime gracia del [C]Señor\n[G]que a un infeliz salvó"
    )
    private val alba = Song(
        title = "Al alba",
        musicalKey = "Am",
        content = "{title: Al alba}\n[Am]Si te dijera amor mío"
    )
    private val cumple = Song(
        title = "Cumpleaños feliz",
        musicalKey = "C",
        content = "[C]Cumpleaños feliz"
    )
    private val all = listOf(sublime, alba, cumple)

    @Test
    fun `sin texto salen todas, de la A a la Z`() {
        val result = AddSongSearch.search(all, "")
        assertEquals(
            listOf("Al alba", "Cumpleaños feliz", "Sublime gracia"),
            result.map { it.song.title }
        )
        assertTrue(result.all { it.snippet == null })
    }

    @Test
    fun `busca por título sin tildes ni mayúsculas`() {
        val result = AddSongSearch.search(all, "CUMPLEANOS")
        assertEquals(listOf(cumple), result.map { it.song })
        assertNull(result.single().snippet)
    }

    @Test
    fun `busca por artista`() {
        val result = AddSongSearch.search(all, "newton")
        assertEquals(listOf(sublime), result.map { it.song })
    }

    @Test
    fun `si la encuentra por la letra devuelve esa línea sin acordes`() {
        val result = AddSongSearch.search(all, "infeliz")
        assertEquals(listOf(sublime), result.map { it.song })
        assertEquals("que a un infeliz salvó", result.single().snippet)
    }

    @Test
    fun `sin coincidencias devuelve una lista vacía`() {
        assertTrue(AddSongSearch.search(all, "xyz").isEmpty())
    }
}
