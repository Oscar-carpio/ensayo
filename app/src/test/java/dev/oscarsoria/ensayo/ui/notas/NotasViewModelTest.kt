package dev.oscarsoria.ensayo.ui.notas

import androidx.lifecycle.SavedStateHandle
import dev.oscarsoria.ensayo.domain.model.SetlistNote
import dev.oscarsoria.ensayo.domain.repository.NotesRepository
import dev.oscarsoria.ensayo.testing.FakeAuthRepository
import dev.oscarsoria.ensayo.testing.FakeNotesRepository
import dev.oscarsoria.ensayo.testing.FakeSyncRepository
import dev.oscarsoria.ensayo.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotasViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(dispatcher)

    private val notes = FakeNotesRepository()
    private val sync = FakeSyncRepository()
    private val auth = FakeAuthRepository()

    private val deLidia = SetlistNote("n-lidia", "Empezamos a las 18:00", 500L, "Lidia", false)

    private fun createViewModel() = NotasViewModel(
        SavedStateHandle(mapOf("setlistId" to "set-1", "name" to "Domingo")),
        notes,
        sync,
        auth
    )

    @Test
    fun `sin sesion pide entrar y no llama al servidor`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.needsLogin)
        assertEquals(0, notes.loads)
    }

    @Test
    fun `al abrir carga las notas sin sincronizar`() = runTest(dispatcher) {
        auth.startSession()
        notes.notesBySetlist["set-1"] = mutableListOf(deLidia)

        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Domingo", state.setlistName)
        assertEquals(listOf(deLidia), state.notes)
        assertEquals(0, sync.calls)
    }

    @Test
    fun `si falla sincroniza una vez y lo vuelve a intentar`() = runTest(dispatcher) {
        auth.startSession()
        notes.nextError = "No puedes ver las notas"

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(1, sync.calls)
        assertEquals(2, notes.loads)
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun `enviar pone la nota arriba y limpia la caja`() = runTest(dispatcher) {
        auth.startSession()
        notes.notesBySetlist["set-1"] = mutableListOf(deLidia)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDraftChange("  Llevo el capo  ")
        viewModel.send()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf("Llevo el capo", "Empezamos a las 18:00"), state.notes.map { it.text })
        assertEquals("", state.draft)
        assertFalse(state.isSending)
    }

    @Test
    fun `una nota en blanco no se envia`() = runTest(dispatcher) {
        auth.startSession()
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDraftChange("   ")
        assertFalse(viewModel.uiState.value.canSend)
        viewModel.send()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.notes.isEmpty())
    }

    @Test
    fun `si falla el envio el texto se queda escrito`() = runTest(dispatcher) {
        auth.startSession()
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDraftChange("Ensayo a las 7")
        notes.nextError = "Sin conexión con el servidor. Inténtalo de nuevo."
        viewModel.send()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Ensayo a las 7", state.draft)
        assertEquals("Sin conexión con el servidor. Inténtalo de nuevo.", state.message)
        assertTrue(state.notes.isEmpty())
    }

    @Test
    fun `no deja escribir mas del limite`() = runTest(dispatcher) {
        auth.startSession()
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onDraftChange("a".repeat(NotesRepository.MAX_LENGTH))
        viewModel.onDraftChange("a".repeat(NotesRepository.MAX_LENGTH + 1))

        assertEquals(NotesRepository.MAX_LENGTH, viewModel.uiState.value.draft.length)
        assertEquals(0, viewModel.uiState.value.remaining)
    }

    @Test
    fun `borrar quita la nota del tablon`() = runTest(dispatcher) {
        auth.startSession()
        val mia = SetlistNote("n-mia", "Yo traigo el teclado", 600L, "Yo", true)
        notes.notesBySetlist["set-1"] = mutableListOf(mia, deLidia)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.delete(mia)
        advanceUntilIdle()

        assertEquals(listOf(deLidia), viewModel.uiState.value.notes)
    }
}
