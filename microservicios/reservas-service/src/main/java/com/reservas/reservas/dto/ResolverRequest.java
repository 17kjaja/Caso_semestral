package com.reservas.reservas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** estado = ACEPTADA o RECHAZADA. La justificacion es obligatoria al rechazar. */
public record ResolverRequest(
        @NotBlank(message = "Indica el estado") String estado,
        String justificacion,
        @NotNull(message = "Falta el administrador") Integer adminId
) {
}
