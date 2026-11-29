package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.Informe;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InformeRepository
        extends JpaRepository<Informe, Integer> {

    List<Informe> findByUsuarioId(String usuarioId);

    List<Informe> findByDocenteId(String docenteId);

    List<Informe> findByOaCodigo(String oaCodigo);
}