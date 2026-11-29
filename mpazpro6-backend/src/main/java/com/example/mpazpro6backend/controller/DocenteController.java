package com.example.mpazpro6backend.controller;

import com.example.mpazpro6backend.model.*;
import com.example.mpazpro6backend.service.ContenidoService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/docente")
public class DocenteController {

    private final ContenidoService service;

    public DocenteController(ContenidoService service) {
        this.service = service;
    }

    @GetMapping("/objetivos")
    public List<ObjetivoAprendizaje> objetivos() {
        return service.listarObjetivos();
    }

    @PostMapping("/objetivos")
    public ObjetivoAprendizaje crearObjetivo(
            @RequestBody ObjetivoAprendizaje objetivo) {

        return service.crearObjetivo(objetivo);
    }

    @GetMapping("/contenidos")
    public List<Contenido> contenidos() {
        return service.listarContenidos();
    }

    @PostMapping("/contenidos")
    public Contenido crearContenido(
            @RequestBody Contenido contenido) {

        return service.crearContenido(contenido);
    }

    @PostMapping("/preguntas")
    public Pregunta crearPregunta(
            @RequestBody Pregunta pregunta) {

        return service.crearPregunta(pregunta);
    }

    @PutMapping("/objetivos/{codigo}/revision")
    public ObjetivoAprendizaje enviarRevision(
            @PathVariable String codigo) {

        return service.enviarRevision(codigo);
    }

    @PostMapping("/asignaciones")
    public Asignacion asignarCurso(
            @RequestBody Asignacion asignacion) {

        return service.asignarCurso(asignacion);
    }
}