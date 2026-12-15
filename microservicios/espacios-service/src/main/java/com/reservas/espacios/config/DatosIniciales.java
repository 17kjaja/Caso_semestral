package com.reservas.espacios.config;

import com.reservas.espacios.model.Espacio;
import com.reservas.espacios.repository.EspacioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatosIniciales {

    /** Mismos espacios de demo que tenia Room, cargados solo si la tabla esta vacia. */
    @Bean
    public CommandLineRunner cargarEspacios(EspacioRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(espacio("Laboratorio de Computación", "Laboratorio", "Sala con 30 computadores", "Primer piso", 30, "08:00", "17:00"));
            repo.save(espacio("Laboratorio de Ciencias", "Laboratorio", "Sala con mesones y materiales", "Primer piso", 25, "08:00", "17:00"));
            repo.save(espacio("Biblioteca", "Biblioteca", "Sala de lectura y consulta", "Segundo piso", 40, "08:00", "17:00"));
            repo.save(espacio("Sala Sensorial", "Apoyo", "Espacio de apoyo PIE", "Primer piso", 8, "08:00", "16:00"));
            repo.save(espacio("Centro de Innovación CIEMP", "Tecnológico", "Espacio de innovación y robótica", "Segundo piso", 20, "08:00", "17:00"));
            repo.save(espacio("Sala de Reuniones", "Reuniones", "Sala para reuniones y capacitaciones", "Segundo piso", 15, "08:00", "18:00"));
            repo.save(espacio("Huerto Escolar", "Recreativo", "Huerto al aire libre", "Patio trasero", 30, "09:00", "16:00"));
        };
    }

    private Espacio espacio(String nombre, String tipo, String desc, String ubicacion, int cap, String abre, String cierra) {
        Espacio e = new Espacio();
        e.setNombre(nombre);
        e.setTipo(tipo);
        e.setDescripcion(desc);
        e.setUbicacion(ubicacion);
        e.setCapacidadMax(cap);
        e.setHoraApertura(abre);
        e.setHoraCierre(cierra);
        e.setEstado("DISPONIBLE");
        return e;
    }
}
