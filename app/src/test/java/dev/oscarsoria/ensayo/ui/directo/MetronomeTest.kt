package dev.oscarsoria.ensayo.ui.directo

import dev.oscarsoria.ensayo.testing.FakeClickPlayer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// runTest usa un reloj de mentira: advanceTimeBy(500) "pasa" medio segundo al instante
@OptIn(ExperimentalCoroutinesApi::class)
class MetronomeTest {

    private val player = FakeClickPlayer()

    // A 120 BPM cada pulso dura 500 ms
    private fun TestScope.passBeats(beats: Int) {
        advanceTimeBy(beats * 500L)
        runCurrent()
    }

    @Test
    fun `cuenta 1, 2, 3, 4 y luego arranca`() = runTest {
        val metronome = Metronome(backgroundScope, player)
        var started = false

        metronome.start(bpm = 120, withCountIn = true) { started = true }
        runCurrent()
        assertEquals(1, metronome.countIn.value)

        passBeats(1)
        assertEquals(2, metronome.countIn.value)
        passBeats(2)
        assertEquals(4, metronome.countIn.value)
        assertFalse(started)

        passBeats(1)
        assertNull(metronome.countIn.value)
        assertTrue(started)
        assertEquals(1, metronome.beat.value)
    }

    @Test
    fun `el pulso da la vuelta cada 4 tiempos`() = runTest {
        val metronome = Metronome(backgroundScope, player)
        metronome.start(bpm = 120, withCountIn = false) {}
        runCurrent()
        assertEquals(1, metronome.beat.value)

        passBeats(3)
        assertEquals(4, metronome.beat.value)
        passBeats(1)
        assertEquals(1, metronome.beat.value)
    }

    @Test
    fun `sin sonido no hace clic`() = runTest {
        val metronome = Metronome(backgroundScope, player)
        metronome.start(bpm = 120, withCountIn = true) {}
        passBeats(6)
        assertTrue(player.clicks.isEmpty())
    }

    @Test
    fun `con sonido hace clic y acentúa el primer tiempo`() = runTest {
        val metronome = Metronome(backgroundScope, player)
        metronome.toggleSound()
        metronome.start(bpm = 120, withCountIn = true) {}
        runCurrent()
        passBeats(4)
        // 4 de la cuenta + el primer pulso de la canción
        assertEquals(listOf(true, false, false, false, true), player.clicks)
    }

    @Test
    fun `stop lo para todo`() = runTest {
        val metronome = Metronome(backgroundScope, player)
        metronome.toggleSound()
        metronome.start(bpm = 120, withCountIn = true) {}
        passBeats(2)

        metronome.stop()
        val clicksAtStop = player.clicks.size
        passBeats(4)

        assertNull(metronome.countIn.value)
        assertNull(metronome.beat.value)
        assertEquals(clicksAtStop, player.clicks.size)
    }
}
