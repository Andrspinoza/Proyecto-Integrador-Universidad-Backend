package com.utp.quesale.dao;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.utp.quesale.model.*;

/**
 * Acceso a datos de participacion.
 */
public interface ParticipacionDao {

    /**
     * Guarda o actualiza una participación.
     */
    Participacion guardar(Participacion participacion);

    /**
     * Busca una participación por su identificador.
     */
    Optional<Participacion> buscarPorId(Long id);

    /**
     * Busca la participación de un estudiante en un meetup.
     */
    Optional<Participacion> buscarPorEstudianteYMeetup(Long estudianteId, Long meetupId);

    /**
     * Cuenta las participaciones de un meetup en un estado.
     */
    long contarPorMeetupYEstado(Long meetupId, EstadoParticipacion estado);

    /**
     * Lista las participaciones de un meetup.
     */
    List<Participacion> listarPorMeetup(Long meetupId);

    /**
     * Lista las participaciones de un estudiante.
     */
    List<Participacion> listarPorEstudiante(Long estudianteId);
}
