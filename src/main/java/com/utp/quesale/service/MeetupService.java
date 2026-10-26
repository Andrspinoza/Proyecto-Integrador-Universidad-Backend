package com.utp.quesale.service;

import com.utp.quesale.dto.MeetupRequest;
import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.model.TipoMeetup;
import java.util.List;

/**
 * Casos de uso de los meetups: solo el organizador puede modificarlos o cancelarlos.
 */
public interface MeetupService {

    /**
     * Crea un meetup programado cuyo organizador es el estudiante autenticado.
     *
     * @param estudianteId organizador
     * @param solicitud datos del meetup
     * @return meetup creado
     */
    MeetupRespuesta crear(Long estudianteId, MeetupRequest solicitud);

    /**
     * Lista los meetups programados que aún no ocurren, aplicando los filtros no nulos.
     *
     * @param estudianteId quien consulta
     * @param tipo tipo de meetup
     * @param universidadId universidad del meetup
     * @param texto texto contenido en el título o la descripción
     * @return meetups ordenados por fecha
     */
    List<MeetupRespuesta> listar(Long estudianteId, TipoMeetup tipo, Long universidadId, String texto);

    /**
     * Lista los meetups organizados por el estudiante, incluidos los cancelados.
     *
     * @param estudianteId organizador
     * @return meetups ordenados por fecha
     */
    List<MeetupRespuesta> organizados(Long estudianteId);

    /**
     * Obtiene un meetup.
     *
     * @param estudianteId quien consulta
     * @param meetupId meetup buscado
     * @return meetup encontrado
     */
    MeetupRespuesta obtener(Long estudianteId, Long meetupId);

    /**
     * Modifica un meetup programado; solo lo puede hacer el organizador.
     *
     * @param estudianteId quien modifica
     * @param meetupId meetup a modificar
     * @param solicitud nuevos datos
     * @return meetup actualizado
     */
    MeetupRespuesta actualizar(Long estudianteId, Long meetupId, MeetupRequest solicitud);

    /**
     * Cancela un meetup; solo lo puede hacer el organizador.
     *
     * @param estudianteId quien cancela
     * @param meetupId meetup a cancelar
     * @return meetup cancelado
     */
    MeetupRespuesta cancelar(Long estudianteId, Long meetupId);
}
