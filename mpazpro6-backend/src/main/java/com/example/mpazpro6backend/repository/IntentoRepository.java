package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.Intento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IntentoRepository
        extends JpaRepository<Intento, Integer> {

    List<Intento> findByUsuarioId(String usuarioId);

    long countByUsuarioIdAndOaCodigo(
        String usuarioId, String oaCodigo
    );
}