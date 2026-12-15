package com.reservas.reservas.repository;

import com.reservas.reservas.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {

    List<Notificacion> findByUsuarioIdOrderByIdDesc(Integer usuarioId);

    long countByUsuarioIdAndLeidaFalse(Integer usuarioId);

    @Modifying
    @Query("update Notificacion n set n.leida = true where n.usuarioId = :usuarioId")
    void marcarTodasLeidas(@Param("usuarioId") Integer usuarioId);
}
