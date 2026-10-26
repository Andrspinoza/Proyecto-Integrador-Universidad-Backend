package com.utp.quesale.dto;

import com.utp.quesale.model.EstadoParticipacion;

/**
 * Resultado de una operación de participación.
 *
 * @param id identificador de la participación
 * @param meetupId meetup al que corresponde
 * @param estado estado resultante
 */
public record ParticipacionRespuesta(Long id, Long meetupId, EstadoParticipacion estado) {
}
