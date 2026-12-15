package com.example.reservasespacios.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservasespacios.data.local.AppDatabase
import com.example.reservasespacios.data.local.NotificacionEntity
import com.example.reservasespacios.data.local.ReservaConDetalle
import com.example.reservasespacios.data.repository.NotificacionRepository
import com.example.reservasespacios.data.repository.ReservaRepository
import com.example.reservasespacios.domain.validation.ReservaValidator
import com.example.reservasespacios.util.NotificacionHelper
import com.example.reservasespacios.util.SesionActual
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class AdminUiState(
    val reservaAAprobar: ReservaConDetalle? = null,
    val reservaARechazar: ReservaConDetalle? = null,
    val justificacion: String = "",
    val justificacionError: String? = null
)

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.obtener(application)
    private val repository = ReservaRepository(db.reservaDao())
    private val notificacionRepository = NotificacionRepository(db.notificacionDao())

    val pendientes: StateFlow<List<ReservaConDetalle>> = repository.pendientes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun pedirAprobar(reserva: ReservaConDetalle) {
        _uiState.update { it.copy(reservaAAprobar = reserva) }
    }

    fun pedirRechazar(reserva: ReservaConDetalle) {
        _uiState.update { it.copy(reservaARechazar = reserva, justificacion = "", justificacionError = null) }
    }

    fun descartar() {
        _uiState.update { AdminUiState() }
    }

    fun onJustificacionChange(valor: String) {
        _uiState.update { it.copy(justificacion = valor, justificacionError = null) }
    }

    fun confirmarAprobar() {
        val reserva = _uiState.value.reservaAAprobar ?: return
        val adminId = SesionActual.usuarioId
        val hoy = LocalDate.now().toString()
        val mensaje = "${reserva.espacioNombre} el ${reserva.reserva.fecha} " +
                "de ${reserva.reserva.horaInicio} a ${reserva.reserva.horaFin}"

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.resolver(
                    id = reserva.reserva.id,
                    estado = "ACEPTADA",
                    justificacion = "",
                    adminId = adminId,
                    fecha = hoy
                )
                notificacionRepository.crear(
                    NotificacionEntity(
                        usuarioId = reserva.reserva.usuarioId,
                        titulo = "Solicitud aprobada",
                        mensaje = mensaje,
                        fecha = hoy
                    )
                )
            }
            NotificacionHelper.mostrar(getApplication(), "Solicitud aprobada", mensaje)
            _uiState.update { AdminUiState() }
        }
    }

    fun confirmarRechazar() {
        val estado = _uiState.value
        val reserva = estado.reservaARechazar ?: return

        val resultado = ReservaValidator.validarJustificacion(estado.justificacion)
        if (!resultado.ok) {
            _uiState.update { it.copy(justificacionError = resultado.error) }
            return
        }

        val justificacionLimpia = estado.justificacion.trim()
        val adminId = SesionActual.usuarioId
        val hoy = LocalDate.now().toString()
        val mensaje = "${reserva.espacioNombre} el ${reserva.reserva.fecha}. " +
                "Motivo: $justificacionLimpia"

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.resolver(
                    id = reserva.reserva.id,
                    estado = "RECHAZADA",
                    justificacion = justificacionLimpia,
                    adminId = adminId,
                    fecha = hoy
                )
                notificacionRepository.crear(
                    NotificacionEntity(
                        usuarioId = reserva.reserva.usuarioId,
                        titulo = "Solicitud rechazada",
                        mensaje = mensaje,
                        fecha = hoy
                    )
                )
            }
            NotificacionHelper.mostrar(getApplication(), "Solicitud rechazada", mensaje)
            _uiState.update { AdminUiState() }
        }
    }
}