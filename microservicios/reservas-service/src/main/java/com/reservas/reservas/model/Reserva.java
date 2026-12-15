package com.reservas.reservas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "Selecciona un espacio")
    private Integer espacioId;

    @NotNull(message = "Falta el usuario solicitante")
    private Integer usuarioId;

    @NotBlank(message = "Falta el nombre del espacio")
    private String espacioNombre;

    @NotBlank(message = "Falta el nombre del solicitante")
    private String solicitanteNombre;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Usa el formato AAAA-MM-DD")
    private String fecha;

    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Usa el formato HH:mm, por ejemplo 09:30")
    private String horaInicio;

    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Usa el formato HH:mm, por ejemplo 10:30")
    private String horaFin;

    @NotBlank(message = "Indica la actividad")
    @Size(min = 3, message = "Describe la actividad con más detalle")
    private String actividad;

    @NotBlank(message = "Indica el curso o grupo")
    private String cursoGrupo;

    @NotNull(message = "Indica la cantidad de asistentes")
    @Min(value = 1, message = "Debe haber al menos 1 asistente")
    private Integer asistentes;

    private String observaciones;

    private String fechaCreacion;

    private String estado;

    private String justificacion;

    private Integer adminId;

    private String fechaResolucion;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getEspacioId() { return espacioId; }
    public void setEspacioId(Integer espacioId) { this.espacioId = espacioId; }

    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

    public String getEspacioNombre() { return espacioNombre; }
    public void setEspacioNombre(String espacioNombre) { this.espacioNombre = espacioNombre; }

    public String getSolicitanteNombre() { return solicitanteNombre; }
    public void setSolicitanteNombre(String solicitanteNombre) { this.solicitanteNombre = solicitanteNombre; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }

    public String getHoraFin() { return horaFin; }
    public void setHoraFin(String horaFin) { this.horaFin = horaFin; }

    public String getActividad() { return actividad; }
    public void setActividad(String actividad) { this.actividad = actividad; }

    public String getCursoGrupo() { return cursoGrupo; }
    public void setCursoGrupo(String cursoGrupo) { this.cursoGrupo = cursoGrupo; }

    public Integer getAsistentes() { return asistentes; }
    public void setAsistentes(Integer asistentes) { this.asistentes = asistentes; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getJustificacion() { return justificacion; }
    public void setJustificacion(String justificacion) { this.justificacion = justificacion; }

    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }

    public String getFechaResolucion() { return fechaResolucion; }
    public void setFechaResolucion(String fechaResolucion) { this.fechaResolucion = fechaResolucion; }

}
