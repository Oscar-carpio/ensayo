package dev.oscarsoria.ensayo.ui.repertorio

import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import dev.oscarsoria.ensayo.domain.search.SongSort
import dev.oscarsoria.ensayo.testing.FakePreferencesRepository
import dev.oscarsoria.ensayo.testing.FakeSongRepository
import dev.oscarsoria.ensayo.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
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
class RepertorioViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeSongRepository()
    private val preferences = FakePreferencesRepository()
    private lateinit var viewModel: RepertorioViewModel

    private val amazing = Song(
        title = "Amazing Grace",
        artist = "John Newton",
        musicalKey = "G",
        content = ""
    )
    private val holy = Song(title = "Holy Holy Holy", musicalKey = "D", content = "")

    @Before
    fun setUp() {
        viewModel = RepertorioViewModel(repository, preferences)
    }

    // stateIn(WhileSubscribed) solo trabaja si alguien escucha: simulamos la pantalla
    private fun TestScope.startCollecting() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }

    private fun successState() = viewModel.uiState.value as RepertorioUiState.Success

    @Test
    fun `el estado inicial es Loading`() {
        assertEquals(RepertorioUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `sin canciones muestra Empty`() = runTest {
        startCollecting()
        assertEquals(RepertorioUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `con canciones muestra Success y los tonos disponibles`() = runTest {
        repository.emit(listOf(amazing, holy))
        startCollecting()
        assertEquals(listOf(amazing, holy), successState().songs)
        assertEquals(listOf("D", "G"), successState().availableKeys)
    }

    @Test
    fun `al buscar se filtra la lista`() = runTest {
        repository.emit(listOf(amazing, holy))
        startCollecting()
        viewModel.onQueryChange("holy")
        assertEquals(listOf(holy), successState().songs)
        assertEquals("holy", successState().query)
    }

    @Test
    fun `seleccionar el mismo tono dos veces lo desactiva`() = runTest {
        repository.emit(listOf(amazing, holy))
        startCollecting()
        viewModel.onKeySelected("G")
        assertEquals("G", successState().selectedKey)
        viewModel.onKeySelected("G")
        assertNull(successState().selectedKey)
    }

    @Test
    fun `reacciona cuando el repositorio cambia`() = runTest {
        startCollecting()
        assertEquals(RepertorioUiState.Empty, viewModel.uiState.value)
        repository.save(amazing)
        assertEquals(listOf(amazing), successState().songs)
    }

    @Test
    fun `si el repositorio falla muestra Error`() = runTest {
        val failing = object : SongRepository by FakeSongRepository() {
            override fun observeSongs(): Flow<List<Song>> = flow {
                throw IllegalStateException("Disco lleno")
            }
        }
        viewModel = RepertorioViewModel(failing, preferences)
        startCollecting()
        assertEquals(RepertorioUiState.Error("Disco lleno"), viewModel.uiState.value)
    }

    @Test
    fun `marcar una favorita la guarda y muestra la seccion`() = runTest {
        repository.emit(listOf(amazing, holy))
        startCollecting()

        viewModel.onToggleFavorite(holy.id)

        assertEquals(setOf(holy.id), successState().favoriteIds)
        assertTrue(successState().showFavoritesSection)
    }

    @Test
    fun `el filtro Favoritas deja solo las marcadas`() = runTest {
        repository.emit(listOf(amazing, holy))
        startCollecting()
        viewModel.onToggleFavorite(amazing.id)

        viewModel.onToggleOnlyFavorites()

        assertEquals(listOf(amazing), successState().songs)
        assertFalse(successState().showFavoritesSection)
    }

    @Test
    fun `desmarcar una favorita la quita`() = runTest {
        repository.emit(listOf(amazing, holy))
        startCollecting()
        viewModel.onToggleFavorite(amazing.id)

        viewModel.onToggleFavorite(amazing.id)

        assertTrue(successState().favoriteIds.isEmpty())
        assertFalse(successState().showFavoritesSection)
    }

    @Test
    fun `buscar por la letra muestra la línea encontrada`() = runTest {
        val withLyrics = holy.copy(content = "[D]Holy, holy, [G]holy, Lord God Al[D]mighty")
        repository.emit(listOf(amazing, withLyrics))
        startCollecting()

        viewModel.onQueryChange("almighty")

        assertEquals(listOf(withLyrics), successState().songs)
        assertEquals("Holy, holy, holy, Lord God Almighty", successState().snippets[withLyrics.id])
    }

    @Test
    fun `el orden va de A-Z a Z-A, Recientes y vuelta a empezar`() = runTest {
        repository.emit(listOf(amazing, holy))
        startCollecting()
        assertEquals(SongSort.TITLE_ASC, successState().sort)

        viewModel.onCycleSort()
        assertEquals(SongSort.TITLE_DESC, successState().sort)
        assertEquals(listOf(holy, amazing), successState().songs)

        viewModel.onCycleSort()
        assertEquals(SongSort.RECENT, successState().sort)

        viewModel.onCycleSort()
        assertEquals(SongSort.TITLE_ASC, successState().sort)
    }
}
