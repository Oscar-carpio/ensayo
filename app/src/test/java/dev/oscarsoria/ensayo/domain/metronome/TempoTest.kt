package dev.oscarsoria.ensayo.domain.metronome

import org.junit.Assert.assertEquals
import org.junit.Test

class TempoTest {

    @Test
    fun `120 BPM son 500 ms entre pulsos`() {
        assertEquals(500L, Tempo.beatIntervalMillis(120))
    }

    @Test
    fun `60 BPM es un pulso por segundo`() {
        assertEquals(1_000L, Tempo.beatIntervalMillis(60))
    }

    @Test
    fun `los BPM absurdos se recortan`() {
        assertEquals(Tempo.beatIntervalMillis(Tempo.MIN_BPM), Tempo.beatIntervalMillis(0))
        assertEquals(Tempo.beatIntervalMillis(Tempo.MAX_BPM), Tempo.beatIntervalMillis(1_000))
    }
}
