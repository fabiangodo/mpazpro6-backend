package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface ObjetivoAprendizajeRepository
        extends JpaRepository<ObjetivoAprendizaje, String> {

    List<ObjetivoAprendizaje> findByEstado(
        EstadoContenido estado
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM ObjetivoAprendizaje o WHERE o.codigo = :codigo")
    Optional<ObjetivoAprendizaje> buscarParaActualizar(
        @Param("codigo") String codigo
    );
}
