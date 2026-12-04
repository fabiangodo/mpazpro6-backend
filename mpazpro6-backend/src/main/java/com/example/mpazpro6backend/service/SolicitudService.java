package com.example.mpazpro6backend.service;

import com.example.mpazpro6backend.model.*;
import com.example.mpazpro6backend.repository.*;
import com.example.mpazpro6backend.dto.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class SolicitudService {

    private final SolicitudRepository solicitudes;
    private final ObjetivoAprendizajeRepository objetivos;
    private final ContenidoRepository contenidos;
    private final ConfigPruebaRepository configs;
    private final UsuarioRepository usuarios;
    private final PreguntaRepository preguntas;

    private final ObjectMapper mapper = new ObjectMapper();

    public SolicitudService(
            SolicitudRepository solicitudes,
            ObjetivoAprendizajeRepository objetivos,
            ContenidoRepository contenidos,
            ConfigPruebaRepository configs,
            UsuarioRepository usuarios,
            PreguntaRepository preguntas) {

        this.solicitudes = solicitudes;
        this.objetivos = objetivos;
        this.contenidos = contenidos;
        this.configs = configs;
        this.usuarios = usuarios;
        this.preguntas = preguntas;
    }

    private void verificarRol(String usuarioId, Rol rol) {

        Usuario usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED
            ));

        if (usuario.getRol() != rol) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN
            );
        }
    }

    private void error(String mensaje) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, mensaje
        );
    }

    @Transactional(readOnly = true)
    public List<Solicitud> listarDocente(String docenteId) {

        verificarRol(docenteId, Rol.DOCENTE);

        return solicitudes
            .findByDocenteIdOrderByFechaCreacionDesc(docenteId);
    }

    @Transactional(readOnly = true)
    public List<Solicitud> listarUtp(String utpId) {

        verificarRol(utpId, Rol.UTP);

        return solicitudes.findAllByOrderByFechaCreacionDesc();
    }

    public Solicitud crear(
            String docenteId,
            SolicitudRequest request) {

        verificarRol(docenteId, Rol.DOCENTE);

        if (request == null ||
            request.tipo() == null ||
            request.oaCodigo() == null ||
            request.oaCodigo().isBlank()) {

            error("Solicitud incompleta");
        }

        ObjetivoAprendizaje objetivo =
            objetivos.findById(request.oaCodigo())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Objetivo no encontrado"
                ));

        Solicitud solicitud = new Solicitud();

        solicitud.tipo = request.tipo();
        solicitud.oaCodigo = objetivo.codigo;
        solicitud.asignatura = objetivo.asignatura;
        solicitud.docenteId = docenteId;
        solicitud.estado = EstadoSolicitud.PENDIENTE_REVISION;
        solicitud.fechaCreacion = System.currentTimeMillis();

        switch (request.tipo()) {

            case CONTENIDO -> {

                if (request.contenidoId() == null ||
                    request.textoPropuesto() == null ||
                    request.textoPropuesto().trim().length() < 20) {

                    error("Contenido o texto propuesto invalido");
                }

                Contenido contenido =
                    contenidos.findById(request.contenidoId())
                        .orElseThrow(() ->
                            new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Contenido no encontrado"
                            ));

                if (!Objects.equals(
                        contenido.oaCodigo, objetivo.codigo)) {

                    error("El contenido no pertenece al objetivo");
                }

                solicitud.contenidoId = contenido.id;
                solicitud.tituloContenido = contenido.titulo;
                solicitud.textoAnterior = contenido.explicacion;
                solicitud.textoPropuesto =
                    request.textoPropuesto().trim();
            }

            case LIMITE_INTENTOS -> {

                Integer limite = request.intentosSolicitados();

                if (limite == null || limite < 1 || limite > 5) {
                    error("El limite debe estar entre 1 y 5");
                }

                solicitud.intentosActuales =
                    configs.findById(objetivo.codigo)
                        .map(c -> c.maxIntentos)
                        .orElse(3);

                solicitud.intentosSolicitados = limite;
            }

            case EXAMEN_FINAL -> {

                validarExamen(request.preguntasExamenJson());

                solicitud.preguntasExamenJson =
                    request.preguntasExamenJson();
            }
        }

        return solicitudes.save(solicitud);
    }

    private void validarExamen(String json) {

        if (json == null || json.isBlank()) {
            error("El examen es obligatorio");
        }

        PreguntaExamenRequest[] preguntas;

        try {
            preguntas = mapper.readValue(
                json, PreguntaExamenRequest[].class
            );
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Formato de examen invalido"
            );
        }

        if (preguntas == null ||
            preguntas.length < 3 ||
            preguntas.length > 5) {

            error("El examen debe tener entre 3 y 5 preguntas");
        }

        for (PreguntaExamenRequest pregunta : preguntas) {

            if (pregunta == null ||
                pregunta.enunciado() == null ||
                pregunta.enunciado().isBlank() ||
                pregunta.alternativas() == null ||
                pregunta.alternativas().size() != 4 ||
                pregunta.indiceCorrecta() == null ||
                pregunta.indiceCorrecta() < 0 ||
                pregunta.indiceCorrecta() > 3) {

                error("Pregunta de examen invalida");
            }

            for (String alternativa : pregunta.alternativas()) {

                if (alternativa == null ||
                    alternativa.isBlank() ||
                    alternativa.contains("|")) {

                    error("Alternativa invalida");
                }
            }
        }
    }

    public Solicitud resolver(
            String utpId,
            Integer id,
            ResolverSolicitudRequest request) {

        verificarRol(utpId, Rol.UTP);

        if (request == null || request.estado() == null) {
            error("Resolucion obligatoria");
        }

        EstadoSolicitud estado = request.estado();

        if (estado != EstadoSolicitud.APROBADA &&
            estado != EstadoSolicitud.RECHAZADA &&
            estado != EstadoSolicitud.REQUIERE_CORRECCIONES) {

            error("Estado de resolucion invalido");
        }

        Solicitud solicitud = solicitudes.buscarParaResolver(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Solicitud no encontrada"
            ));

        if (solicitud.estado !=
                EstadoSolicitud.PENDIENTE_REVISION) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La solicitud no esta pendiente"
            );
        }

        if (estado != EstadoSolicitud.APROBADA) {

            if (request.observacionUtp() == null ||
                request.observacionUtp().trim().length() < 5) {

                error("Debe ingresar una observacion");
            }

        } else {
            aplicarAprobacion(solicitud, request);
        }

        solicitud.estado = estado;
        solicitud.utpId = utpId;
        solicitud.fechaResolucion = System.currentTimeMillis();
        solicitud.observacionUtp = request.observacionUtp();

        return solicitudes.save(solicitud);
    }

    private void aplicarAprobacion(
            Solicitud solicitud,
            ResolverSolicitudRequest request) {

        ObjetivoAprendizaje objetivo =
            objetivos.buscarParaActualizar(solicitud.oaCodigo)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Objetivo no encontrado"
                ));

        switch (solicitud.tipo) {

            case CONTENIDO -> {

                Contenido contenido =
                    contenidos.findById(solicitud.contenidoId)
                        .orElseThrow(() ->
                            new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Contenido no encontrado"
                            ));

                if (!Objects.equals(
                        contenido.oaCodigo, objetivo.codigo)) {

                    error("Contenido incompatible");
                }

                if (!Objects.equals(
                        contenido.explicacion,
                        solicitud.textoAnterior)) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El contenido cambio desde la solicitud"
                    );
                }

                contenido.explicacion = solicitud.textoPropuesto;

                contenidos.save(contenido);

                objetivo.estado = EstadoContenido.PUBLICADO;

                objetivos.save(objetivo);
            }

            case LIMITE_INTENTOS -> {

                Integer limite = request.intentosAprobados();

                if (limite == null) {
                    limite = solicitud.intentosSolicitados;
                }

                if (limite == null || limite < 1 || limite > 5) {
                    error("El limite debe estar entre 1 y 5");
                }

                ConfigPrueba config =
                    configs.findById(objetivo.codigo)
                        .orElseGet(() -> {

                            ConfigPrueba nueva = new ConfigPrueba();

                            nueva.oaCodigo = objetivo.codigo;
                            nueva.maxIntentos = 3;
                            nueva.habilitada = false;
                            nueva.estado = EstadoContenido.BORRADOR;

                            return nueva;
                        });

                if (!Objects.equals(
                        config.maxIntentos,
                        solicitud.intentosActuales)) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El limite cambio desde la solicitud"
                    );
                }

                config.maxIntentos = limite;

                configs.save(config);

                solicitud.intentosAprobados = limite;
            }

            case EXAMEN_FINAL -> {

                validarExamen(solicitud.preguntasExamenJson);

                PreguntaExamenRequest[] nuevas;

                try {
                    nuevas = mapper.readValue(
                        solicitud.preguntasExamenJson,
                        PreguntaExamenRequest[].class
                    );
                } catch (Exception e) {
                    throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Examen invalido"
                    );
                }

                List<Pregunta> anteriores =
                    preguntas
                    .findByOaCodigoAndTipoAndActivaTrueOrderByDificultadAscIdAsc(
                        objetivo.codigo,
                        TipoPregunta.PRUEBA_FINAL
                    );

                for (Pregunta anterior : anteriores) {
                    anterior.activa = false;
                }

                preguntas.saveAll(anteriores);

                for (int i = 0; i < nuevas.length; i++) {

                    PreguntaExamenRequest dato = nuevas[i];

                    Pregunta pregunta = new Pregunta();

                    pregunta.oaCodigo = objetivo.codigo;
                    pregunta.tipo = TipoPregunta.PRUEBA_FINAL;
                    pregunta.enunciado = dato.enunciado().trim();

                    pregunta.alternativas = String.join(
                        "|", dato.alternativas()
                    );

                    pregunta.indiceCorrecta =
                        dato.indiceCorrecta();

                    pregunta.dificultad = i < 3 ? 2 : 3;

                    pregunta.retroalimentacion =
                        dato.retroalimentacion() == null
                        ? ""
                        : dato.retroalimentacion();

                    pregunta.activa = true;

                    preguntas.save(pregunta);
                }

                ConfigPrueba config =
                    configs.findById(objetivo.codigo)
                        .orElseGet(() -> {

                            ConfigPrueba nueva = new ConfigPrueba();

                            nueva.oaCodigo = objetivo.codigo;
                            nueva.maxIntentos = 3;

                            return nueva;
                        });

                config.habilitada = true;
                config.estado = EstadoContenido.PUBLICADO;

                configs.save(config);
            }
        }
    }


    public Solicitud reenviar(
            String docenteId,
            Integer id,
            SolicitudRequest request) {

        verificarRol(docenteId, Rol.DOCENTE);

        Solicitud solicitud = solicitudes.buscarParaResolver(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Solicitud no encontrada"
            ));

        if (!Objects.equals(solicitud.docenteId, docenteId)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN
            );
        }

        if (solicitud.estado !=
                EstadoSolicitud.REQUIERE_CORRECCIONES) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La solicitud no requiere correcciones"
            );
        }

        if (request == null ||
            request.tipo() != solicitud.tipo ||
            !Objects.equals(
                request.oaCodigo(), solicitud.oaCodigo)) {

            error("No se puede cambiar el tipo ni el objetivo");
        }

        objetivos.buscarParaActualizar(solicitud.oaCodigo)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Objetivo no encontrado"
            ));

        switch (solicitud.tipo) {

            case CONTENIDO -> {

                if (request.textoPropuesto() == null ||
                    request.textoPropuesto().trim().length() < 20) {

                    error("El texto debe tener al menos 20 caracteres");
                }

                Contenido contenido =
                    contenidos.findById(solicitud.contenidoId)
                        .orElseThrow(() ->
                            new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Contenido no encontrado"
                            ));

                if (!Objects.equals(
                        contenido.oaCodigo, solicitud.oaCodigo)) {
                    error("Contenido incompatible");
                }

                solicitud.textoAnterior = contenido.explicacion;

                solicitud.textoPropuesto =
                    request.textoPropuesto().trim();
            }

            case LIMITE_INTENTOS -> {

                Integer limite = request.intentosSolicitados();

                if (limite == null || limite < 1 || limite > 5) {
                    error("El limite debe estar entre 1 y 5");
                }

                solicitud.intentosActuales =
                    configs.findById(solicitud.oaCodigo)
                        .map(c -> c.maxIntentos)
                        .orElse(3);

                solicitud.intentosSolicitados = limite;
            }

            case EXAMEN_FINAL -> {

                validarExamen(request.preguntasExamenJson());

                solicitud.preguntasExamenJson =
                    request.preguntasExamenJson();
            }
        }

        solicitud.estado =
            EstadoSolicitud.PENDIENTE_REVISION;

        solicitud.fechaCreacion = System.currentTimeMillis();
        solicitud.fechaResolucion = null;
        solicitud.utpId = null;
        solicitud.observacionUtp = null;
        solicitud.intentosAprobados = null;

        return solicitudes.save(solicitud);
    }

}
