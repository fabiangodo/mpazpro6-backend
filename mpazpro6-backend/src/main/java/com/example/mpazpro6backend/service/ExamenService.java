package com.example.mpazpro6backend.service;

import com.example.mpazpro6backend.model.*;
import com.example.mpazpro6backend.repository.*;
import com.example.mpazpro6backend.dto.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.ObjectMapper;

import java.util.*;

@Service
@Transactional
public class ExamenService {

    private final UsuarioRepository usuarios;
    private final ObjetivoAprendizajeRepository objetivos;
    private final AsignacionRepository asignaciones;
    private final PreguntaRepository preguntas;
    private final ConfigPruebaRepository configs;
    private final SesionExamenRepository sesiones;
    private final IntentoRepository intentos;
    private final RespuestaRepository respuestas;
    private final InformeRepository informes;

    private final ObjectMapper mapper = new ObjectMapper();

    public ExamenService(
            UsuarioRepository usuarios,
            ObjetivoAprendizajeRepository objetivos,
            AsignacionRepository asignaciones,
            PreguntaRepository preguntas,
            ConfigPruebaRepository configs,
            SesionExamenRepository sesiones,
            IntentoRepository intentos,
            RespuestaRepository respuestas,
            InformeRepository informes) {

        this.usuarios = usuarios;
        this.objetivos = objetivos;
        this.asignaciones = asignaciones;
        this.preguntas = preguntas;
        this.configs = configs;
        this.sesiones = sesiones;
        this.intentos = intentos;
        this.respuestas = respuestas;
        this.informes = informes;
    }

    private ResponseStatusException error(
            HttpStatus estado, String mensaje) {

        return new ResponseStatusException(estado, mensaje);
    }

    private Usuario verificarEstudiante(String usuarioId) {

        Usuario usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> error(
                HttpStatus.UNAUTHORIZED,
                "Usuario no encontrado"
            ));

        if (usuario.getRol() != Rol.ESTUDIANTE) {
            throw error(
                HttpStatus.FORBIDDEN,
                "Acceso exclusivo para estudiantes"
            );
        }

