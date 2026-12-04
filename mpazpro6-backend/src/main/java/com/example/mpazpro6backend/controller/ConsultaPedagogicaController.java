package com.example.mpazpro6backend.controller;

import com.example.mpazpro6backend.model.*;
import com.example.mpazpro6backend.repository.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ConsultaPedagogicaController {

    private final ConfigPruebaRepository configs;
    private final ObjetivoAprendizajeRepository objetivos;
    private final PreguntaRepository preguntas;

    public ConsultaPedagogicaController(
        ConfigPruebaRepository configs,
        ObjetivoAprendizajeRepository objetivos,
        PreguntaRepository preguntas
    ) {
        this.configs = configs;
        this.objetivos = objetivos;
        this.preguntas = preguntas;
    }

    @GetMapping({"/docente/configs", "/utp/configs"})
    public List<ConfigPrueba> configs() {
        return configs.findAll();
    }

    @GetMapping("/utp/objetivos")
    public List<ObjetivoAprendizaje> objetivos() {
        return objetivos.findAll();
    }

    @GetMapping("/docente/examenes/publicados")
    public List<Pregunta> examenes() {
        return preguntas.findAll().stream()
            .filter(p -> p.activa && p.tipo == TipoPregunta.PRUEBA_FINAL)
            .toList();
    }
}
