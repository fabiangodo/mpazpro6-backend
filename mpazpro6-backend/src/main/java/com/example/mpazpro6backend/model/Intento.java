package com.example.mpazpro6backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "intentos")
public class Intento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;

    public String usuarioId;
    public String oaCodigo;
    public int numero;
    public int correctas;
    public int total;
    public long fecha;
}