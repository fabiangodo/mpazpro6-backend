package com.example.mpazpro6backend.dto;

import java.util.UUID;

public record ResultadoExamenDto(
    UUID sesionId,
    Integer intentoId,
    Integer informeId,
    String oaCodigo,
    int numeroIntento,
    int correctas,
    int total,
    int porcentaje,
    String clasificacion
) {}
