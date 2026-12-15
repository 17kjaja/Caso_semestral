package com.reservas.reservas.controller;

import com.reservas.reservas.model.Notificacion;
import com.reservas.reservas.repository.NotificacionRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionRepository repo;

    public NotificacionController(NotificacionRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Notificacion> porUsuario(@PathVariable Integer usuarioId) {
        return repo.findByUsuarioIdOrderByIdDesc(usuarioId);
    }

    @GetMapping("/usuario/{usuarioId}/no-leidas")
    public long contarNoLeidas(@PathVariable Integer usuarioId) {
        return repo.countByUsuarioIdAndLeidaFalse(usuarioId);
    }

    @PostMapping
    public ResponseEntity<Notificacion> crear(@Valid @RequestBody Notificacion datos) {
        datos.setId(null);
        datos.setLeida(false);
        if (datos.getFecha() == null || datos.getFecha().isBlank()) datos.setFecha(LocalDate.now().toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(datos));
    }

    @PutMapping("/usuario/{usuarioId}/leidas")
    @Transactional
    public ResponseEntity<Void> marcarTodasLeidas(@PathVariable Integer usuarioId) {
        repo.marcarTodasLeidas(usuarioId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificación no encontrada");
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
