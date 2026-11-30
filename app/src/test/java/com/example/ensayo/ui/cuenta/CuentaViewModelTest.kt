package com.example.ensayo.ui.cuenta

import com.example.ensayo.domain.model.Session
import com.example.ensayo.domain.repository.AuthResult
import com.example.ensayo.testing.FakeAuthRepository
import com.example.ensayo.testing.MainDispatcherRule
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
    private lateinit var viewModel: CuentaViewModel

    @Before
    fun setUp() {
        viewModel = CuentaViewModel(auth)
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
}
