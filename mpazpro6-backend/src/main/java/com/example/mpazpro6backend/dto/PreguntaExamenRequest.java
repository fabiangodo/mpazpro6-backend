package com.example.mpazpro6backend.dto;

import java.util.List;

public record PreguntaExamenRequest(
    String enunciado,
    List<String> alternativas,
    Integer indiceCorrecta,
    String retroalimentacion
) {}
