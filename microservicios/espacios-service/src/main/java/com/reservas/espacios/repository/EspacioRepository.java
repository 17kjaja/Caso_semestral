package com.reservas.espacios.repository;

import com.reservas.espacios.model.Espacio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EspacioRepository extends JpaRepository<Espacio, Integer> {

    List<Espacio> findAllByOrderByNombreAsc();
}
