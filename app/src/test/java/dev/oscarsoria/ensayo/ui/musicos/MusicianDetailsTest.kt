package dev.oscarsoria.ensayo.ui.musicos

import dev.oscarsoria.ensayo.domain.model.Instrument
import dev.oscarsoria.ensayo.domain.model.Musician
import org.junit.Assert.assertEquals
import org.junit.Test

class MusicianDetailsTest {

    private val ana =
        Musician("u-1", "Ana", "an***@x.com", setOf(Instrument.GUITARRA, Instrument.VOZ))

    @Test
    fun `instrumentos, ciudad y email separados por rayas`() {
        assertEquals(
            "Voz · Guitarra — Sevilla — an***@x.com",
            musicianDetails(ana.copy(city = " Sevilla "))
        )
    }

    @Test
    fun `lo que esta vacio no sale`() {
        assertEquals("Voz · Guitarra — an***@x.com", musicianDetails(ana))
        assertEquals("an***@x.com", musicianDetails(ana.copy(instruments = emptySet())))
    }
}
