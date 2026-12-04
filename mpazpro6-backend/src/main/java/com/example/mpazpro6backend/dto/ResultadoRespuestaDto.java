package com.example.mpazpro6backend.dto;

public record ResultadoRespuestaDto(
    Integer preguntaId,
    boolean correcta,
    int indiceCorrecta,
    String retroalimentacion
) {}
