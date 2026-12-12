package dev.oscarsoria.ensayo.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarTest {

    @Test
    fun `el nombre del servidor se convierte en avatar`() {
        assertEquals(Avatar.MICRO, Avatar.fromKey("MICRO"))
        assertEquals(Avatar.CORAZON, Avatar.fromKey(" corazon "))
    }

    @Test
    fun `sin avatar o con uno que esta version no conoce sale null`() {
        assertNull(Avatar.fromKey(null))
        assertNull(Avatar.fromKey(""))
        // Un avatar que añadamos en el futuro: la app vieja enseña las iniciales
        assertNull(Avatar.fromKey("DRAGON"))
    }

    @Test
    fun `iniciales de nombre y apellido`() {
        assertEquals("AL", Initials.of("Ana López"))
        assertEquals("AL", Initials.of("  ana   lópez  garcía "))
    }

    @Test
    fun `una sola palabra da una sola inicial y vacio da interrogacion`() {
        assertEquals("C", Initials.of("carpio"))
        assertEquals("?", Initials.of("   "))
    }

    @Test
    fun `el mismo nombre da siempre el mismo color y dentro de la lista`() {
        val count = Avatar.entries.size
        val first = Initials.colorIndex("Ana López", count)

        assertEquals(first, Initials.colorIndex(" ana lópez ", count))
        listOf("Ana", "Mario", "Lidia", "Zoe", "x", "").forEach { name ->
            assertTrue(Initials.colorIndex(name, count) in 0 until count)
        }
    }
}
