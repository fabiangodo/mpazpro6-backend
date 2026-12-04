package com.example.mpazpro6backend.dto;

import com.example.mpazpro6backend.model.TipoSolicitud;

public record SolicitudRequest(
    TipoSolicitud tipo,
    String oaCodigo,
    Integer contenidoId,
    String textoPropuesto,
    Integer intentosSolicitados,
    String preguntasExamenJson
) {}
