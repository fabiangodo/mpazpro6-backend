package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ObjetivoAprendizajeRepository
        extends JpaRepository<ObjetivoAprendizaje, String> {

    List<ObjetivoAprendizaje> findByEstado(EstadoContenido estado);
}