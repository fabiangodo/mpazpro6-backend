package com.example.mpazpro6backend.service;

import com.example.mpazpro6backend.model.*;
import com.example.mpazpro6backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class ContenidoService {

    private final ObjetivoAprendizajeRepository objetivos;
    private final ContenidoRepository contenidos;
    private final PreguntaRepository preguntas;
    private final AsignacionRepository asignaciones;
    private final UsuarioRepository usuarios;

    public ContenidoService(
            ObjetivoAprendizajeRepository objetivos,
            ContenidoRepository contenidos,
            PreguntaRepository preguntas,
            AsignacionRepository asignaciones,
            UsuarioRepository usuarios) {

        this.objetivos = objetivos;
        this.contenidos = contenidos;
        this.preguntas = preguntas;
        this.asignaciones = asignaciones;
        this.usuarios = usuarios;
    }

    public ObjetivoAprendizaje buscarObjetivo(String codigo) {

        return objetivos.findById(codigo)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Objetivo no encontrado"
            ));
    }

    public List<ObjetivoAprendizaje> listarObjetivos() {
        return objetivos.findAll();
    }

    public ObjetivoAprendizaje crearObjetivo(
            ObjetivoAprendizaje objetivo) {

        if (objetivo.codigo == null ||
            objetivo.codigo.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Codigo obligatorio"
            );
        }

        if (objetivos.existsById(objetivo.codigo)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El objetivo ya existe"
            );
        }

        objetivo.estado = EstadoContenido.BORRADOR;

        return objetivos.save(objetivo);
    }

    private void verificarBorrador(String codigo) {

        ObjetivoAprendizaje objetivo = buscarObjetivo(codigo);

        if (objetivo.estado != EstadoContenido.BORRADOR) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El objetivo no esta en borrador"
            );
        }
    }

    public Contenido crearContenido(Contenido contenido) {

        verificarBorrador(contenido.oaCodigo);

        if (contenido.titulo == null ||
            contenido.titulo.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Titulo obligatorio"
            );
        }

        contenido.id = null;

        return contenidos.save(contenido);
    }

    public Pregunta crearPregunta(Pregunta pregunta) {

        verificarBorrador(pregunta.oaCodigo);

        if (pregunta.enunciado == null ||
            pregunta.enunciado.isBlank() ||
            pregunta.alternativas == null ||
            pregunta.alternativas.isBlank() ||
            pregunta.tipo == null ||
            pregunta.indiceCorrecta < 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Pregunta incompleta"
            );
        }

        pregunta.id = null;

        return preguntas.save(pregunta);
    }

    public List<Contenido> listarContenidos() {
        return contenidos.findAll();
    }

    public ObjetivoAprendizaje enviarRevision(String codigo) {

        verificarBorrador(codigo);

        ObjetivoAprendizaje objetivo = buscarObjetivo(codigo);

        if (contenidos.findByOaCodigo(codigo).isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe existir al menos un contenido"
            );
        }

        objetivo.estado = EstadoContenido.EN_REVISION;

        return objetivos.save(objetivo);
    }

    public List<ObjetivoAprendizaje> pendientesRevision() {

        return objetivos.findByEstado(
            EstadoContenido.EN_REVISION
        );
    }

    public ObjetivoAprendizaje autorizar(String codigo) {

        ObjetivoAprendizaje objetivo = buscarObjetivo(codigo);

        if (objetivo.estado != EstadoContenido.EN_REVISION) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El objetivo no esta en revision"
            );
        }

        objetivo.estado = EstadoContenido.AUTORIZADO;

        return objetivos.save(objetivo);
    }

    public Asignacion asignarCurso(Asignacion asignacion) {

        ObjetivoAprendizaje objetivo =
            buscarObjetivo(asignacion.oaCodigo);

        if (objetivo.estado != EstadoContenido.AUTORIZADO &&
            objetivo.estado != EstadoContenido.PUBLICADO) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Contenido no autorizado"
            );
        }

        if (asignacion.curso == null ||
            asignacion.curso.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Curso obligatorio"
            );
        }

        if (asignaciones.existsByOaCodigoAndCurso(
                asignacion.oaCodigo, asignacion.curso)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El curso ya tiene este contenido"
            );
        }

        asignacion.id = null;

        return asignaciones.save(asignacion);
    }

    public List<Contenido> contenidosEstudiante(String usuarioId) {

        Usuario usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED
            ));

        if (usuario.getRol() != Rol.ESTUDIANTE ||
            usuario.getCurso() == null) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN
            );
        }

        return asignaciones.findByCurso(usuario.getCurso())
            .stream()
            .map(a -> objetivos.findById(a.oaCodigo).orElse(null))
            .filter(Objects::nonNull)
            .filter(o ->
                o.estado == EstadoContenido.AUTORIZADO ||
                o.estado == EstadoContenido.PUBLICADO
            )
            .flatMap(o ->
                contenidos.findByOaCodigo(o.codigo).stream()
            )
            .distinct()
            .toList();
    }
}