package com.reservas.reservas.controller;

import com.reservas.reservas.dto.ResolverRequest;
import com.reservas.reservas.model.Notificacion;
import com.reservas.reservas.model.Reserva;
import com.reservas.reservas.repository.NotificacionRepository;
import com.reservas.reservas.repository.ReservaRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaRepository reservas;
    private final NotificacionRepository notificaciones;

    public ReservaController(ReservaRepository reservas, NotificacionRepository notificaciones) {
        this.reservas = reservas;
        this.notificaciones = notificaciones;
    }

    /** GET /api/reservas  o  GET /api/reservas?estado=PENDIENTE */
    @GetMapping
    public List<Reserva> listar(@RequestParam(required = false) String estado) {
        if (estado == null || estado.isBlank()) return reservas.findAllByOrderByFechaAscHoraInicioAsc();
        return reservas.findByEstadoOrderByFechaAscHoraInicioAsc(estado);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Reserva> porUsuario(@PathVariable Integer usuarioId) {
        return reservas.findByUsuarioIdOrderByFechaDescHoraInicioDesc(usuarioId);
    }

    @GetMapping("/traslape")
    public boolean traslape(@RequestParam Integer espacioId, @RequestParam String fecha,
                            @RequestParam String inicio, @RequestParam String fin) {
        return reservas.contarTraslapes(espacioId, fecha, inicio, fin, -1) > 0;
    }

    @GetMapping("/{id}")
    public Reserva obtener(@PathVariable Integer id) {
        return reservas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }

    @PostMapping
    public ResponseEntity<Reserva> crear(@Valid @RequestBody Reserva datos) {
        validarFechaYHoras(datos);
        validarSinTraslape(datos, -1);
        datos.setId(null);
        datos.setEstado("PENDIENTE");
        datos.setJustificacion("");
        datos.setAdminId(null);
        datos.setFechaResolucion(null);
        datos.setFechaCreacion(LocalDate.now().toString());
        if (datos.getObservaciones() == null) datos.setObservaciones("");
        return ResponseEntity.status(HttpStatus.CREATED).body(reservas.save(datos));
    }

    /** Solo se puede editar una solicitud PENDIENTE. */
    @PutMapping("/{id}")
    public Reserva actualizar(@PathVariable Integer id, @Valid @RequestBody Reserva datos) {
        Reserva actual = obtener(id);
        if (!"PENDIENTE".equals(actual.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se pueden editar solicitudes pendientes");
        }
        validarFechaYHoras(datos);
        validarSinTraslape(datos, id);
        actual.setFecha(datos.getFecha());
        actual.setHoraInicio(datos.getHoraInicio());
        actual.setHoraFin(datos.getHoraFin());
        actual.setActividad(datos.getActividad());
        actual.setCursoGrupo(datos.getCursoGrupo());
        actual.setAsistentes(datos.getAsistentes());
        actual.setObservaciones(datos.getObservaciones() == null ? "" : datos.getObservaciones());
        return reservas.save(actual);
    }

    /** El admin acepta o rechaza. Genera la notificacion para el solicitante en la misma transaccion. */
    @PutMapping("/{id}/resolver")
    @Transactional
    public Reserva resolver(@PathVariable Integer id, @Valid @RequestBody ResolverRequest req) {
        Reserva r = obtener(id);
        if (!"PENDIENTE".equals(r.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La solicitud ya fue resuelta");
        }
        boolean aceptada = "ACEPTADA".equals(req.estado());
        boolean rechazada = "RECHAZADA".equals(req.estado());
        if (!aceptada && !rechazada) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado debe ser ACEPTADA o RECHAZADA");
        }
        String justificacion = req.justificacion() == null ? "" : req.justificacion().trim();
        if (rechazada && justificacion.length() < 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La justificación debe tener al menos 5 caracteres");
        }

        String hoy = LocalDate.now().toString();
        r.setEstado(req.estado());
        r.setJustificacion(aceptada ? "" : justificacion);
        r.setAdminId(req.adminId());
        r.setFechaResolucion(hoy);
        Reserva guardada = reservas.save(r);

        Notificacion n = new Notificacion();
        n.setUsuarioId(r.getUsuarioId());
        n.setFecha(hoy);
        n.setLeida(false);
        if (aceptada) {
            n.setTitulo("Solicitud aprobada");
            n.setMensaje(r.getEspacioNombre() + " el " + r.getFecha() + " de " + r.getHoraInicio() + " a " + r.getHoraFin());
        } else {
            n.setTitulo("Solicitud rechazada");
            n.setMensaje(r.getEspacioNombre() + " el " + r.getFecha() + ". Motivo: " + justificacion);
        }
        notificaciones.save(n);
        return guardada;
    }

    @PutMapping("/{id}/cancelar")
    public Reserva cancelar(@PathVariable Integer id) {
        Reserva r = obtener(id);
        if (!"PENDIENTE".equals(r.getEstado()) && !"ACEPTADA".equals(r.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se pueden cancelar solicitudes pendientes o aceptadas");
        }
        r.setEstado("CANCELADA");
        return reservas.save(r);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!reservas.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada");
        }
        reservas.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ---------------- reglas de negocio ----------------

    private void validarFechaYHoras(Reserva r) {
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(r.getFecha());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fecha inválida");
        }
        if (fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo se puede reservar de lunes a viernes");
        }
        if (!LocalTime.parse(r.getHoraFin()).isAfter(LocalTime.parse(r.getHoraInicio()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora de término debe ser posterior al inicio");
        }
    }

    private void validarSinTraslape(Reserva r, Integer excluirId) {
        if (reservas.contarTraslapes(r.getEspacioId(), r.getFecha(), r.getHoraInicio(), r.getHoraFin(), excluirId) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una reserva para ese espacio en ese horario");
        }
    }
}
