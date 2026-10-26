package com.utp.quesale.dto;

import com.utp.quesale.model.EstadoParticipacion;
import java.time.Instant;

/**
 * Participante de un meetup tal como lo ve el organizador.
 *
 * @param participacionId identificador de la participación
 * @param estudianteId identificador del estudiante
 * @param nombres nombres
 * @param apellidos apellidos
 * @param universidad universidad del estudiante
 * @param estado estado de la participación
 * @param registradaEn momento en que se registró la participación
 */
public record ParticipanteRespuesta(Long participacionId, Long estudianteId, String nombres, String apellidos,
                                    String universidad, EstadoParticipacion estado, Instant registradaEn) {
}
