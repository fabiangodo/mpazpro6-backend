package com.example.mpazpro6backend.dto;

public record ProgresoEstudianteDto(
    String oaCodigo,
    long actividadesRespondidas,
    long actividadesTotales,
    long desafiosRespondidos,
    long desafiosTotales,
    boolean pruebaHabilitada,
    int maxIntentos,
    long intentosRealizados,
    long intentosDisponibles,
    Integer ultimoPorcentaje,
    Integer ultimoCorrectas,
    Integer ultimoTotal
) {}
