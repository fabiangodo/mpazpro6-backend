package com.example.mpazpro6backend.controller;

import com.example.mpazpro6backend.dto.*;
import com.example.mpazpro6backend.model.TipoPregunta;
import com.example.mpazpro6backend.service.EstudianteService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estudiante")
public class ActividadController {

    private final EstudianteService service;

    public ActividadController(EstudianteService service) {
        this.service = service;
    }

    @GetMapping("/objetivos/{codigo}/preguntas")
    public List<PreguntaEstudianteDto> preguntas(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String codigo,
            @RequestParam TipoPregunta tipo) {

        return service.listarPreguntas(
            jwt.getSubject(), codigo, tipo
        );
    }

    @PostMapping("/respuestas")
    public ResultadoRespuestaDto responder(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody RespuestaEstudianteRequest request) {

        return service.responder(
            jwt.getSubject(), request
        );
    }

    @GetMapping("/objetivos/{codigo}/progreso")
    public ProgresoEstudianteDto progreso(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String codigo) {

        return service.consultarProgreso(
            jwt.getSubject(), codigo
        );
    }

    @GetMapping("/objetivos")
    public List<com.example.mpazpro6backend.model.ObjetivoAprendizaje> objetivos(
            @AuthenticationPrincipal Jwt jwt) {
        return service.listarObjetivos(jwt.getSubject());
    }
}
