package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.Asignacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AsignacionRepository
        extends JpaRepository<Asignacion, Integer> {

    List<Asignacion> findByCurso(String curso);

    boolean existsByOaCodigoAndCurso(
        String oaCodigo, String curso
    );
}