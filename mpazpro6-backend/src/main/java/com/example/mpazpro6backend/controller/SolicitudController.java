package com.example.mpazpro6backend.controller;

import com.example.mpazpro6backend.model.Solicitud;
import com.example.mpazpro6backend.dto.*;
import com.example.mpazpro6backend.service.SolicitudService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SolicitudController {

    private final SolicitudService service;

    public SolicitudController(SolicitudService service) {
        this.service = service;
    }

    @GetMapping("/docente/solicitudes")
    public List<Solicitud> solicitudesDocente(
            @AuthenticationPrincipal Jwt jwt) {

        return service.listarDocente(jwt.getSubject());
    }

    @PostMapping("/docente/solicitudes")
    public Solicitud crearSolicitud(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody SolicitudRequest request) {

        return service.crear(jwt.getSubject(), request);
    }

    @GetMapping("/utp/solicitudes")
    public List<Solicitud> solicitudesUtp(
            @AuthenticationPrincipal Jwt jwt) {

        return service.listarUtp(jwt.getSubject());
    }

    @PutMapping("/utp/solicitudes/{id}/resolver")
    public Solicitud resolverSolicitud(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Integer id,
            @RequestBody ResolverSolicitudRequest request) {

        return service.resolver(
            jwt.getSubject(), id, request
        );
    }

    @PutMapping("/docente/solicitudes/{id}/reenviar")
    public Solicitud reenviarSolicitud(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Integer id,
            @RequestBody SolicitudRequest request) {

        return service.reenviar(
            jwt.getSubject(), id, request
        );
    }

}
