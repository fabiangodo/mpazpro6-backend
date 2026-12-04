package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.Respuesta;
import com.example.mpazpro6backend.model.TipoPregunta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RespuestaRepository
        extends JpaRepository<Respuesta, Integer> {

    List<Respuesta> findByUsuarioId(String usuarioId);

    @Query("""
        SELECT COUNT(DISTINCT r.preguntaId)
        FROM Respuesta r, Pregunta p
        WHERE r.preguntaId = p.id
        AND r.usuarioId = :usuarioId
        AND p.oaCodigo = :oaCodigo
        AND p.tipo = :tipo
        AND p.activa = true
        AND r.numeroIntento = 0
        """)
    long contarPreguntasRespondidas(
        @Param("usuarioId") String usuarioId,
        @Param("oaCodigo") String oaCodigo,
        @Param("tipo") TipoPregunta tipo
    );
}
