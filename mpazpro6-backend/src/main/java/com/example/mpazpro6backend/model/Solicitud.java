package com.example.mpazpro6backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "solicitudes")
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    public TipoSolicitud tipo;

    @Column(nullable = false)
    public String oaCodigo;

    @Column(nullable = false)
    public String asignatura;

    @Column(nullable = false)
    public String docenteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    public EstadoSolicitud estado =
        EstadoSolicitud.PENDIENTE_REVISION;

    public long fechaCreacion;

    public Long fechaResolucion;

    public String utpId;

    @Column(columnDefinition = "TEXT")
    public String observacionUtp;

    public Integer contenidoId;

    public String tituloContenido;

    @Column(columnDefinition = "TEXT")
    public String textoAnterior;

    @Column(columnDefinition = "TEXT")
    public String textoPropuesto;

    public Integer intentosActuales;

    public Integer intentosSolicitados;

    public Integer intentosAprobados;

    @Column(columnDefinition = "TEXT")
    public String preguntasExamenJson;
}
