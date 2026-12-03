package dev.oscarsoria.ensayo.ui.setlists

import dev.oscarsoria.ensayo.domain.model.Setlist
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterSetlistsTest {

    private val domingo = Setlist(name = "Culto domingo")
    private val jovenes = Setlist(name = "Reunión de jóvenes")
    private val all = listOf(domingo, jovenes)

    @Test
    fun `sin texto devuelve todos`() {
        assertEquals(all, filterSetlists(all, ""))
        assertEquals(all, filterSetlists(all, "   "))
    }

    @Test
    fun `busca sin importar mayúsculas`() {
        assertEquals(listOf(domingo), filterSetlists(all, "DOMINGO"))
    }

    @Test
    fun `busca por una parte del nombre`() {
        assertEquals(listOf(jovenes), filterSetlists(all, "jóv"))
    }

    @Test
    fun `si nada coincide devuelve lista vacía`() {
        assertEquals(emptyList<Setlist>(), filterSetlists(all, "boda"))
    }
}
