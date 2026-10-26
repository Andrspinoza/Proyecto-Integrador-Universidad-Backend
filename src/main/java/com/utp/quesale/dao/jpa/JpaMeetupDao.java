package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.utp.quesale.dao.MeetupDao;
import com.utp.quesale.model.*;

/**
 * Implementación de MeetupDao con Spring Data JPA.
 */
@Repository
public class JpaMeetupDao implements MeetupDao {

    private final MeetupRepositorioJpa repositorio;

    public JpaMeetupDao(MeetupRepositorioJpa repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Meetup guardar(Meetup meetup) {
        return repositorio.save(meetup);
    }

    @Override
    public Optional<Meetup> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public List<Meetup> buscar(TipoMeetup tipo, EstadoMeetup estado, Long universidadId, String texto, LocalDateTime desde) {
        return repositorio.buscar(tipo, estado, universidadId, texto, desde);
    }

    @Override
    public List<Meetup> listarPorOrganizador(Long organizadorId) {
        return repositorio.findByOrganizadorIdOrderByFechaHora(organizadorId);
    }
}
