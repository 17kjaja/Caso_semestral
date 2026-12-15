package com.reservas.espacios.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "espacios")
public class Espacio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Indica el nombre del espacio")
    @Size(min = 3, message = "El nombre debe tener al menos 3 caracteres")
    private String nombre;

    @NotBlank(message = "Indica el tipo de espacio")
    private String tipo;

    @NotBlank(message = "Indica una descripción")
    private String descripcion;

    @NotBlank(message = "Indica la ubicación")
    private String ubicacion;

    @NotNull(message = "Indica la capacidad máxima")
    @Min(value = 1, message = "La capacidad debe ser mayor a 0")
    @Max(value = 500, message = "La capacidad máxima permitida es 500")
    private Integer capacidadMax;

    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Usa el formato HH:mm, por ejemplo 08:00")
    private String horaApertura;

    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Usa el formato HH:mm, por ejemplo 17:00")
    private String horaCierre;

    @Pattern(regexp = "DISPONIBLE|MANTENIMIENTO|FUERA_DE_SERVICIO", message = "Estado inválido")
    private String estado;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public Integer getCapacidadMax() { return capacidadMax; }
    public void setCapacidadMax(Integer capacidadMax) { this.capacidadMax = capacidadMax; }

    public String getHoraApertura() { return horaApertura; }
    public void setHoraApertura(String horaApertura) { this.horaApertura = horaApertura; }

    public String getHoraCierre() { return horaCierre; }
    public void setHoraCierre(String horaCierre) { this.horaCierre = horaCierre; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

}
