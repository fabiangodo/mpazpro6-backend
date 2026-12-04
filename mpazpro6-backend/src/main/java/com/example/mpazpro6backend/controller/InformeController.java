package com.example.mpazpro6backend.controller;

import com.example.mpazpro6backend.model.Informe;
import com.example.mpazpro6backend.service.InformeService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/docente/informes")
public class InformeController {

    private final InformeService service;

    public InformeController(InformeService service) {
        this.service = service;
    }

    @GetMapping
    public List<Informe> listar(
            @AuthenticationPrincipal Jwt jwt) {

        return service.listar(jwt.getSubject());
    }

    @GetMapping("/{id}")
    public Informe consultar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Integer id) {

        return service.consultar(
            jwt.getSubject(), id
        );
    }

    @PutMapping("/{id}/validar")
    public Informe validar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Integer id) {

        return service.validar(
            jwt.getSubject(), id
        );
    }
}
