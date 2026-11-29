package com.example.mpazpro6backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "contenidos")
public class Contenido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;

    public String oaCodigo;
    public String titulo;

    @Column(columnDefinition = "TEXT")
    public String explicacion;

    @Column(columnDefinition = "TEXT")
    public String ejemplo;

    @Column(columnDefinition = "TEXT")
    public String instrucciones;

    public String imagen;
    public String audio;
    public String origen;
}