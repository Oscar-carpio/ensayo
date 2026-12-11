package dev.oscarsoria.ensayo.domain.setlist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetlistMembershipTest {

    @Test
    fun `marcar casillas nuevas añade`() {
        val change = SetlistMembership.plan(current = setOf("a"), selected = setOf("a", "b", "c"))
        assertEquals(setOf("b", "c"), change.toAdd)
        assertTrue(change.toRemove.isEmpty())
    }

    @Test
    fun `desmarcar quita`() {
        val change = SetlistMembership.plan(current = setOf("a", "b"), selected = setOf("b"))
        assertTrue(change.toAdd.isEmpty())
        assertEquals(setOf("a"), change.toRemove)
    }

    @Test
    fun `sin cambios no hay nada que hacer`() {
        val change = SetlistMembership.plan(current = setOf("a"), selected = setOf("a"))
        assertTrue(change.isEmpty)
        assertNull(SetlistMembership.summary(change))
    }

    @Test
    fun `el aviso cuenta añadidas y quitadas`() {
        val change = SetlistMembership.plan(current = setOf("a"), selected = setOf("b", "c"))
        assertEquals(
            "Añadida a 2 setlists · Quitada de 1 setlist",
            SetlistMembership.summary(change)
        )
    }

    @Test
    fun `el aviso en singular`() {
        val change = SetlistMembership.plan(current = emptySet(), selected = setOf("b"))
        assertEquals("Añadida a 1 setlist", SetlistMembership.summary(change))
    }
}
