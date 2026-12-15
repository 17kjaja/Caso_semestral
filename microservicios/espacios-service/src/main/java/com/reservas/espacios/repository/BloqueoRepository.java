package com.reservas.espacios.repository;

import com.reservas.espacios.model.Bloqueo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BloqueoRepository extends JpaRepository<Bloqueo, Integer> {

    List<Bloqueo> findAllByOrderByFechaAscHoraInicioAsc();

    void deleteByEspacioId(Integer espacioId);

    @Query("""
            select count(b) from Bloqueo b
            where b.espacioId = :espacioId and b.fecha = :fecha
              and b.horaFin > :inicio and b.horaInicio < :fin
            """)
    long contarTraslapes(@Param("espacioId") Integer espacioId,
                         @Param("fecha") String fecha,
                         @Param("inicio") String inicio,
                         @Param("fin") String fin);
}
