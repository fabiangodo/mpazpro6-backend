package com.example.mpazpro6backend.dto;

import java.util.List;

public record FinalizarExamenRequest(
    List<RespuestaEstudianteRequest> respuestas
) {}
