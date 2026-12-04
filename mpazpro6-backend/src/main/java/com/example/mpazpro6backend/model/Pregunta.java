package com.example.mpazpro6backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "preguntas")
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;

    public String oaCodigo;

    @Enumerated(EnumType.STRING)
    public TipoPregunta tipo;

    @Column(columnDefinition = "TEXT")
    public String enunciado;

    @Column(columnDefinition = "TEXT")
    public String alternativas;

    public int indiceCorrecta;
    public int dificultad;

    @Column(columnDefinition = "TEXT")
    public String retroalimentacion = "";

    public boolean activa = true;
}
