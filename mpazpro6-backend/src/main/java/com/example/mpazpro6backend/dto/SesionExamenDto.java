package com.example.mpazpro6backend.dto;

import java.util.UUID;
import java.util.List;

public record SesionExamenDto(
    UUID sesionId,
    String oaCodigo,
    int numeroIntento,
    long fechaInicio,
    List<PreguntaEstudianteDto> preguntas
) {}
