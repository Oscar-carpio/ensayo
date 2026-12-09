package dev.oscarsoria.ensayo.ui.setlists

import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterSharedTest {

    private val domingo = SharedSetlist("1", "Domingo", null, "Lidia", 5)
    private val boda = SharedSetlist("2", "Boda Ana", null, "Mario", 8)
    private val all = listOf(domingo, boda)

    @Test
    fun `sin texto devuelve todos`() {
        assertEquals(all, filterShared(all, " "))
    }

    @Test
    fun `busca por nombre del setlist o de quien lo comparte`() {
        assertEquals(listOf(boda), filterShared(all, "boda"))
        assertEquals(listOf(domingo), filterShared(all, "LIDIA"))
    }
}
