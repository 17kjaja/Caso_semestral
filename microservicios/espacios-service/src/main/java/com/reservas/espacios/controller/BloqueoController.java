package com.reservas.espacios.controller;

import com.reservas.espacios.dto.BloqueoRespuesta;
import com.reservas.espacios.model.Bloqueo;
import com.reservas.espacios.model.Espacio;
import com.reservas.espacios.repository.BloqueoRepository;
import com.reservas.espacios.repository.EspacioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/bloqueos")
public class BloqueoController {

    private final BloqueoRepository bloqueos;
    private final EspacioRepository espacios;

    public BloqueoController(BloqueoRepository bloqueos, EspacioRepository espacios) {
        this.bloqueos = bloqueos;
        this.espacios = espacios;
    }

    @GetMapping
    public List<BloqueoRespuesta> listar() {
        return bloqueos.findAllByOrderByFechaAscHoraInicioAsc().stream()
                .map(this::aRespuesta)
                .toList();
    }

    /** true si ya hay un bloqueo que se cruza con ese horario. */
    @GetMapping("/traslape")
    public boolean traslape(@RequestParam Integer espacioId, @RequestParam String fecha,
                            @RequestParam String inicio, @RequestParam String fin) {
        return bloqueos.contarTraslapes(espacioId, fecha, inicio, fin) > 0;
    }

    @PostMapping
    public ResponseEntity<BloqueoRespuesta> crear(@Valid @RequestBody Bloqueo datos) {
        if (!espacios.existsById(datos.getEspacioId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El espacio no existe");
        }
        if (!LocalTime.parse(datos.getHoraFin()).isAfter(LocalTime.parse(datos.getHoraInicio()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora de término debe ser posterior al inicio");
        }
        if (bloqueos.contarTraslapes(datos.getEspacioId(), datos.getFecha(), datos.getHoraInicio(), datos.getHoraFin()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un bloqueo en ese horario");
        }
        datos.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(aRespuesta(bloqueos.save(datos)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!bloqueos.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bloqueo no encontrado");
        }
        bloqueos.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private BloqueoRespuesta aRespuesta(Bloqueo b) {
        String nombre = espacios.findById(b.getEspacioId()).map(Espacio::getNombre).orElse("(espacio eliminado)");
        return new BloqueoRespuesta(b.getId(), b.getEspacioId(), nombre, b.getFecha(),
                b.getHoraInicio(), b.getHoraFin(), b.getMotivo());
    }
}
