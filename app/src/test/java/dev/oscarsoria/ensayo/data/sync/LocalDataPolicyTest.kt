package dev.oscarsoria.ensayo.data.sync

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalDataPolicyTest {

    @Test
    fun `primera vez en este movil se sube todo`() {
        assertEquals(LocalDataAction.UPLOAD_ALL, decideLocalData(null, "ana@correo.es"))
    }

    @Test
    fun `misma cuenta no se toca nada`() {
        assertEquals(LocalDataAction.KEEP, decideLocalData("ana@correo.es", "ana@correo.es"))
    }

    @Test
    fun `misma cuenta con mayusculas sigue siendo la misma`() {
        assertEquals(LocalDataAction.KEEP, decideLocalData("ana@correo.es", "Ana@Correo.es"))
    }

    @Test
    fun `otra cuenta se borra lo del movil`() {
        assertEquals(LocalDataAction.WIPE, decideLocalData("ana@correo.es", "luis@correo.es"))
    }
}
