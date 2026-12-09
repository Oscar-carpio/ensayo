package dev.oscarsoria.ensayo.ui.compartido

import androidx.lifecycle.SavedStateHandle
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.testing.FakeSharingRepository
import dev.oscarsoria.ensayo.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CompartidoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sharing = FakeSharingRepository()
    private val a = item("a", 0)
    private val b = item("b", 1)
    private val c = item("c", 2)

    private fun setUp(canEdit: Boolean): CompartidoViewModel {
        sharing.shared.value = listOf(SharedSetlist("set-1", "Domingo", null, "Lidia", 3, canEdit))
        sharing.sharedItems.value = mapOf("set-1" to listOf(a, b, c))
        return CompartidoViewModel(SavedStateHandle(mapOf("id" to "set-1")), sharing)
    }

    private fun TestScope.startCollecting(viewModel: CompartidoViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }

    @Test
    fun `un editor sube una cancion y se guarda el nuevo orden`() = runTest {
        val viewModel = setUp(canEdit = true)
        startCollecting(viewModel)

        viewModel.moveUp(2)

        assertEquals(listOf("a", "c", "b"), sharing.lastUpdate?.map { it.song.id })
        val state = viewModel.uiState.value as CompartidoUiState.Success
        assertEquals(listOf("a", "c", "b"), state.items.map { it.song.id })
    }

    @Test
    fun `un editor quita una cancion y cambia la fecha`() = runTest {
        val viewModel = setUp(canEdit = true)
        startCollecting(viewModel)

        viewModel.removeSong("b")
        viewModel.setDate(5_000L)

        assertEquals(listOf("a", "c"), sharing.lastUpdate?.map { it.song.id })
        assertEquals(5_000L, sharing.lastUpdateDate)
    }

    @Test
    fun `un lector no puede editar aunque llame a la funcion`() = runTest {
        val viewModel = setUp(canEdit = false)
        startCollecting(viewModel)

        viewModel.moveDown(0)

        assertNull(sharing.lastUpdate)
    }

    @Test
    fun `si el servidor rechaza el cambio se ve el motivo`() = runTest {
        val viewModel = setUp(canEdit = true)
        startCollecting(viewModel)
        sharing.nextError = "Ya no puedes editar este setlist."

        viewModel.moveDown(0)

        assertEquals("Ya no puedes editar este setlist.", viewModel.message.value)
        assertFalse(viewModel.isSaving.value)
    }

    @Test
    fun `salirse avisa a la pantalla para volver atras`() = runTest {
        val viewModel = setUp(canEdit = false)
        startCollecting(viewModel)

        viewModel.leave()

        assertTrue(viewModel.left.value)
    }

    private fun item(id: String, position: Int) = SetlistItem(
        song = Song(id = id, title = id.uppercase(), musicalKey = "G", content = ""),
        position = position,
        semitones = 0
    )
}