        return usuario;
    }

    private void verificarAsignacion(
            Usuario usuario, String codigo) {

        if (usuario.getCurso() == null ||
            !asignaciones.existsByOaCodigoAndCurso(
                codigo, usuario.getCurso())) {

            throw error(
                HttpStatus.FORBIDDEN,
                "Objetivo no asignado al curso"
            );
        }
    }

    private List<PreguntaExamenInternaDto> leerPreguntas(
            SesionExamen sesion) {

        try {
            return Arrays.asList(
                mapper.readValue(
                    sesion.preguntasJson,
                    PreguntaExamenInternaDto[].class
                )
            );
        } catch (Exception e) {
            throw error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo recuperar el examen"
            );
        }
    }

    private SesionExamenDto convertirSesion(
            SesionExamen sesion) {

        List<PreguntaEstudianteDto> visibles =
            leerPreguntas(sesion)
                .stream()
                .map(p -> new PreguntaEstudianteDto(
                    p.id(),
                    p.oaCodigo(),
                    TipoPregunta.PRUEBA_FINAL.name(),
                    p.enunciado(),
                    p.alternativas(),
                    p.dificultad()
                ))
                .toList();

        return new SesionExamenDto(
            sesion.id,
            sesion.oaCodigo,
            sesion.numeroIntento,
            sesion.fechaInicio,
            visibles
        );
    }

    public SesionExamenDto iniciar(
            String usuarioId, String codigo) {

        Usuario usuario = verificarEstudiante(usuarioId);

        ObjetivoAprendizaje objetivo =
            objetivos.buscarParaActualizar(codigo)
                .orElseThrow(() -> error(
                    HttpStatus.NOT_FOUND,
                    "Objetivo no encontrado"
                ));

        verificarAsignacion(usuario, codigo);

        Optional<SesionExamen> existente =
            sesiones.findByUsuarioIdAndOaCodigoAndEstado(
                usuarioId,
                codigo,
                EstadoSesionExamen.EN_CURSO
            );

        if (existente.isPresent()) {
            return convertirSesion(existente.get());
        }

        if (objetivo.estado != EstadoContenido.PUBLICADO &&
            objetivo.estado != EstadoContenido.AUTORIZADO) {

            throw error(
                HttpStatus.FORBIDDEN,
                "Objetivo no disponible"
            );
        }

        ConfigPrueba config = configs.findById(codigo)
            .orElseThrow(() -> error(
                HttpStatus.FORBIDDEN,
                "Examen no configurado"
            ));

        if (!config.habilitada ||
            config.estado != EstadoContenido.PUBLICADO) {

            throw error(
                HttpStatus.FORBIDDEN,
                "Examen no habilitado"
            );
        }

        long realizados =
            intentos.countByUsuarioIdAndOaCodigo(
                usuarioId, codigo
            );

        if (realizados >= config.maxIntentos) {
            throw error(
                HttpStatus.CONFLICT,
                "No quedan intentos disponibles"
            );
        }

        List<Pregunta> banco = preguntas
            .findByOaCodigoAndTipoAndActivaTrueOrderByDificultadAscIdAsc(
                codigo, TipoPregunta.PRUEBA_FINAL
            );

        if (banco.size() < 3 || banco.size() > 5) {
            throw error(
                HttpStatus.CONFLICT,
                "El examen debe tener entre 3 y 5 preguntas"
            );
        }

        List<PreguntaExamenInternaDto> copia =
            new ArrayList<>();

        for (Pregunta p : banco) {

            List<String> alternativas =
                Arrays.asList(
                    p.alternativas.split("\\|", -1)
                );

            if (alternativas.size() != 4 ||
                p.indiceCorrecta < 0 ||
                p.indiceCorrecta >= alternativas.size()) {

                throw error(
                    HttpStatus.CONFLICT,
                    "Pregunta mal configurada"
                );
            }

            copia.add(new PreguntaExamenInternaDto(
                p.id,
                p.oaCodigo,
                p.enunciado,
                alternativas,
                p.indiceCorrecta,
                p.dificultad,
                p.retroalimentacion
            ));
        }

        int siguiente = intentos
            .findFirstByUsuarioIdAndOaCodigoOrderByNumeroDesc(
                usuarioId, codigo
            )
            .map(i -> i.numero + 1)
            .orElse(1);

        SesionExamen sesion = new SesionExamen();

        sesion.usuarioId = usuarioId;
        sesion.oaCodigo = codigo;
        sesion.numeroIntento = siguiente;
        sesion.estado = EstadoSesionExamen.EN_CURSO;
        sesion.fechaInicio = System.currentTimeMillis();

        try {
            sesion.preguntasJson =
                mapper.writeValueAsString(copia);
        } catch (Exception e) {
            throw error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo preparar el examen"
            );
        }

        sesiones.saveAndFlush(sesion);

        return convertirSesion(sesion);
    }

    @Transactional(readOnly = true)
    public SesionExamenDto recuperar(
            String usuarioId, String codigo) {

        Usuario usuario = verificarEstudiante(usuarioId);

        verificarAsignacion(usuario, codigo);

        SesionExamen sesion =
            sesiones.findByUsuarioIdAndOaCodigoAndEstado(
                usuarioId,
                codigo,
                EstadoSesionExamen.EN_CURSO
            ).orElseThrow(() -> error(
                HttpStatus.NOT_FOUND,
                "No existe un examen en curso"
            ));

        return convertirSesion(sesion);
    }

    private List<RevisionExamenDto> construirRevision(SesionExamen sesion) {
        if (sesion.estado != EstadoSesionExamen.FINALIZADA) {
            throw error(HttpStatus.CONFLICT, "Examen no finalizado");
        }
        List<PreguntaExamenInternaDto> banco = leerPreguntas(sesion);
        List<Integer> ids = banco.stream().map(PreguntaExamenInternaDto::id).toList();
        List<Respuesta> guardadas = entityManager.createQuery(
            "select r from Respuesta r where r.usuarioId = :usuario " +
            "and r.numeroIntento = :numero and r.preguntaId in :ids", Respuesta.class)
            .setParameter("usuario", sesion.usuarioId)
            .setParameter("numero", sesion.numeroIntento)
            .setParameter("ids", ids)
            .getResultList();
        Map<Integer, Respuesta> porPregunta = new HashMap<>();
        for (Respuesta r : guardadas) {
            if (porPregunta.put(r.preguntaId, r) != null) {
                throw error(HttpStatus.INTERNAL_SERVER_ERROR, "Respuesta duplicada");
            }
        }
        List<RevisionExamenDto> revision = new ArrayList<>();
        for (PreguntaExamenInternaDto p : banco) {
            Respuesta r = porPregunta.get(p.id());
            if (r == null) {
                throw error(HttpStatus.INTERNAL_SERVER_ERROR, "Respuesta guardada no encontrada");
            }
            revision.add(new RevisionExamenDto(p.id(), r.indiceElegido,
                p.indiceCorrecta(), r.esCorrecta, p.retroalimentacion()));
        }
        return revision;
    }

    private ResultadoExamenDto resultado(
            SesionExamen sesion) {

        Intento intento = intentos.findById(sesion.intentoId)
            .orElseThrow(() -> error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Intento no encontrado"
            ));

        Informe informe = informes
            .findByUsuarioId(sesion.usuarioId)
            .stream()
            .filter(i ->
                Objects.equals(i.oaCodigo, sesion.oaCodigo) &&
                i.intentoNumero == sesion.numeroIntento
            )
            .findFirst()
            .orElseThrow(() -> error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Informe no encontrado"
            ));

        ConfigPrueba config = configs.findById(sesion.oaCodigo).orElse(null);
        int max = config == null ? 0 : config.maxIntentos;
        long usados = intentos.countByUsuarioIdAndOaCodigo(sesion.usuarioId, sesion.oaCodigo);
        long restantes = config != null && config.habilitada && config.estado == EstadoContenido.PUBLICADO
            ? Math.max(0L, max - usados) : 0L;
        return new ResultadoExamenDto(
            sesion.id,
            intento.id,
            informe.id,
            sesion.oaCodigo,
            intento.numero,
            intento.correctas,
            intento.total,
            informe.porcentaje,
            informe.clasificacion.name(),
            max,
            restantes,
            construirRevision(sesion)
        );
    }

    public ResultadoExamenDto finalizar(
            String usuarioId,
            UUID sesionId,
            FinalizarExamenRequest request) {

        Usuario usuario = verificarEstudiante(usuarioId);

        SesionExamen referencia = sesiones.findById(sesionId)
            .filter(s -> usuarioId.equals(s.usuarioId))
            .orElseThrow(() -> error(
                HttpStatus.NOT_FOUND,
                "Sesion no encontrada"
            ));

        objetivos.buscarParaActualizar(referencia.oaCodigo)
            .orElseThrow(() -> error(
                HttpStatus.NOT_FOUND,
                "Objetivo no encontrado"
            ));

        SesionExamen sesion =
            sesiones.buscarParaFinalizar(
                sesionId, usuarioId
            ).orElseThrow(() -> error(
                HttpStatus.NOT_FOUND,
                "Sesion no encontrada"
            ));

        // Recargar bajo bloqueo para evitar datos desactualizados.
        entityManager.refresh(
            sesion,
            jakarta.persistence.LockModeType.PESSIMISTIC_WRITE
        );

        verificarAsignacion(usuario, sesion.oaCodigo);

        if (sesion.estado == EstadoSesionExamen.FINALIZADA) {
            return resultado(sesion);
        }

        List<PreguntaExamenInternaDto> banco =
            leerPreguntas(sesion);

        if (request == null ||
            request.respuestas() == null ||
            request.respuestas().size() != banco.size()) {

            throw error(
                HttpStatus.BAD_REQUEST,
                "Debes responder todas las preguntas"
            );
        }

        Map<Integer, Integer> elecciones =
            new HashMap<>();

        for (RespuestaEstudianteRequest r :
                request.respuestas()) {

            if (r == null ||
                r.preguntaId() == null ||
                r.indiceElegido() == null ||
                elecciones.containsKey(r.preguntaId())) {

                throw error(
                    HttpStatus.BAD_REQUEST,
                    "Respuestas invalidas o duplicadas"
                );
            }

            elecciones.put(
                r.preguntaId(),
                r.indiceElegido()
            );
        }

        int correctas = 0;
        long fecha = System.currentTimeMillis();

        List<Respuesta> registros = new ArrayList<>();

        for (PreguntaExamenInternaDto p : banco) {

            Integer indice = elecciones.get(p.id());

            if (indice == null ||
                indice < 0 ||
                indice >= p.alternativas().size()) {

                throw error(
                    HttpStatus.BAD_REQUEST,
                    "Alternativa invalida"
                );
            }

            boolean correcta =
                indice == p.indiceCorrecta();

            if (correcta) {
                correctas++;
            }

            Respuesta respuesta = new Respuesta();

            respuesta.usuarioId = usuarioId;
            respuesta.preguntaId = p.id();
            respuesta.indiceElegido = indice;
            respuesta.esCorrecta = correcta;
            respuesta.numeroIntento = sesion.numeroIntento;
            respuesta.fecha = fecha;

            registros.add(respuesta);
        }

        respuestas.saveAll(registros);

        Intento intento = new Intento();

        intento.usuarioId = usuarioId;
        intento.oaCodigo = sesion.oaCodigo;
        intento.numero = sesion.numeroIntento;
        intento.correctas = correctas;
        intento.total = banco.size();
        intento.fecha = fecha;

        intentos.saveAndFlush(intento);

        Informe informe = new Informe();

        informe.usuarioId = usuarioId;
        informe.oaCodigo = sesion.oaCodigo;
        informe.intentoNumero = intento.numero;
        informe.correctas = correctas;
        informe.total = banco.size();
        informe.porcentaje = correctas * 100 / banco.size();

        informe.clasificacion =
            informe.porcentaje >= 70
                ? Clasificacion.FORTALEZA
                : Clasificacion.REFUERZO;

        informe.fecha = fecha;
        informe.estado = EstadoInforme.PENDIENTE_VALIDACION;

        informes.saveAndFlush(informe);

        sesion.estado = EstadoSesionExamen.FINALIZADA;
        sesion.fechaFin = fecha;
        sesion.intentoId = intento.id;

        sesiones.saveAndFlush(sesion);

        return resultado(sesion);
    }

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;
}
