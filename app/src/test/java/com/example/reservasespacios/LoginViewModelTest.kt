package com.example.reservasespacios

import android.app.Application
import com.example.reservasespacios.data.local.AppDatabase
import com.example.reservasespacios.data.local.UsuarioDao
import com.example.reservasespacios.data.local.UsuarioEntity
import com.example.reservasespacios.util.SesionActual
import com.example.reservasespacios.viewmodel.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias de LoginViewModel (MockK + coroutines-test).
 *
 * LoginViewModel crea su UsuarioRepository internamente con
 * AppDatabase.obtener(application).usuarioDao(), así que no se puede inyectar
 * el DAO por constructor. Para no tocar el código de producción se intercepta
 * AppDatabase.obtener con mockkObject(AppDatabase.Companion) y se entrega una
 * base falsa cuyo usuarioDao() devuelve un DAO mockeado.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var dispatcher: TestDispatcher
    private lateinit var dao: UsuarioDao
    private lateinit var viewModel: LoginViewModel

    private val admin = UsuarioEntity(1, "Administrador", "admin", "1234", "ADMIN")

    @Before
    fun setUp() {
        // viewModelScope usa Dispatchers.Main: se reemplaza por uno de pruebas
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)

        dao = mockk()
        val db = mockk<AppDatabase>()
        every { db.usuarioDao() } returns dao

        mockkObject(AppDatabase.Companion)
        every { AppDatabase.obtener(any()) } returns db

        SesionActual.limpiar()
        viewModel = LoginViewModel(mockk<Application>(relaxed = true))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
        SesionActual.limpiar()
    }

    @Test
    fun estadoInicial_estaVacio() {
        val estado = viewModel.uiState.value

        assertEquals("", estado.usuario)
        assertEquals("", estado.clave)
        assertNull(estado.usuarioError)
        assertNull(estado.claveError)
        assertNull(estado.errorGeneral)
        assertFalse(estado.cargando)
        assertNull(estado.perfilLogueado)
    }

    @Test
    fun camposVacios_muestranErroresYNoConsultanElDao() = runTest(dispatcher) {
        viewModel.iniciarSesion()
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertEquals("Ingresa tu usuario", estado.usuarioError)
        assertEquals("Ingresa tu clave", estado.claveError)
        assertFalse(estado.cargando)
        assertNull(estado.perfilLogueado)
        coVerify(exactly = 0) { dao.iniciarSesion(any(), any()) }
    }

    @Test
    fun claveCorta_soloMarcaErrorEnLaClave() = runTest(dispatcher) {
        viewModel.onUsuarioChange("admin")
        viewModel.onClaveChange("123")

        viewModel.iniciarSesion()
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertNull(estado.usuarioError)
        assertEquals("La clave debe tener al menos 4 caracteres", estado.claveError)
        coVerify(exactly = 0) { dao.iniciarSesion(any(), any()) }
    }

    @Test
    fun cambiarCampos_limpiaErroresPrevios() = runTest(dispatcher) {
        viewModel.iniciarSesion() // deja errores de usuario y clave
        advanceUntilIdle()
        assertEquals("Ingresa tu usuario", viewModel.uiState.value.usuarioError)

        viewModel.onUsuarioChange("admin")
        assertEquals("admin", viewModel.uiState.value.usuario)
        assertNull(viewModel.uiState.value.usuarioError)
        assertEquals("Ingresa tu clave", viewModel.uiState.value.claveError) // la clave aún no cambia

        viewModel.onClaveChange("1234")
        assertEquals("1234", viewModel.uiState.value.clave)
        assertNull(viewModel.uiState.value.claveError)
    }

    @Test
    fun credencialesIncorrectas_muestranErrorGeneralYNoGuardanSesion() = runTest(dispatcher) {
        coEvery { dao.iniciarSesion("docente", "9999") } returns null
        viewModel.onUsuarioChange("docente")
        viewModel.onClaveChange("9999")

        viewModel.iniciarSesion()
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertEquals("Usuario o clave incorrectos", estado.errorGeneral)
        assertFalse(estado.cargando)
        assertNull(estado.perfilLogueado)
        assertEquals(0, SesionActual.usuarioId)
        assertEquals("", SesionActual.perfil)
    }

    @Test
    fun loginExitoso_guardaSesionYPublicaElPerfil() = runTest(dispatcher) {
        coEvery { dao.iniciarSesion("admin", "1234") } returns admin
        viewModel.onUsuarioChange(" admin ") // se recorta antes de consultar
        viewModel.onClaveChange("1234")

        viewModel.iniciarSesion()
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertEquals("ADMIN", estado.perfilLogueado)
        assertFalse(estado.cargando)
        assertNull(estado.errorGeneral)

        assertEquals(1, SesionActual.usuarioId)
        assertEquals("Administrador", SesionActual.nombre)
        assertEquals("admin", SesionActual.usuario)
        assertEquals("ADMIN", SesionActual.perfil)
        assertTrue(SesionActual.esAdmin())

        coVerify(exactly = 1) { dao.iniciarSesion("admin", "1234") }
    }

    @Test
    fun mientrasConsultaElDao_cargandoEsTrue() = runTest(dispatcher) {
        coEvery { dao.iniciarSesion("admin", "1234") } coAnswers {
            delay(1_000)
            admin
        }
        viewModel.onUsuarioChange("admin")
        viewModel.onClaveChange("1234")

        viewModel.iniciarSesion()
        runCurrent() // arranca la corrutina y queda suspendida en el delay
        assertTrue(viewModel.uiState.value.cargando)
        assertNull(viewModel.uiState.value.perfilLogueado)

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.cargando)
        assertEquals("ADMIN", viewModel.uiState.value.perfilLogueado)
    }

    @Test
    fun consumirLogin_limpiaElPerfilLogueado() = runTest(dispatcher) {
        coEvery { dao.iniciarSesion("admin", "1234") } returns admin
        viewModel.onUsuarioChange("admin")
        viewModel.onClaveChange("1234")
        viewModel.iniciarSesion()
        advanceUntilIdle()
        assertEquals("ADMIN", viewModel.uiState.value.perfilLogueado)

        viewModel.consumirLogin()

        assertNull(viewModel.uiState.value.perfilLogueado)
    }
}
