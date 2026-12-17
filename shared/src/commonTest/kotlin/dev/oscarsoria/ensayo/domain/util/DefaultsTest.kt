package dev.oscarsoria.ensayo.domain.util

import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DefaultsTest {
    @Test
    fun `newId tiene el formato de un UUID y no se repite`() {
        val id = newId()
        assertTrue(
            Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}").matches(id)
        )
        assertNotEquals(id, newId())
    }

    @Test
    fun `nowMillis es una fecha de este siglo`() {
        // 1 de enero de 2020 en milisegundos
        assertTrue(nowMillis() > 1_577_836_800_000)
    }
}
