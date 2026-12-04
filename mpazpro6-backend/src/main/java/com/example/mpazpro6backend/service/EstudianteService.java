package com.example.mpazpro6backend.service;

import com.example.mpazpro6backend.model.*;
import com.example.mpazpro6backend.repository.*;
import com.example.mpazpro6backend.dto.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class EstudianteService {

    private final UsuarioRepository usuarios;
    private final ObjetivoAprendizajeRepository objetivos;
    private final AsignacionRepository asignaciones;
    private final PreguntaRepository preguntas;
    private final RespuestaRepository respuestas;
    private final IntentoRepository intentos;
    private final ConfigPruebaRepository configs;

    public EstudianteService(
            UsuarioRepository usuarios,
            ObjetivoAprendizajeRepository objetivos,
            AsignacionRepository asignaciones,
            PreguntaRepository preguntas,
            RespuestaRepository respuestas,
            IntentoRepository intentos,
            ConfigPruebaRepository configs) {

        this.usuarios = usuarios;
        this.objetivos = objetivos;
        this.asignaciones = asignaciones;
        this.preguntas = preguntas;
        this.respuestas = respuestas;
        this.intentos = intentos;
        this.configs = configs;
    }

    private Usuario verificarEstudiante(String usuarioId) {

        Usuario usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED
            ));

        if (usuario.getRol() != Rol.ESTUDIANTE) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN
            );
        }

        return usuario;
    }

    private ObjetivoAprendizaje verificarAcceso(
            String usuarioId,
            String oaCodigo) {

        Usuario usuario = verificarEstudiante(usuarioId);

        ObjetivoAprendizaje objetivo =
            objetivos.findById(oaCodigo)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Objetivo no encontrado"
                ));

        if (usuario.getCurso() == null ||
            !asignaciones.existsByOaCodigoAndCurso(
                oaCodigo, usuario.getCurso())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Objetivo no asignado al curso"
            );
        }

        if (objetivo.estado != EstadoContenido.PUBLICADO &&
            objetivo.estado != EstadoContenido.AUTORIZADO) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Objetivo no disponible"
            );
        }

        return objetivo;
    }

    private PreguntaEstudianteDto convertir(Pregunta pregunta) {

        return new PreguntaEstudianteDto(
            pregunta.id,
            pregunta.oaCodigo,
            pregunta.tipo.name(),
            pregunta.enunciado,
            Arrays.asList(pregunta.alternativas.split("\\|", -1)),
            pregunta.dificultad
        );
    }

    @Transactional(readOnly = true)
    public List<PreguntaEstudianteDto> listarPreguntas(
            String usuarioId,
            String oaCodigo,
            TipoPregunta tipo) {

        verificarAcceso(usuarioId, oaCodigo);

        if (tipo != TipoPregunta.ACTIVIDAD &&
            tipo != TipoPregunta.DESAFIO) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Tipo de actividad no permitido"
            );
        }

        return preguntas
            .findByOaCodigoAndTipoAndActivaTrueOrderByDificultadAscIdAsc(
                oaCodigo, tipo
            )
            .stream()
            .map(this::convertir)
            .toList();
    }

    public ResultadoRespuestaDto responder(
            String usuarioId,
            RespuestaEstudianteRequest request) {

        verificarEstudiante(usuarioId);

        if (request == null ||
            request.preguntaId() == null ||
            request.indiceElegido() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Respuesta incompleta"
            );
        }

        Pregunta pregunta =
            preguntas.findById(request.preguntaId())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Pregunta no encontrada"
                ));

        verificarAcceso(usuarioId, pregunta.oaCodigo);

        if (!pregunta.activa ||
            (pregunta.tipo != TipoPregunta.ACTIVIDAD &&
             pregunta.tipo != TipoPregunta.DESAFIO)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Pregunta no disponible para practica"
            );
        }

        int cantidad =
            pregunta.alternativas.split("\\|", -1).length;

        int indice = request.indiceElegido();

        if (indice < 0 || indice >= cantidad) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Alternativa invalida"
            );
        }

        boolean correcta =
            indice == pregunta.indiceCorrecta;

        Respuesta respuesta = new Respuesta();

        respuesta.usuarioId = usuarioId;
        respuesta.preguntaId = pregunta.id;
        respuesta.indiceElegido = indice;
        respuesta.esCorrecta = correcta;
        respuesta.numeroIntento = 0;
        respuesta.fecha = System.currentTimeMillis();

        respuestas.save(respuesta);

        return new ResultadoRespuestaDto(
            pregunta.id,
            correcta,
            pregunta.indiceCorrecta,
            pregunta.retroalimentacion
        );
    }

    @Transactional(readOnly = true)
    public ProgresoEstudianteDto consultarProgreso(
            String usuarioId,
            String oaCodigo) {

        verificarAcceso(usuarioId, oaCodigo);

        long actividadesTotales = preguntas
            .findByOaCodigoAndTipoAndActivaTrueOrderByDificultadAscIdAsc(
                oaCodigo, TipoPregunta.ACTIVIDAD
            ).size();

        long desafiosTotales = preguntas
            .findByOaCodigoAndTipoAndActivaTrueOrderByDificultadAscIdAsc(
                oaCodigo, TipoPregunta.DESAFIO
            ).size();

        long actividadesRespondidas =
            respuestas.contarPreguntasRespondidas(
                usuarioId,
                oaCodigo,
                TipoPregunta.ACTIVIDAD
            );

        long desafiosRespondidos =
            respuestas.contarPreguntasRespondidas(
                usuarioId,
                oaCodigo,
                TipoPregunta.DESAFIO
            );

        ConfigPrueba config =
            configs.findById(oaCodigo).orElse(null);

        int maxIntentos =
            config == null ? 0 : config.maxIntentos;

        boolean habilitada =
            config != null &&
            config.habilitada &&
            config.estado == EstadoContenido.PUBLICADO;

        long realizados =
            intentos.countByUsuarioIdAndOaCodigo(
                usuarioId, oaCodigo
            );

        long disponibles =
            habilitada
                ? Math.max(0L, maxIntentos - realizados)
                : 0L;

        var ultimoIntento = intentos
            .findFirstByUsuarioIdAndOaCodigoOrderByNumeroDesc(
                usuarioId, oaCodigo
            )
            .orElse(null);

        Integer ultimoPorcentaje = java.util.Optional.ofNullable(ultimoIntento)
            .map(i -> i.total > 0
                ? (i.correctas * 100) / i.total
                : 0)
            .orElse(null);

        return new ProgresoEstudianteDto(
            oaCodigo,
            actividadesRespondidas,
            actividadesTotales,
            desafiosRespondidos,
            desafiosTotales,
            habilitada,
            maxIntentos,
            realizados,
            disponibles,
            ultimoPorcentaje,
            ultimoIntento == null ? null : ultimoIntento.correctas,
            ultimoIntento == null ? null : ultimoIntento.total
        );
    }

    @Transactional(readOnly = true)
    public List<ObjetivoAprendizaje> listarObjetivos(String usuarioId) {
        Usuario usuario = verificarEstudiante(usuarioId);

        if (usuario.getCurso() == null) {
            return List.of();
        }

        return objetivos.findAll().stream()
            .filter(o -> o.estado == EstadoContenido.PUBLICADO ||
                         o.estado == EstadoContenido.AUTORIZADO)
            .filter(o -> asignaciones.existsByOaCodigoAndCurso(
                o.codigo, usuario.getCurso()))
            .toList();
    }
}
