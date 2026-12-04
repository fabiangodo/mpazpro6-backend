package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface SolicitudRepository
        extends JpaRepository<Solicitud, Integer> {

    List<Solicitud> findAllByOrderByFechaCreacionDesc();

    List<Solicitud> findByDocenteIdOrderByFechaCreacionDesc(
        String docenteId
    );

    List<Solicitud> findByEstadoOrderByFechaCreacionDesc(
        EstadoSolicitud estado
    );

    List<Solicitud> findByOaCodigo(String oaCodigo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Solicitud s WHERE s.id = :id")
    Optional<Solicitud> buscarParaResolver(
        @Param("id") Integer id
    );
}
