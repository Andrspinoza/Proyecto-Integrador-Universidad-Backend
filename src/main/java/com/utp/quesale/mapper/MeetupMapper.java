package com.utp.quesale.mapper;

import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.model.EstadoParticipacion;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Meetup;

/**
 * Convierte meetups del modelo en respuestas de la API.
 */
public final class MeetupMapper {

    private MeetupMapper() {
    }

    /**
     * Convierte un meetup desde el punto de vista de un estudiante.
     *
     * @param meetup meetup del modelo
     * @param confirmados participantes confirmados
     * @param estudianteId estudiante que consulta
     * @param miParticipacion estado de participación del estudiante, o nulo
     * @return respuesta de la API
     */
    public static MeetupRespuesta respuesta(Meetup meetup, long confirmados, Long estudianteId,
                                            EstadoParticipacion miParticipacion) {
        Estudiante organizador = meetup.getOrganizador();
        return new MeetupRespuesta(meetup.getId(), meetup.getTitulo(), meetup.getDescripcion(), meetup.getTipo(),
                meetup.getFechaHora(), meetup.getLugar(), meetup.getCupoMaximo(), confirmados, meetup.getEstado(),
                organizador.getId(), organizador.getNombres() + " " + organizador.getApellidos(),
                meetup.getUniversidad().getNombre(), organizador.getId().equals(estudianteId), miParticipacion);
    }
}
