package com.example.mpazpro6backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "configs_prueba")
public class ConfigPrueba {

    @Id
    public String oaCodigo;

    public int maxIntentos;
    public boolean habilitada;

    @Enumerated(EnumType.STRING)
    public EstadoContenido estado = EstadoContenido.EN_REVISION;
}