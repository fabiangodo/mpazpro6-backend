package com.example.mpazpro6backend.controller;

import com.example.mpazpro6backend.dto.*;
import com.example.mpazpro6backend.service.ExamenService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/estudiante")
public class ExamenController {

    private final ExamenService service;

    public ExamenController(ExamenService service) {
        this.service = service;
    }

    @PostMapping("/objetivos/{codigo}/examen/iniciar")
    public SesionExamenDto iniciar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String codigo) {

        return service.iniciar(
            jwt.getSubject(), codigo
        );
    }

    @GetMapping("/objetivos/{codigo}/examen/sesion")
    public SesionExamenDto recuperar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String codigo) {

        return service.recuperar(
            jwt.getSubject(), codigo
        );
    }

    @PostMapping("/examenes/{sesionId}/finalizar")
    public ResultadoExamenDto finalizar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID sesionId,
            @RequestBody FinalizarExamenRequest request) {

        return service.finalizar(
            jwt.getSubject(), sesionId, request
        );
    }
}
