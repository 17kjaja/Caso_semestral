package com.reservas.espacios.dto;

/** Bloqueo + nombre del espacio (equivale al BloqueoConDetalle de la app). */
public record BloqueoRespuesta(
        Integer id,
        Integer espacioId,
        String espacioNombre,
        String fecha,
        String horaInicio,
        String horaFin,
        String motivo
) {
}
