package dev.oscarsoria.ensayo.ui.inicio

import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickSetlistsTest {
    private val ensayo = Setlist(id = "a", name = "Ensayo martes", date = 1_000L)
    private val concierto = Setlist(id = "b", name = "Concierto")
    private val angeles = Setlist(id = "c", name = "Ángeles")
    private val compartido = SharedSetlist(
        id = "s",
        name = "Boda",
        date = null,
        ownerName = "Lidia",
        songCount = 3
    )

    @Test
    fun `sin estrellas no hay acceso rápido`() {
        val own = listOf(ensayo, concierto)
        val result = QuickSetlists.build(own, listOf(compartido), emptySet())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `solo salen los que tienen estrella`() {
        val result = QuickSetlists.build(listOf(ensayo, concierto), emptyList(), setOf("a"))
        assertEquals(listOf("Ensayo martes"), result.map { it.name })
        assertEquals(1_000L, result.single().date)
    }

    @Test
    fun `los compartidos llevan el nombre del dueño`() {
        val result = QuickSetlists.build(emptyList(), listOf(compartido), setOf("s"))
        assertEquals("Lidia", result.single().ownerName)
        assertTrue(result.single().isShared)
    }

    @Test
    fun `se ordenan por nombre como en un diccionario`() {
        val result = QuickSetlists.build(
            own = listOf(ensayo, concierto, angeles),
            shared = listOf(compartido),
            favoriteIds = setOf("a", "b", "c", "s")
        )
        // "Ángeles" va con la A, no al final por la tilde
        assertEquals(
            listOf("Ángeles", "Boda", "Concierto", "Ensayo martes"),
            result.map { it.name }
        )
    }

    @Test
    fun `un id que ya no existe se ignora`() {
        val result = QuickSetlists.build(listOf(ensayo), emptyList(), setOf("a", "borrado"))
        assertEquals(listOf("a"), result.map { it.id })
    }
}
