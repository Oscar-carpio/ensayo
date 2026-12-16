package dev.oscarsoria.ensayo.data.sync

import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class PushOutcomeTest {

    private fun httpError(code: Int) =
        HttpException(Response.error<Unit>(code, "".toResponseBody()))

    @Test
    fun `cuenta lo que se sube bien`() = runTest {
        val outcome = PushOutcome()
        outcome.tryUpload("A") {}
        outcome.tryUpload("B") {}
        assertEquals(2, outcome.uploaded)
        assertTrue(outcome.rejected.isEmpty())
    }

    @Test
    fun `un dato rechazado no corta los demas`() = runTest {
        val outcome = PushOutcome()
        outcome.tryUpload("Amazing Grace") { throw httpError(404) }
        outcome.tryUpload("Ensayo viernes") { throw httpError(400) }
        outcome.tryUpload("Otra") {}
        assertEquals(1, outcome.uploaded)
        assertEquals(listOf("Amazing Grace", "Ensayo viernes"), outcome.rejected)
    }

    @Test(expected = HttpException::class)
    fun `sesion caducada corta la sync entera`() = runTest {
        PushOutcome().tryUpload("A") { throw httpError(401) }
    }

    @Test(expected = HttpException::class)
    fun `fallo del servidor corta la sync entera`() = runTest {
        PushOutcome().tryUpload("A") { throw httpError(500) }
    }

    @Test(expected = IOException::class)
    fun `sin internet corta la sync entera`() = runTest {
        PushOutcome().tryUpload("A") { throw IOException("sin red") }
    }

    @Test
    fun `que codigos son rechazo de un dato`() {
        assertTrue(isRejectedItem(400))
        assertTrue(isRejectedItem(404))
        assertTrue(isRejectedItem(409))
        assertFalse(isRejectedItem(401))
        assertFalse(isRejectedItem(408))
        assertFalse(isRejectedItem(429))
        assertFalse(isRejectedItem(500))
    }
}
