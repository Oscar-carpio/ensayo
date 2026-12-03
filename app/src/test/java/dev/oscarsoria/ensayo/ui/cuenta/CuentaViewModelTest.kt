package dev.oscarsoria.ensayo.ui.cuenta

import dev.oscarsoria.ensayo.domain.model.Session
import dev.oscarsoria.ensayo.domain.model.ThemeMode
import dev.oscarsoria.ensayo.domain.repository.AuthResult
import dev.oscarsoria.ensayo.domain.repository.SyncResult
import dev.oscarsoria.ensayo.testing.FakeAuthRepository
import dev.oscarsoria.ensayo.testing.FakePreferencesRepository
import dev.oscarsoria.ensayo.testing.FakeSyncRepository
import dev.oscarsoria.ensayo.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CuentaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val auth = FakeAuthRepository()
    private val sync = FakeSyncRepository()
    private val preferences = FakePreferencesRepository()
    private lateinit var viewModel: CuentaViewModel

    @Before
    fun setUp() {
        viewModel = CuentaViewModel(auth, sync, preferences)
    }

    private fun TestScope.startCollecting() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }

    private fun fillForm(password: String = "supersecreta") {
        viewModel.onEmailChange("carpio@example.com")
        viewModel.onPasswordChange(password)
    }

    @Test
    fun `entrar con exito muestra la sesion y limpia el formulario`() = runTest {
        startCollecting()
        fillForm()

        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals(Session("carpio@example.com"), state.session)
        assertEquals("", state.password)
        assertFalse(state.isLoading)
    }

    @Test
    fun `si el servidor falla se muestra el mensaje y no hay sesion`() = runTest {
        startCollecting()
        auth.nextResult = AuthResult.Failure("Email o contraseña incorrectos")
        fillForm()

        viewModel.login()

        val state = viewModel.uiState.value
        assertNull(state.session)
        assertEquals("Email o contraseña incorrectos", state.error)
        assertFalse(state.isLoading)
    }

    @Test
    fun `con contrasena corta ni siquiera se llama al servidor`() = runTest {
        startCollecting()
        fillForm(password = "corta")

        viewModel.register()

        assertEquals(0, auth.calls)
        assertFalse(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun `cerrar sesion vuelve a mostrar el formulario`() = runTest {
        startCollecting()
        fillForm()
        viewModel.login()

        viewModel.logout()

        assertNull(viewModel.uiState.value.session)
    }

    @Test
    fun `al entrar se sincroniza automaticamente`() = runTest {
        startCollecting()
        fillForm()

        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals(1, sync.calls)
        assertEquals(1_000L, state.lastSync)
        assertEquals("Sincronizado: 2 subidos, 3 recibidos", state.syncMessage)
        assertFalse(state.isSyncing)
    }

    @Test
    fun `si la sincronizacion falla se muestra el motivo`() = runTest {
        startCollecting()
        sync.nextResult = SyncResult.Failure("Sin conexión con el servidor")

        viewModel.syncNow()

        assertEquals("Sin conexión con el servidor", viewModel.uiState.value.syncMessage)
        assertNull(viewModel.uiState.value.lastSync)
    }

    @Test
    fun `el tema empieza en Sistema`() = runTest {
        startCollecting()
        assertEquals(ThemeMode.SYSTEM, viewModel.uiState.value.themeMode)
    }

    @Test
    fun `elegir Oscuro lo guarda y se refleja en la pantalla`() = runTest {
        startCollecting()

        viewModel.onThemeModeChange(ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
    }
}
