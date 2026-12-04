package com.example.mpazpro6backend.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.UUID;

@Entity
@Table(name = "sesiones_examen")
public class SesionExamen {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @Column(nullable = false)
    public String usuarioId;

    @Column(nullable = false)
    public String oaCodigo;

    @Column(nullable = false)
    public int numeroIntento;

    @JsonIgnore
    @Column(nullable = false, columnDefinition = "TEXT")
    public String preguntasJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    public EstadoSesionExamen estado =
        EstadoSesionExamen.EN_CURSO;

    public long fechaInicio;

    public Long fechaFin;

    public Integer intentoId;
}
