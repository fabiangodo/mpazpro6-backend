package com.example.mpazpro6backend.dto;

public record RevisionExamenDto(
    Integer preguntaId,
    int indiceElegido,
    int indiceCorrecta,
    boolean correcta,
    String retroalimentacion
) {}
