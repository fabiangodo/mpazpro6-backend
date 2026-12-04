package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PreguntaRepository
        extends JpaRepository<Pregunta, Integer> {

    List<Pregunta> findByOaCodigo(String oaCodigo);

    List<Pregunta> findByOaCodigoAndTipo(
        String oaCodigo, TipoPregunta tipo
    );

    List<Pregunta> findByOaCodigoAndTipoAndActivaTrueOrderByDificultadAscIdAsc(
        String oaCodigo, TipoPregunta tipo
    );
}
