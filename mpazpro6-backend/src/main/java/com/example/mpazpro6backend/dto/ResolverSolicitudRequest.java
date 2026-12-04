package com.example.mpazpro6backend.dto;

import com.example.mpazpro6backend.model.EstadoSolicitud;

public record ResolverSolicitudRequest(
    EstadoSolicitud estado,
    String observacionUtp,
    Integer intentosAprobados
) {}
