package dev.oscarsoria.ensayo.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class AuthErrorMessageTest {

    @Test
    fun `cada codigo HTTP tiene su mensaje`() {
        assertEquals("Email o contraseña incorrectos", authErrorMessage(401))
        assertEquals("Ese email ya tiene cuenta. Prueba a entrar.", authErrorMessage(409))
        assertEquals("Error del servidor (500)", authErrorMessage(500))
    }
}
