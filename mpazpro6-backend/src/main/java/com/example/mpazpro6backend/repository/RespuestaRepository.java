package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.Respuesta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RespuestaRepository
        extends JpaRepository<Respuesta, Integer> {

    List<Respuesta> findByUsuarioId(String usuarioId);
}