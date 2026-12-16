package dev.oscarsoria.ensayo.ui.cuenta

import dev.oscarsoria.ensayo.domain.repository.SyncResult
import org.junit.Assert.assertEquals
import org.junit.Test

class SyncMessageTest {

    @Test
    fun `sin rechazos el mensaje de siempre`() {
        assertEquals(
            "Sincronizado: 2 subidos, 3 recibidos",
            syncSuccessMessage(SyncResult.Success(uploaded = 2, downloaded = 3))
        )
    }

    @Test
    fun `con rechazos dice cuales`() {
        val result = SyncResult.Success(1, 0, rejected = listOf("Amazing Grace", "Viernes"))
        assertEquals(
            "Sincronizado: 1 subidos, 0 recibidos. No se pudieron subir: Amazing Grace, Viernes",
            syncSuccessMessage(result)
        )
    }
}
