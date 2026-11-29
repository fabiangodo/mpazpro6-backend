package com.example.mpazpro6backend.repository;

import com.example.mpazpro6backend.model.Usuario;
import com.example.mpazpro6backend.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    boolean existsByNombreUsuario(String nombreUsuario);

    List<Usuario> findByRol(Rol rol);

    List<Usuario> findByCurso(String curso);
}