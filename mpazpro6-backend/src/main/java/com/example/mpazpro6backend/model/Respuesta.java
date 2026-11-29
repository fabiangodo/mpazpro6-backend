package com.example.mpazpro6backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "respuestas")
public class Respuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;

    public String usuarioId;
    public int preguntaId;
    public int indiceElegido;
    public boolean esCorrecta;
    public int numeroIntento;
    public long fecha;
}