package com.example.mpazpro6backend.service;

import com.example.mpazpro6backend.model.*;
import com.example.mpazpro6backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Comparator;

@Service
@Transactional
public class InformeService {

    private final InformeRepository informes;
    private final UsuarioRepository usuarios;

    @PersistenceContext
    private EntityManager entityManager;

    public InformeService(
            InformeRepository informes,
            UsuarioRepository usuarios) {

        this.informes = informes;
        this.usuarios = usuarios;
    }

    private void verificarDocente(String docenteId) {

        Usuario usuario = usuarios.findById(docenteId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuario no encontrado"
            ));

        if (usuario.getRol() != Rol.DOCENTE) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Acceso exclusivo para docentes"
            );
        }
    }

    private void verificarAcceso(
            Informe informe, String docenteId) {

        if (informe.docenteId != null &&
            !informe.docenteId.equals(docenteId)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Informe asignado a otro docente"
            );
        }
    }

    @Transactional(readOnly = true)
    public List<Informe> listar(String docenteId) {

        verificarDocente(docenteId);

        return informes.findAll()
            .stream()
            .filter(i ->
                i.docenteId == null ||
                docenteId.equals(i.docenteId)
            )
            .sorted(
                Comparator.comparingLong(
                    (Informe i) -> i.fecha
                ).reversed()
            )
            .toList();
    }

    @Transactional(readOnly = true)
    public Informe consultar(
            String docenteId, Integer id) {

        verificarDocente(docenteId);

        Informe informe = informes.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Informe no encontrado"
            ));

        verificarAcceso(informe, docenteId);

        return informe;
    }

    public Informe validar(
            String docenteId, Integer id) {

        verificarDocente(docenteId);

        Informe informe = entityManager.find(
            Informe.class,
            id,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (informe == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Informe no encontrado"
            );
        }

        verificarAcceso(informe, docenteId);

        if (informe.estado == EstadoInforme.VALIDADO) {
            return informe;
        }

        if (informe.estado !=
                EstadoInforme.PENDIENTE_VALIDACION &&
            informe.estado != EstadoInforme.GENERADO) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Informe no disponible para validacion"
            );
        }

        informe.docenteId = docenteId;
        informe.estado = EstadoInforme.VALIDADO;

        return informes.save(informe);
    }
}
