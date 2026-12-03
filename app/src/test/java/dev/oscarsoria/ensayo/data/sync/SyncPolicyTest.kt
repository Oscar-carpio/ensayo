package dev.oscarsoria.ensayo.data.sync

import dev.oscarsoria.ensayo.domain.repository.SyncResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncPolicyTest {

    @Test
    fun `si todo va bien se da por hecho`() {
        assertEquals(SyncDecision.DONE, decideSync(SyncResult.Success(1, 2), attempt = 0))
    }

    @Test
    fun `sin internet se reintenta`() {
        val sinRed = SyncResult.Failure("Sin conexión", canRetry = true)
        assertEquals(SyncDecision.RETRY, decideSync(sinRed, attempt = 0))
        assertEquals(SyncDecision.RETRY, decideSync(sinRed, attempt = MAX_SYNC_ATTEMPTS - 1))
    }

    @Test
    fun `tras demasiados intentos se rinde hasta la siguiente periodica`() {
        val sinRed = SyncResult.Failure("Sin conexión", canRetry = true)
        assertEquals(SyncDecision.GIVE_UP, decideSync(sinRed, attempt = MAX_SYNC_ATTEMPTS))
    }

    @Test
    fun `con la sesion caducada no tiene sentido reintentar`() {
        val caducada = SyncResult.Failure("Tu sesión ha caducado")
        assertEquals(SyncDecision.GIVE_UP, decideSync(caducada, attempt = 0))
    }

    @Test
    fun `que errores HTTP merecen reintento`() {
        assertTrue(isRetryable(500))
        assertTrue(isRetryable(503))
        assertTrue(isRetryable(408))
        assertTrue(isRetryable(429))
        assertFalse(isRetryable(400))
        assertFalse(isRetryable(401))
        assertFalse(isRetryable(404))
    }
}
