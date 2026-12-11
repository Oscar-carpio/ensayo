package dev.oscarsoria.ensayo.ui.musicos

import androidx.lifecycle.SavedStateHandle
import dev.oscarsoria.ensayo.domain.model.Instrument
import dev.oscarsoria.ensayo.domain.model.Member
import dev.oscarsoria.ensayo.domain.model.MemberRole
import dev.oscarsoria.ensayo.domain.model.Musician
import dev.oscarsoria.ensayo.testing.FakeAuthRepository
import dev.oscarsoria.ensayo.testing.FakeSharingRepository
import dev.oscarsoria.ensayo.testing.FakeSyncRepository
import dev.oscarsoria.ensayo.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MusicosViewModelTest {

    // Standard (no Unconfined): así controlamos el tiempo y el "debounce" de la búsqueda
    private val dispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(dispatcher)

    private val sharing = FakeSharingRepository()
    private val sync = FakeSyncRepository()
    private val auth = FakeAuthRepository()

    private val mario = Musician("u-mario", "Mario", "ma***@x.com", setOf(Instrument.BAJO))
    private val marta = Musician("u-marta", "Marta", "ma***@y.com", setOf(Instrument.VOZ))
    private val marioLector = Member(mario, MemberRole.VIEWER)

    private fun createViewModel() = MusicosViewModel(
        SavedStateHandle(mapOf("setlistId" to "set-1", "name" to "Domingo")),
        sharing,
        sync,
        auth
    )

    @Test
    fun `sin sesion pide entrar y no llama al servidor`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.needsLogin)
        assertEquals(0, sync.calls)
    }

    @Test
    fun `al abrir sincroniza y carga los miembros`() = runTest(dispatcher) {
        auth.startSession()
        sharing.users += mario
        sharing.membersBySetlist["set-1"] = mutableListOf(marioLector)

        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, sync.calls)
        assertFalse(state.isLoading)
        assertEquals(listOf(marioLector), state.members)
        assertEquals("Domingo", state.setlistName)
    }

    @Test
    fun `la busqueda espera a que dejes de escribir`() = runTest(dispatcher) {
        auth.startSession()
        sharing.users += listOf(mario, marta)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("ma")
        advanceTimeBy(100)
        viewModel.onQueryChange("mar")
        advanceTimeBy(100)
        viewModel.onQueryChange("mari")
        advanceUntilIdle()

        // Solo una pregunta al servidor, con el texto final
        assertEquals(listOf("mari"), sharing.searches)
        assertEquals(listOf(mario), viewModel.uiState.value.results)
    }

    @Test
    fun `con una sola letra no busca`() = runTest(dispatcher) {
        auth.startSession()
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("m")
        advanceUntilIdle()

        assertTrue(sharing.searches.isEmpty())
    }

    @Test
    fun `anadir un musico lo pone en la lista y lo quita de los resultados`() =
        runTest(dispatcher) {
            auth.startSession()
            sharing.users += listOf(mario, marta)
            val viewModel = createViewModel()
            advanceUntilIdle()
            viewModel.onQueryChange("ma")
            advanceUntilIdle()

            viewModel.add(mario)
            advanceUntilIdle()

            // Guía 24: le llega una invitación, así que sale como pendiente
            val state = viewModel.uiState.value
            assertEquals(listOf(marioLector.copy(pending = true)), state.members)
            assertEquals("", state.query)
            assertEquals(
                "Invitación enviada a Mario. Verá el setlist cuando la acepte.",
                state.message
            )
        }

    @Test
    fun `cancelar una invitacion pendiente`() = runTest(dispatcher) {
        auth.startSession()
        val marioInvitado = marioLector.copy(pending = true)
        sharing.users += mario
        sharing.membersBySetlist["set-1"] = mutableListOf(marioInvitado)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.remove(marioInvitado)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.members.isEmpty())
        assertEquals("Invitación a Mario cancelada", viewModel.uiState.value.message)
    }

    @Test
    fun `los que ya tienen acceso no salen en los resultados`() {
        val state = MusicosUiState(members = listOf(marioLector), results = listOf(mario, marta))

        assertEquals(listOf(marta), state.newResults)
    }

    @Test
    fun `quitar un musico y ver el error del servidor`() = runTest(dispatcher) {
        auth.startSession()
        sharing.users += mario
        sharing.membersBySetlist["set-1"] = mutableListOf(marioLector)
        val viewModel = createViewModel()
        advanceUntilIdle()

        sharing.nextError = "Sin conexión con el servidor. Inténtalo de nuevo."
        viewModel.remove(marioLector)
        advanceUntilIdle()
        assertEquals(listOf(marioLector), viewModel.uiState.value.members)
        assertEquals(
            "Sin conexión con el servidor. Inténtalo de nuevo.",
            viewModel.uiState.value.message
        )

        viewModel.remove(marioLector)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.members.isEmpty())
    }

    @Test
    fun `dar y quitar permiso de edicion`() = runTest(dispatcher) {
        auth.startSession()
        sharing.users += mario
        sharing.membersBySetlist["set-1"] = mutableListOf(marioLector)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.setCanEdit(marioLector, true)
        advanceUntilIdle()
        assertEquals(MemberRole.EDITOR, viewModel.uiState.value.members.single().role)
        assertEquals("Mario ya puede editar este setlist", viewModel.uiState.value.message)

        viewModel.setCanEdit(viewModel.uiState.value.members.single(), false)
        advanceUntilIdle()
        assertEquals(MemberRole.VIEWER, viewModel.uiState.value.members.single().role)
    }
}
