package dev.oscarsoria.ensayo.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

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
