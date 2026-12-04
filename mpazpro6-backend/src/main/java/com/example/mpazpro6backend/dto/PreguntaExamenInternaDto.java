package com.example.mpazpro6backend.dto;

import java.util.List;

public record PreguntaExamenInternaDto(
    Integer id,
    String oaCodigo,
    String enunciado,
    List<String> alternativas,
    int indiceCorrecta,
    int dificultad,
    String retroalimentacion
) {}
