package dev.oscarsoria.ensayo.ui.cuenta

import dev.oscarsoria.ensayo.domain.model.Avatar
import dev.oscarsoria.ensayo.domain.model.Instrument
import dev.oscarsoria.ensayo.domain.model.Profile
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

    @Test
    fun `crear cuenta manda el nombre y los instrumentos`() = runTest {
        startCollecting()
        fillForm()
        viewModel.onDisplayNameChange("Ana López")
        viewModel.onInstrumentToggle(Instrument.VOZ)
        viewModel.onInstrumentToggle(Instrument.GUITARRA)

        viewModel.register()

        assertEquals(
            Profile("Ana López", setOf(Instrument.VOZ, Instrument.GUITARRA)),
            auth.lastRegisterProfile
        )
        // Tras entrar, el perfil sigue en pantalla (no se borra con el formulario)
        assertEquals("Ana López", viewModel.uiState.value.displayName)
    }

    @Test
    fun `al entrar se carga el perfil del servidor`() = runTest {
        startCollecting()
        auth.storedProfile = Profile("Carpio", setOf(Instrument.GUITARRA))
        fillForm()

        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals("Carpio", state.displayName)
        assertEquals(setOf(Instrument.GUITARRA), state.instruments)
    }

    @Test
    fun `marcar dos veces un instrumento lo desmarca`() = runTest {
        startCollecting()

        viewModel.onInstrumentToggle(Instrument.BAJO)
        viewModel.onInstrumentToggle(Instrument.BAJO)

        assertEquals(emptySet<Instrument>(), viewModel.uiState.value.instruments)
    }

    @Test
    fun `guardar perfil`() = runTest {
        startCollecting()
        fillForm()
        viewModel.login()
        viewModel.onDisplayNameChange("  Carpio Soria ")
        viewModel.onInstrumentToggle(Instrument.TECLADO)

        viewModel.saveProfile()

        assertEquals("Perfil guardado", viewModel.uiState.value.profileMessage)
        assertEquals("Carpio Soria", auth.storedProfile.displayName)
        assertEquals(setOf(Instrument.TECLADO), auth.storedProfile.instruments)
    }

    @Test
    fun `con nombre de una letra no se puede guardar el perfil`() = runTest {
        startCollecting()
        viewModel.onDisplayNameChange("A")

        assertFalse(viewModel.uiState.value.canSaveProfile)
    }

    @Test
    fun `si guardar el perfil falla se ve el motivo`() = runTest {
        startCollecting()
        fillForm()
        viewModel.login()
        auth.saveProfileError = "Sin conexión con el servidor. Inténtalo de nuevo."

        viewModel.saveProfile()

        assertEquals(
            "Sin conexión con el servidor. Inténtalo de nuevo.",
            viewModel.uiState.value.profileMessage
        )
        assertFalse(viewModel.uiState.value.isSavingProfile)
    }

    // ---------- Guía 25: avatar, bio y ciudad ----------

    @Test
    fun `al entrar se cargan avatar, bio y ciudad`() = runTest {
        startCollecting()
        auth.storedProfile = Profile(
            "Carpio",
            setOf(Instrument.BAJO),
            avatar = Avatar.RAYO,
            bio = "Bajista",
            city = "Madrid"
        )
        fillForm()

        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals(Avatar.RAYO, state.avatar)
        assertEquals("Bajista", state.bio)
        assertEquals("Madrid", state.city)
    }

    @Test
    fun `elegir avatar y guardar lo manda al servidor con bio y ciudad sin espacios`() = runTest {
        startCollecting()
        fillForm()
        viewModel.login()
        viewModel.onAvatarSelect(Avatar.MICRO)
        viewModel.onBioChange("  Canto en el coro  ")
        viewModel.onCityChange(" Sevilla ")

        viewModel.saveProfile()

        assertEquals(Avatar.MICRO, auth.storedProfile.avatar)
        assertEquals("Canto en el coro", auth.storedProfile.bio)
        assertEquals("Sevilla", auth.storedProfile.city)
        assertEquals("Perfil guardado", viewModel.uiState.value.profileMessage)
    }

    @Test
    fun `volver a las iniciales quita el avatar`() = runTest {
        startCollecting()
        auth.storedProfile = Profile("Carpio", emptySet(), avatar = Avatar.LUNA)
        fillForm()
        viewModel.login()

        viewModel.onAvatarSelect(null)
        viewModel.saveProfile()

        assertNull(auth.storedProfile.avatar)
    }

    @Test
    fun `la bio se corta en 160 letras y el contador baja`() = runTest {
        startCollecting()

        viewModel.onBioChange("a".repeat(200))

        val state = viewModel.uiState.value
        assertEquals(Profile.MAX_BIO, state.bio.length)
        assertEquals(0, state.bioRemaining)
    }
}
