package com.reservas.espacios.controller;

import com.reservas.espacios.model.Espacio;
import com.reservas.espacios.repository.BloqueoRepository;
import com.reservas.espacios.repository.EspacioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/espacios")
public class EspacioController {

    private final EspacioRepository espacios;
    private final BloqueoRepository bloqueos;

    public EspacioController(EspacioRepository espacios, BloqueoRepository bloqueos) {
        this.espacios = espacios;
        this.bloqueos = bloqueos;
    }

    @GetMapping
    public List<Espacio> listar() {
        return espacios.findAllByOrderByNombreAsc();
    }

    @GetMapping("/{id}")
    public Espacio obtener(@PathVariable Integer id) {
        return espacios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Espacio no encontrado"));
    }

    @PostMapping
    public ResponseEntity<Espacio> crear(@Valid @RequestBody Espacio datos) {
        validarHorario(datos);
        datos.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(espacios.save(datos));
    }

    @PutMapping("/{id}")
    public Espacio actualizar(@PathVariable Integer id, @Valid @RequestBody Espacio datos) {
        Espacio actual = obtener(id);
        validarHorario(datos);
        actual.setNombre(datos.getNombre());
        actual.setTipo(datos.getTipo());
        actual.setDescripcion(datos.getDescripcion());
        actual.setUbicacion(datos.getUbicacion());
        actual.setCapacidadMax(datos.getCapacidadMax());
        actual.setHoraApertura(datos.getHoraApertura());
        actual.setHoraCierre(datos.getHoraCierre());
        actual.setEstado(datos.getEstado());
        return espacios.save(actual);
    }

    /** Al eliminar un espacio se eliminan tambien sus bloqueos (misma base de datos del servicio). */
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!espacios.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Espacio no encontrado");
        }
        bloqueos.deleteByEspacioId(id);
        espacios.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void validarHorario(Espacio e) {
        if (!LocalTime.parse(e.getHoraCierre()).isAfter(LocalTime.parse(e.getHoraApertura()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cierre debe ser posterior a la apertura");
        }
    }
}
