package com.utp.quesale.dto;

import com.utp.quesale.model.EstadoMeetup;
import com.utp.quesale.model.EstadoParticipacion;
import com.utp.quesale.model.TipoMeetup;
import java.time.LocalDateTime;

/**
 * Meetup tal como lo ve el usuario autenticado.
 *
 * @param id identificador
 * @param titulo título
 * @param descripcion detalle
 * @param tipo académico o social
 * @param fechaHora fecha y hora
 * @param lugar lugar de encuentro
 * @param cupoMaximo cupo máximo
 * @param confirmados participantes confirmados
 * @param estado estado del meetup
 * @param organizadorId identificador del organizador
 * @param organizador nombre del organizador
 * @param universidad universidad del meetup
 * @param esOrganizador verdadero si el usuario es el organizador
 * @param miParticipacion estado de participación del usuario, nulo si no participa
 */
public record MeetupRespuesta(Long id, String titulo, String descripcion, TipoMeetup tipo, LocalDateTime fechaHora,
                              String lugar, int cupoMaximo, long confirmados, EstadoMeetup estado,
                              Long organizadorId, String organizador, String universidad, boolean esOrganizador,
                              EstadoParticipacion miParticipacion) {
}
