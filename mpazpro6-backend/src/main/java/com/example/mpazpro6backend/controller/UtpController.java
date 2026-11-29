package com.example.mpazpro6backend.controller;

import com.example.mpazpro6backend.model.ObjetivoAprendizaje;
import com.example.mpazpro6backend.model.Contenido;
import com.example.mpazpro6backend.service.ContenidoService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/utp")
public class UtpController {

    private final ContenidoService service;

    public UtpController(ContenidoService service) {
        this.service = service;
    }

    @GetMapping("/pendientes")
    public List<ObjetivoAprendizaje> pendientes() {
        return service.pendientesRevision();
    }

    @GetMapping("/contenidos")
    public List<Contenido> contenidos() {
        return service.listarContenidos();
    }

    @PutMapping("/objetivos/{codigo}/autorizar")
    public ObjetivoAprendizaje autorizar(
            @PathVariable String codigo) {

        return service.autorizar(codigo);
    }
}