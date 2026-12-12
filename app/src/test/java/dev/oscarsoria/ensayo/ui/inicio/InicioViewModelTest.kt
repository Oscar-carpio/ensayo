package dev.oscarsoria.ensayo.ui.inicio

import dev.oscarsoria.ensayo.domain.live.ActiveLive
import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.MemberRole
import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.util.EventDates
import dev.oscarsoria.ensayo.testing.FakeLiveRepository
import dev.oscarsoria.ensayo.testing.FakePreferencesRepository
import dev.oscarsoria.ensayo.testing.FakeSetlistRepository
import dev.oscarsoria.ensayo.testing.FakeSharingRepository
import dev.oscarsoria.ensayo.testing.FakeSongRepository
import dev.oscarsoria.ensayo.testing.MainDispatcherRule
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
    private val sharing = FakeSharingRepository()
    private val live = FakeLiveRepository()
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
        viewModel = InicioViewModel(setlists, songs, sharing, preferences, live)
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

    @Test
    fun `acceso rápido junta mis setlists y los compartidos con estrella`() = runTest {
        val deLidia = SharedSetlist(
            id = "s1",
            name = "Boda de Ana",
            date = null,
            ownerName = "Lidia",
            songCount = 4
        )
        setlists.emit(listOf(concierto, sinFecha))
        sharing.shared.value = listOf(deLidia)
        startCollecting()
        assertTrue(viewModel.uiState.value.quickSetlists.isEmpty())

        preferences.toggleFavoriteSetlist(concierto.id)
        preferences.toggleFavoriteSetlist(deLidia.id)

        val quick = viewModel.uiState.value.quickSetlists
        assertEquals(listOf("Boda de Ana", "Concierto"), quick.map { it.name })
        assertEquals("Lidia", quick.first().ownerName)
        assertTrue(quick.first().isShared)
        assertFalse(quick.last().isShared)
    }

    @Test
    fun `al abrir pregunta por invitaciones y las enseña en el aviso`() = runTest {
        startCollecting()
        assertEquals(1, sharing.invitationRefreshes)
        assertTrue(viewModel.uiState.value.invitations.isEmpty())

        sharing.invitations.value = listOf(
            Invitation("s1", "Boda de Ana", null, 4, "Lidia", MemberRole.VIEWER, 1L),
            Invitation("s2", "Ensayo", null, 2, "Mario", MemberRole.EDITOR, 2L)
        )

        val state = viewModel.uiState.value
        assertEquals(2, state.invitations.size)
        assertEquals("Tienes 2 invitaciones", state.invitationsTitle)
        val onlyOne = state.copy(invitations = state.invitations.take(1))
        assertEquals("Tienes 1 invitación", onlyOne.invitationsTitle)
    }

    // ---------- Guía 28: aviso de directos ----------

    private fun activeLive(name: String, youLead: Boolean = false) = ActiveLive(
        setlistId = "id-$name",
        setlistName = name,
        yours = false,
        leaderName = "Ana",
        leaderAvatar = null,
        leaderOnline = true,
        songId = "s1",
        musicians = 2,
        youLead = youLead
    )

    @Test
    fun `enseña los directos de los demás pero no el que dirijo yo`() = runTest {
        live.sessions = ApiResult.Success(
            listOf(activeLive("Domingo"), activeLive("Mi ensayo", youLead = true))
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.liveSessions.collect {}
        }

        assertEquals(listOf("Domingo"), viewModel.liveSessions.value.map { it.setlistName })
    }

    @Test
    fun `vuelve a preguntar cada 30 segundos mientras se ve Inicio`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.liveSessions.collect {}
        }
        assertEquals(1, live.calls)

        live.sessions = ApiResult.Success(listOf(activeLive("Domingo")))
        testScheduler.advanceTimeBy(InicioViewModel.LIVE_POLL_MILLIS + 1)

        assertEquals(2, live.calls)
        assertEquals(1, viewModel.liveSessions.value.size)
    }

    @Test
    fun `sin internet no sale ningún aviso`() = runTest {
        live.sessions = ApiResult.Failure("Sin conexión")
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.liveSessions.collect {}
        }

        assertTrue(viewModel.liveSessions.value.isEmpty())
    }
}
