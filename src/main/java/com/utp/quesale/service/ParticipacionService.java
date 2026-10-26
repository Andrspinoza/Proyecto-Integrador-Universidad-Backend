package com.utp.quesale.service;

import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.dto.ParticipacionRespuesta;
import com.utp.quesale.dto.ParticipanteRespuesta;
import java.util.List;

/**
 * Casos de uso de la participación en meetups: el organizador aprueba o rechaza y el cupo nunca se excede.
 */
public interface ParticipacionService {

    /**
     * Solicita participar en un meetup programado con cupo disponible.
     *
     * @param estudianteId quien solicita
     * @param meetupId meetup elegido
     * @return participación en estado solicitada
     */
    ParticipacionRespuesta solicitar(Long estudianteId, Long meetupId);

    /**
     * Aprueba o rechaza una solicitud; solo lo puede hacer el organizador del meetup.
     *
     * @param organizadorId quien decide
     * @param participacionId solicitud a resolver
     * @param aprobar verdadero para confirmar, falso para rechazar
     * @return participación resuelta
     */
    ParticipacionRespuesta decidir(Long organizadorId, Long participacionId, boolean aprobar);

    /**
     * Retira la participación propia, solicitada o confirmada.
     *
     * @param estudianteId quien se retira
     * @param meetupId meetup del que se retira
     * @return participación retirada
     */
    ParticipacionRespuesta retirar(Long estudianteId, Long meetupId);

    /**
     * Lista los participantes de un meetup; solo el organizador puede verlos.
     *
     * @param organizadorId quien consulta
     * @param meetupId meetup consultado
     * @return participantes ordenados por registro
     */
    List<ParticipanteRespuesta> participantes(Long organizadorId, Long meetupId);

    /**
     * Lista los meetups en los que el estudiante tiene una participación solicitada o confirmada.
     *
     * @param estudianteId estudiante
     * @return meetups ordenados por fecha
     */
    List<MeetupRespuesta> misParticipaciones(Long estudianteId);
}
