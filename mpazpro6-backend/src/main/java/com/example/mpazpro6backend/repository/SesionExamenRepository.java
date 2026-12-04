package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.SesionExamen;
import com.example.mpazpro6backend.model.EstadoSesionExamen;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;
import java.util.Optional;

public interface SesionExamenRepository
        extends JpaRepository<SesionExamen, UUID> {

    Optional<SesionExamen>
        findByUsuarioIdAndOaCodigoAndEstado(
            String usuarioId,
            String oaCodigo,
            EstadoSesionExamen estado
        );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s FROM SesionExamen s
        WHERE s.id = :id
        AND s.usuarioId = :usuarioId
        """)
    Optional<SesionExamen> buscarParaFinalizar(
        @Param("id") UUID id,
        @Param("usuarioId") String usuarioId
    );
}
