package dev.oscarsoria.ensayo.domain.model

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThemeModeTest {

    @Test
    fun `Sistema copia lo que diga el móvil`() {
        assertTrue(ThemeMode.SYSTEM.isDark(systemDark = true))
        assertFalse(ThemeMode.SYSTEM.isDark(systemDark = false))
    }

    @Test
    fun `Claro nunca es oscuro`() {
        assertFalse(ThemeMode.LIGHT.isDark(systemDark = true))
    }

    @Test
    fun `Oscuro siempre es oscuro`() {
        assertTrue(ThemeMode.DARK.isDark(systemDark = false))
    }
}
