package com.reservas.usuarios.controller;

import com.reservas.usuarios.dto.LoginRequest;
import com.reservas.usuarios.model.Usuario;
import com.reservas.usuarios.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioController(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @GetMapping
    public List<Usuario> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Usuario obtener(@PathVariable Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @PostMapping("/login")
    public Usuario login(@RequestBody LoginRequest req) {
        Usuario u = repo.findByUsuario(req.usuario() == null ? "" : req.usuario().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o clave incorrectos"));
        if (req.clave() == null || !encoder.matches(req.clave(), u.getClave())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o clave incorrectos");
        }
        return u;
    }

    @PostMapping
    public ResponseEntity<Usuario> crear(@Valid @RequestBody Usuario datos) {
        validarClave(datos.getClave());
        if (repo.existsByUsuario(datos.getUsuario().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese nombre de usuario ya existe");
        }
        datos.setId(null);
        datos.setUsuario(datos.getUsuario().trim());
        datos.setClave(encoder.encode(datos.getClave()));
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(datos));
    }

    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable Integer id, @Valid @RequestBody Usuario datos) {
        Usuario actual = obtener(id);
        String nuevoUsuario = datos.getUsuario().trim();
        if (!nuevoUsuario.equals(actual.getUsuario()) && repo.existsByUsuario(nuevoUsuario)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese nombre de usuario ya existe");
        }
        actual.setNombre(datos.getNombre());
        actual.setUsuario(nuevoUsuario);
        actual.setPerfil(datos.getPerfil());
        if (datos.getClave() != null && !datos.getClave().isBlank()) {
            validarClave(datos.getClave());
            actual.setClave(encoder.encode(datos.getClave()));
        }
        return repo.save(actual);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void validarClave(String clave) {
        if (clave == null || clave.length() < 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La clave debe tener al menos 4 caracteres");
        }
    }
}
