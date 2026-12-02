package com.example.ensayo.ui.inicio

import com.example.ensayo.domain.model.Setlist
import com.example.ensayo.domain.model.SetlistItem
import com.example.ensayo.domain.model.Song
import com.example.ensayo.domain.util.EventDates
import com.example.ensayo.testing.FakePreferencesRepository
import com.example.ensayo.testing.FakeSetlistRepository
import com.example.ensayo.testing.FakeSongRepository
import com.example.ensayo.testing.MainDispatcherRule
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InicioViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val setlists = FakeSetlistRepository()
    private val songs = FakeSongRepository()
    private val preferences = FakePreferencesRepository()
    private lateinit var viewModel: InicioViewModel

    private val today = LocalDate.now()
    private fun inDays(days: Long) = EventDates.toMillis(today.plusDays(days))

    private val song = Song(title = "Sublime gracia", musicalKey = "G", content = "")
    private val concierto = Setlist(name = "Concierto", date = inDays(10))
    private val ensayo = Setlist(name = "Ensayo general", date = inDays(2))
    private val boda = Setlist(name = "Boda", date = inDays(20))
    private val pasado = Setlist(name = "Ya pasó", date = inDays(-3))
    private val sinFecha = Setlist(name = "Ideas")

    @Before
    fun setUp() {
        viewModel = InicioViewModel(setlists, songs, preferences)
    }

    private fun TestScope.startCollecting() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }

    @Test
    fun `al empezar está cargando`() {
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `sin eventos con fecha no hay próximo evento`() = runTest {
        setlists.emit(listOf(sinFecha, pasado))
        startCollecting()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.nextEvent)
        assertTrue(state.laterEvents.isEmpty())
    }

    @Test
    fun `el más cercano es el próximo y el resto va a Más adelante`() = runTest {
        setlists.emit(listOf(concierto, boda, ensayo, pasado, sinFecha))
        startCollecting()

        val state = viewModel.uiState.value
        assertEquals(ensayo.id, state.nextEvent?.setlist?.id)
        assertEquals(listOf(concierto.id, boda.id), state.laterEvents.map { it.setlist.id })
    }

    @Test
    fun `cuenta las canciones del evento`() = runTest {
        setlists.emit(listOf(ensayo))
        setlists.setItems(ensayo.id, listOf(SetlistItem(song, position = 0, semitones = 0)))
        startCollecting()

        assertEquals(1, viewModel.uiState.value.nextEvent?.songCount)
    }

    @Test
    fun `enseña solo las canciones favoritas`() = runTest {
        val other = Song(title = "Otra", musicalKey = "D", content = "")
        songs.emit(listOf(song, other))
        startCollecting()

        preferences.toggleFavorite(song.id)

        assertEquals(listOf(song), viewModel.uiState.value.favorites)
        assertEquals(2, viewModel.uiState.value.songCount)
    }
}
