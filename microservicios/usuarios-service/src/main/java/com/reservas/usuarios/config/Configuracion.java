package com.reservas.usuarios.config;

import com.reservas.usuarios.model.Usuario;
import com.reservas.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class Configuracion {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Carga los mismos usuarios de demo que tenia Room (clave 1234) si la tabla esta vacia. */
    @Bean
    public CommandLineRunner datosIniciales(UsuarioRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(crear("Inspector Demo", "inspector", encoder.encode("1234"), "ADMIN"));
            repo.save(crear("Docente Demo 1", "docente1", encoder.encode("1234"), "SOLICITANTE"));
            repo.save(crear("UTP Demo", "utp1", encoder.encode("1234"), "SOLICITANTE"));
        };
    }

    private Usuario crear(String nombre, String usuario, String claveHash, String perfil) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setUsuario(usuario);
        u.setClave(claveHash);
        u.setPerfil(perfil);
        return u;
    }
}
