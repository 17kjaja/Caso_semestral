package com.example.reservasespacios.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservasespacios.data.local.AppDatabase
import com.example.reservasespacios.data.repository.UsuarioRepository
import com.example.reservasespacios.util.SesionActual
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CuentaUiState(
    val nombre: String = "",
    val usuario: String = "",
    val clave: String = "",
    val confirmarClave: String = "",
    val perfil: String = "DOCENTE",
    val nombreError: String? = null,
    val usuarioError: String? = null,
    val claveError: String? = null,
    val confirmarClaveError: String? = null,
    val mensajeGeneral: String? = null,
    val errorGeneral: String? = null,
    val operacionExitosa: Boolean = false
)

class CuentaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UsuarioRepository(
        AppDatabase.obtener(application).usuarioDao()
    )

    private val _uiState = MutableStateFlow(CuentaUiState())
    val uiState: StateFlow<CuentaUiState> = _uiState.asStateFlow()

    fun cargarPerfilActual() {
        viewModelScope.launch {
            val actual = repository.buscarPorId(SesionActual.usuarioId)
            if (actual != null) {
                _uiState.update {
                    it.copy(
                        nombre = actual.nombre,
                        usuario = actual.usuario,
                        clave = actual.clave,
                        confirmarClave = actual.clave,
                        perfil = actual.perfil,
                        errorGeneral = null,
                        mensajeGeneral = null
                    )
                }
            }
        }
    }

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, nombreError = null, errorGeneral = null) }
    fun onUsuarioChange(v: String) = _uiState.update { it.copy(usuario = v, usuarioError = null, errorGeneral = null) }
    fun onClaveChange(v: String) = _uiState.update { it.copy(clave = v, claveError = null, errorGeneral = null) }
    fun onConfirmarClaveChange(v: String) = _uiState.update { it.copy(confirmarClave = v, confirmarClaveError = null, errorGeneral = null) }
    fun onPerfilChange(v: String) = _uiState.update { it.copy(perfil = v) }

    fun registrarUsuario() {
        val s = _uiState.value
        val errNombre = if (s.nombre.trim().length < 3) "Ingresa tu nombre completo (mín. 3 letras)" else null
        val errUsuario = if (s.usuario.trim().length < 3) "El usuario debe tener al menos 3 caracteres" else null
        val errClave = if (s.clave.length < 4) "La contraseña debe tener al menos 4 caracteres" else null
        val errConf = if (s.clave != s.confirmarClave) "Las contraseñas no coinciden" else null

        if (errNombre != null || errUsuario != null || errClave != null || errConf != null) {
            _uiState.update {
                it.copy(
                    nombreError = errNombre,
                    usuarioError = errUsuario,
                    claveError = errClave,
                    confirmarClaveError = errConf
                )
            }
            return
        }

        viewModelScope.launch {
            val existente = repository.buscarPorUsuario(s.usuario.trim())
            if (existente != null) {
                _uiState.update { it.copy(usuarioError = "Ese nombre de usuario ya está registrado") }
                return@launch
            }
            repository.registrar(s.nombre, s.usuario, s.clave, s.perfil)
            _uiState.update {
                it.copy(
                    operacionExitosa = true,
                    mensajeGeneral = "Cuenta creada correctamente. Ya puedes iniciar sesión."
                )
            }
        }
    }

    fun recuperarClave() {
        val s = _uiState.value
        val errUsuario = if (s.usuario.trim().isEmpty()) "Ingresa tu nombre de usuario" else null
        val errClave = if (s.clave.length < 4) "La nueva clave debe tener al menos 4 caracteres" else null
        val errConf = if (s.clave != s.confirmarClave) "Las contraseñas no coinciden" else null

        if (errUsuario != null || errClave != null || errConf != null) {
            _uiState.update {
                it.copy(usuarioError = errUsuario, claveError = errClave, confirmarClaveError = errConf)
            }
            return
        }

        viewModelScope.launch {
            val ok = repository.recuperarClave(s.usuario, s.clave)
            if (!ok) {
                _uiState.update { it.copy(errorGeneral = "No existe ninguna cuenta con ese usuario") }
            } else {
                _uiState.update {
                    it.copy(
                        operacionExitosa = true,
                        mensajeGeneral = "Contraseña actualizada correctamente"
                    )
                }
            }
        }
    }

    fun guardarPerfil() {
        val s = _uiState.value
        val errNombre = if (s.nombre.trim().length < 3) "El nombre debe tener al menos 3 caracteres" else null
        val errClave = if (s.clave.length < 4) "La clave debe tener al menos 4 caracteres" else null
        val errConf = if (s.clave != s.confirmarClave) "Las contraseñas no coinciden" else null

        if (errNombre != null || errClave != null || errConf != null) {
            _uiState.update {
                it.copy(nombreError = errNombre, claveError = errClave, confirmarClaveError = errConf)
            }
            return
        }

        viewModelScope.launch {
            val ok = repository.actualizarPerfil(SesionActual.usuarioId, s.nombre, s.clave)
            if (ok) {
                SesionActual.nombre = s.nombre.trim()
                _uiState.update {
                    it.copy(
                        operacionExitosa = true,
                        mensajeGeneral = "Perfil actualizado correctamente"
                    )
                }
            } else {
                _uiState.update { it.copy(errorGeneral = "No se pudo actualizar el perfil") }
            }
        }
    }
}