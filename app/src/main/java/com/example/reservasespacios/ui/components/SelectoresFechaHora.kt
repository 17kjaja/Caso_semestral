package com.example.reservasespacios.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.reservasespacios.domain.validation.ReservaValidator
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

/**
 * Calendario desplegable. Devuelve la fecha elegida en formato AAAA-MM-DD,
 * el mismo que ya espera ReservaValidator.validarFecha.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorFechaDialog(
    fechaActual: String,
    onFechaSeleccionada: (String) -> Unit,
    onCerrar: () -> Unit
) {
    // DatePicker trabaja en milisegundos UTC a medianoche
    val inicial = runCatching { LocalDate.parse(fechaActual.trim()) }.getOrNull()
        ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
    val state = rememberDatePickerState(initialSelectedDateMillis = inicial)

    DatePickerDialog(
        onDismissRequest = onCerrar,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = {
                    state.selectedDateMillis?.let { ms ->
                        val fecha = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                        onFechaSeleccionada(fecha.toString())
                    }
                    onCerrar()
                }
            ) { Text("Aceptar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    ) {
        DatePicker(state = state)
    }
}

/**
 * Reloj (formato 24 h). Devuelve la hora en formato HH:mm.
 * Si se pasa horaMinimaExclusiva, no deja aceptar una hora igual o anterior a ella.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorHoraDialog(
    titulo: String,
    horaActual: String,
    onHoraSeleccionada: (String) -> Unit,
    onCerrar: () -> Unit,
    horaMinimaExclusiva: String? = null
) {
    val inicial = ReservaValidator.parseHora(horaActual) ?: LocalTime.of(9, 0)
    val state = rememberTimePickerState(
        initialHour = inicial.hour,
        initialMinute = inicial.minute,
        is24Hour = true
    )
    val minima = horaMinimaExclusiva?.let { ReservaValidator.parseHora(it) }
    val seleccion = LocalTime.of(state.hour, state.minute)
    val invalida = minima != null && !seleccion.isAfter(minima)

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(titulo) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                TimePicker(state = state)
                if (invalida) {
                    Text(
                        "La hora de término debe ser posterior al inicio ($horaMinimaExclusiva)",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !invalida,
                onClick = {
                    onHoraSeleccionada(String.format("%02d:%02d", state.hour, state.minute))
                    onCerrar()
                }
            ) { Text("Aceptar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}
