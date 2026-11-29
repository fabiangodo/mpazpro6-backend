package com.example.mpazpro6backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "informes")
public class Informe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;

    public String usuarioId;
    public String oaCodigo;
    public int intentoNumero;
    public int correctas;
    public int total;
    public int porcentaje;

    @Enumerated(EnumType.STRING)
    public Clasificacion clasificacion;

    public long fecha;
    public String docenteId;

    @Enumerated(EnumType.STRING)
    public EstadoInforme estado = EstadoInforme.GENERADO;
}