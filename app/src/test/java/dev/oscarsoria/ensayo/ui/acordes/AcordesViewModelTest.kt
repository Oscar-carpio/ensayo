package dev.oscarsoria.ensayo.ui.acordes

import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.chords.ChordLibrary
import dev.oscarsoria.ensayo.domain.chords.ChordType
import dev.oscarsoria.ensayo.testing.FakePreferencesRepository
import dev.oscarsoria.ensayo.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AcordesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val preferences = FakePreferencesRepository()
    private lateinit var viewModel: AcordesViewModel

    @Before
    fun setUp() {
        viewModel = AcordesViewModel(preferences)
    }

    private fun TestScope.startCollecting() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }

    @Test
    fun `al empezar muestra todos los acordes`() {
        assertEquals(ChordLibrary.all, viewModel.uiState.value.chords)
        assertNull(viewModel.uiState.value.selectedType)
    }

    @Test
    fun `filtrar por tipo deja solo ese tipo`() = runTest {
        startCollecting()
        viewModel.onTypeSelected(ChordType.MINOR)
        val chords = viewModel.uiState.value.chords
        assertTrue(chords.isNotEmpty())
        assertTrue(chords.all { it.type == ChordType.MINOR })
    }

    @Test
    fun `tocar un acorde lo abre y cerrar lo quita`() = runTest {
        startCollecting()
        val am = ChordLibrary.find("Am")!!
        viewModel.onChordClick(am)
        assertEquals(am, viewModel.uiState.value.selected)
        viewModel.onDismissDetail()
        assertNull(viewModel.uiState.value.selected)
    }

    @Test
    fun `cambiar la notación la guarda en las preferencias`() = runTest {
        startCollecting()
        viewModel.toggleNotation()
        assertEquals(Notation.LATIN, viewModel.uiState.value.notation)
    }
}
