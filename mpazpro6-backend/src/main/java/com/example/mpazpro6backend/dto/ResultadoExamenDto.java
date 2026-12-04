package com.example.mpazpro6backend.dto;

import java.util.UUID;
import java.util.List;

public record ResultadoExamenDto(
    UUID sesionId,
    Integer intentoId,
    Integer informeId,
    String oaCodigo,
    int numeroIntento,
    int correctas,
    int total,
    int porcentaje,
    String clasificacion,
    int maxIntentos,
    long intentosRestantes,
    List<RevisionExamenDto> revision
) {}
