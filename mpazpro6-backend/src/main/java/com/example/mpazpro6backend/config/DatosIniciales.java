package com.example.mpazpro6backend.config;

import com.example.mpazpro6backend.model.*;
import com.example.mpazpro6backend.repository.UsuarioRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DatosIniciales {

    @Bean
    public CommandLineRunner cargarUsuarios(
            UsuarioRepository repository,
            PasswordEncoder encoder) {

        return args -> {

            crearUsuario(repository, encoder,
                "utp-001", "utp", "Usuario UTP",
                Rol.UTP, null, "UTP_PASSWORD");

            crearUsuario(repository, encoder,
                "docente-001", "docente", "Docente Prueba",
                Rol.DOCENTE, null, "DOCENTE_PASSWORD");

            crearUsuario(repository, encoder,
                "estudiante-001", "estudiante", "Estudiante Prueba",
                Rol.ESTUDIANTE, "6A", "ESTUDIANTE_PASSWORD");
        };
    }

    private void crearUsuario(
            UsuarioRepository repository,
            PasswordEncoder encoder,
            String id,
            String username,
            String nombre,
            Rol rol,
            String curso,
            String variable) {

        String clave = System.getenv(variable);

        if (clave == null || clave.isBlank()) {
            return;
        }

        if (repository.existsByNombreUsuario(username)) {
            return;
        }

        Usuario usuario = new Usuario();

        usuario.setId(id);
        usuario.setNombreUsuario(username);
        usuario.setNombre(nombre);
        usuario.setClave(encoder.encode(clave));
        usuario.setRol(rol);
        usuario.setCurso(curso);

        repository.save(usuario);

        System.out.println("Usuario creado: " + username);
    }
}