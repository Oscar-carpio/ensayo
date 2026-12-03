package dev.oscarsoria.ensayo.ui.afinador

import dev.oscarsoria.ensayo.domain.tuner.Tuning
import dev.oscarsoria.ensayo.testing.FakePitchTracker
import dev.oscarsoria.ensayo.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AfinadorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tracker = FakePitchTracker()
    private val viewModel = AfinadorViewModel(tracker)
    private val state get() = viewModel.uiState.value

    @Test
    fun `al empezar escucha y aun no hay nota`() {
        viewModel.start()
        assertTrue(state.isListening)
        assertNull(state.reading)
        assertEquals(1, tracker.listeners)
    }

    @Test
    fun `en modo guitarra reconoce la cuerda La afinada`() = runTest {
        viewModel.start()
        tracker.emit(110f)
        val reading = state.reading!!
        assertEquals("A2", reading.note.label)
        assertTrue(reading.isInTune)
        assertEquals(1, state.activeString)
    }

    @Test
    fun `una cuerda floja se compara con su cuerda`() = runTest {
        viewModel.start()
        tracker.emit(78.5f) // la 6.ª (Mi) muy floja
        assertEquals("E2", state.reading!!.note.label)
        assertTrue(state.reading!!.cents < -50)
        assertEquals(0, state.activeString)
    }

    @Test
    fun `en modo cromatico dice la nota mas cercana`() = runTest {
        viewModel.onTuningSelected(null)
        viewModel.start()
        tracker.emit(445f)
        assertEquals("A4", state.reading!!.note.label)
        assertFalse(state.reading!!.isInTune)
        assertNull(state.activeString)
    }

    @Test
    fun `tras un rato en silencio desaparece la nota`() = runTest {
        viewModel.start()
        tracker.emit(110f)
        repeat(3) { tracker.emit(null) }
        assertNull(state.reading)
    }

    @Test
    fun `al parar se apaga el microfono`() = runTest {
        viewModel.start()
        tracker.emit(110f)
        viewModel.stop()
        assertFalse(state.isListening)
        assertNull(state.reading)
        assertEquals(0, tracker.listeners)
    }

    @Test
    fun `llamar dos veces a start no abre dos microfonos`() {
        viewModel.start()
        viewModel.start()
        assertEquals(1, tracker.listeners)
    }

    @Test
    fun `cambiar de afinacion borra la lectura anterior`() = runTest {
        viewModel.start()
        tracker.emit(110f)
        viewModel.onTuningSelected(Tuning.BASS_STANDARD)
        assertNull(state.reading)
        assertEquals(Tuning.BASS_STANDARD, state.tuning)
    }

    @Test
    fun `si el microfono falla se muestra un error`() {
        tracker.failWith = IllegalStateException("ocupado")
        viewModel.start()
        assertFalse(state.isListening)
        assertNotNull(state.error)
    }
}
