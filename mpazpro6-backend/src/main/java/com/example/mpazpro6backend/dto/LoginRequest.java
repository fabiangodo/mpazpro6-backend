package com.example.mpazpro6backend.dto;

public record LoginRequest(
    String nombreUsuario,
    String clave
) {}