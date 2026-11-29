package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContenidoRepository
        extends JpaRepository<Contenido, Integer> {

    List<Contenido> findByOaCodigo(String oaCodigo);
}