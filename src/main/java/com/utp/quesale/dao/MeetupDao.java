package com.utp.quesale.dao;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.utp.quesale.model.*;

/**
 * Acceso a datos de meetup.
 */
public interface MeetupDao {

    /**
     * Guarda o actualiza un meetup.
     */
    Meetup guardar(Meetup meetup);

    /**
     * Busca un meetup por su identificador.
     */
    Optional<Meetup> buscarPorId(Long id);

    /**
     * Busca meetups aplicando los filtros no nulos.
     */
    List<Meetup> buscar(TipoMeetup tipo, EstadoMeetup estado, Long universidadId, String texto, LocalDateTime desde);

    /**
     * Lista los meetups de un organizador.
     */
    List<Meetup> listarPorOrganizador(Long organizadorId);
}
