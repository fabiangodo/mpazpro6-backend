package com.example.mpazpro6backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "objetivos")
public class ObjetivoAprendizaje {

    @Id
    public String codigo;

    public String nivel;
    public String asignatura;
    public String unidad;
    public String eje;

    @Column(columnDefinition = "TEXT")
    public String descripcion;

    @Column(columnDefinition = "TEXT")
    public String textoReferencia;

    @Enumerated(EnumType.STRING)
    public EstadoContenido estado = EstadoContenido.BORRADOR;
}