package com.reservas.reservas.repository;

import com.reservas.reservas.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    List<Reserva> findAllByOrderByFechaAscHoraInicioAsc();

    List<Reserva> findByEstadoOrderByFechaAscHoraInicioAsc(String estado);

    List<Reserva> findByUsuarioIdOrderByFechaDescHoraInicioDesc(Integer usuarioId);

    /** Cuenta reservas PENDIENTE/ACEPTADA que se cruzan con el horario (excluye la propia al editar). */
    @Query("""
            select count(r) from Reserva r
            where r.espacioId = :espacioId and r.fecha = :fecha
              and r.estado in ('PENDIENTE', 'ACEPTADA')
              and r.horaFin > :inicio and r.horaInicio < :fin
              and r.id <> :excluirId
            """)
    long contarTraslapes(@Param("espacioId") Integer espacioId,
                         @Param("fecha") String fecha,
                         @Param("inicio") String inicio,
                         @Param("fin") String fin,
                         @Param("excluirId") Integer excluirId);
}
