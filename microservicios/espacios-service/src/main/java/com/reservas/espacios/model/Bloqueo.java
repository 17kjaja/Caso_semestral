package com.reservas.espacios.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "bloqueos")
public class Bloqueo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "Selecciona un espacio")
    private Integer espacioId;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Usa el formato AAAA-MM-DD")
    private String fecha;

    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Usa el formato HH:mm, por ejemplo 09:30")
    private String horaInicio;

    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Usa el formato HH:mm, por ejemplo 10:30")
    private String horaFin;

    @NotBlank(message = "Indica el motivo del bloqueo")
    @Size(min = 5, message = "El motivo debe tener al menos 5 caracteres")
    private String motivo;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getEspacioId() { return espacioId; }
    public void setEspacioId(Integer espacioId) { this.espacioId = espacioId; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }

    public String getHoraFin() { return horaFin; }
    public void setHoraFin(String horaFin) { this.horaFin = horaFin; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

}
