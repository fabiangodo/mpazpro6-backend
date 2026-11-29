package com.example.mpazpro6backend.dto;

public record LoginResponse(
    String token,
    String id,
    String nombreUsuario,
    String nombre,
    String rol,
    String curso
) {}