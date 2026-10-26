package com.utp.quesale.service;

import com.utp.quesale.dto.ConexionRespuesta;
import java.util.List;

/**
 * Casos de uso de las conexiones: solicitar, aceptar, rechazar, cancelar y listar contactos.
 */
public interface ConexionService {

    /**
     * Envía una solicitud de conexión a otro estudiante.
     *
     * @param solicitanteId quien solicita
     * @param destinatarioId estudiante al que se solicita
     * @return conexión pendiente
     */
    ConexionRespuesta solicitar(Long solicitanteId, Long destinatarioId);

    /**
     * Acepta o rechaza una solicitud recibida; solo el destinatario puede hacerlo.
     *
     * @param estudianteId quien responde
     * @param conexionId solicitud a resolver
     * @param aceptar verdadero para aceptar, falso para rechazar
     * @return conexión resuelta
     */
    ConexionRespuesta responder(Long estudianteId, Long conexionId, boolean aceptar);

    /**
     * Cancela una solicitud enviada que sigue pendiente; solo el solicitante puede hacerlo.
     *
     * @param estudianteId quien cancela
     * @param conexionId solicitud a cancelar
     * @return conexión cancelada
     */
    ConexionRespuesta cancelar(Long estudianteId, Long conexionId);

    /**
     * Lista los contactos, es decir las conexiones aceptadas.
     *
     * @param estudianteId estudiante
     * @return contactos del estudiante
     */
    List<ConexionRespuesta> contactos(Long estudianteId);

    /**
     * Lista las solicitudes pendientes recibidas.
     *
     * @param estudianteId estudiante
     * @return solicitudes recibidas
     */
    List<ConexionRespuesta> recibidas(Long estudianteId);

    /**
     * Lista las solicitudes pendientes enviadas.
     *
     * @param estudianteId estudiante
     * @return solicitudes enviadas
     */
    List<ConexionRespuesta> enviadas(Long estudianteId);
}
