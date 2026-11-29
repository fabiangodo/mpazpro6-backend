package com.example.mpazpro6backend.controller;

import com.example.mpazpro6backend.model.Contenido;
import com.example.mpazpro6backend.service.ContenidoService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estudiante")
public class EstudianteController {

    private final ContenidoService service;

    public EstudianteController(ContenidoService service) {
        this.service = service;
    }

    @GetMapping("/contenidos")
    public List<Contenido> contenidos(
            @AuthenticationPrincipal Jwt jwt) {

        return service.contenidosEstudiante(
            jwt.getSubject()
        );
    }
}