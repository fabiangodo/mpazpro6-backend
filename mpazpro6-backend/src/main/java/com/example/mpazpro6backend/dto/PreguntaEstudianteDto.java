package com.example.mpazpro6backend.dto;

import java.util.List;

public record PreguntaEstudianteDto(
    Integer id,
    String oaCodigo,
    String tipo,
    String enunciado,
    List<String> alternativas,
    int dificultad
) {}
