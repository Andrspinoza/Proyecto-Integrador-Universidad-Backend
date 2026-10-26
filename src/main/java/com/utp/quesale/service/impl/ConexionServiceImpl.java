package com.utp.quesale.service.impl;

import com.utp.quesale.dao.ConexionDao;
import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dto.ConexionRespuesta;
import com.utp.quesale.exception.AccesoDenegadoException;
import com.utp.quesale.exception.RecursoNoEncontradoException;
import com.utp.quesale.exception.ReglaNegocioException;
import com.utp.quesale.model.Conexion;
import com.utp.quesale.model.EstadoConexion;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.service.ConexionService;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link ConexionService}: nadie se conecta consigo mismo, no hay solicitudes duplicadas y solo
 * el destinatario responde.
 */
@Service
@Transactional
public class ConexionServiceImpl implements ConexionService {

    private static final Logger AUDITORIA = LoggerFactory.getLogger("auditoria");

    private final ConexionDao conexiones;
    private final EstudianteDao estudiantes;

    /**
     * Crea el servicio con sus colaboradores.
     *
     * @param conexiones acceso a conexiones
     * @param estudiantes acceso a estudiantes
     */
    public ConexionServiceImpl(ConexionDao conexiones, EstudianteDao estudiantes) {
        this.conexiones = conexiones;
        this.estudiantes = estudiantes;
    }

    @Override
    public ConexionRespuesta solicitar(Long solicitanteId, Long destinatarioId) {
        if (solicitanteId.equals(destinatarioId)) {
            throw new ReglaNegocioException("No puedes conectarte contigo mismo");
        }
        Estudiante solicitante = estudiante(solicitanteId);
        Estudiante destinatario = estudiante(destinatarioId);
        Optional<Conexion> previa = conexiones.buscarEntre(solicitanteId, destinatarioId);
        if (previa.isPresent() && (previa.get().getEstado() == EstadoConexion.PENDIENTE
                || previa.get().getEstado() == EstadoConexion.ACEPTADA)) {
            throw new ReglaNegocioException(previa.get().getEstado() == EstadoConexion.ACEPTADA
                    ? "Ya son contactos" : "Ya existe una solicitud pendiente entre ustedes");
        }
        Conexion conexion = previa.orElseGet(Conexion::new);
        conexion.setSolicitante(solicitante);
        conexion.setDestinatario(destinatario);
        conexion.setEstado(EstadoConexion.PENDIENTE);
        conexion.setCreadaEn(Instant.now());
        conexion = conexiones.guardar(conexion);
        AUDITORIA.info("conexion solicitada solicitanteId={} destinatarioId={}", solicitanteId, destinatarioId);
        return respuesta(conexion, solicitanteId);
    }

    @Override
    public ConexionRespuesta responder(Long estudianteId, Long conexionId, boolean aceptar) {
        Conexion conexion = conexion(conexionId);
        if (!conexion.getDestinatario().getId().equals(estudianteId)) {
            throw new AccesoDenegadoException("Solo el destinatario puede responder la solicitud");
        }
        exigirPendiente(conexion);
        conexion.setEstado(aceptar ? EstadoConexion.ACEPTADA : EstadoConexion.RECHAZADA);
        AUDITORIA.info("conexion resuelta conexionId={} aceptada={}", conexionId, aceptar);
        return respuesta(conexiones.guardar(conexion), estudianteId);
    }

    @Override
    public ConexionRespuesta cancelar(Long estudianteId, Long conexionId) {
        Conexion conexion = conexion(conexionId);
        if (!conexion.getSolicitante().getId().equals(estudianteId)) {
            throw new AccesoDenegadoException("Solo quien envio la solicitud puede cancelarla");
        }
        exigirPendiente(conexion);
        conexion.setEstado(EstadoConexion.CANCELADA);
        return respuesta(conexiones.guardar(conexion), estudianteId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConexionRespuesta> contactos(Long estudianteId) {
        return conexiones.listarAceptadasDe(estudianteId).stream()
                .map(c -> respuesta(c, estudianteId))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConexionRespuesta> recibidas(Long estudianteId) {
        return conexiones.listarPorDestinatarioYEstado(estudianteId, EstadoConexion.PENDIENTE).stream()
                .map(c -> respuesta(c, estudianteId))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConexionRespuesta> enviadas(Long estudianteId) {
        return conexiones.listarEnviadasPor(estudianteId).stream()
                .filter(c -> c.getEstado() == EstadoConexion.PENDIENTE)
                .map(c -> respuesta(c, estudianteId))
                .toList();
    }

    private Estudiante estudiante(Long id) {
        return estudiantes.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estudiante no encontrado"));
    }

    private Conexion conexion(Long id) {
        return conexiones.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud de conexion no encontrada"));
    }

    private void exigirPendiente(Conexion conexion) {
        if (conexion.getEstado() != EstadoConexion.PENDIENTE) {
            throw new ReglaNegocioException("La solicitud ya no esta pendiente");
        }
    }

    private ConexionRespuesta respuesta(Conexion conexion, Long estudianteId) {
        boolean enviadaPorMi = conexion.getSolicitante().getId().equals(estudianteId);
        Estudiante otro = enviadaPorMi ? conexion.getDestinatario() : conexion.getSolicitante();
        return new ConexionRespuesta(conexion.getId(), otro.getId(), otro.getNombres(), otro.getApellidos(),
                otro.getUniversidad().getNombre(), conexion.getEstado(), enviadaPorMi, conexion.getCreadaEn());
    }
}
