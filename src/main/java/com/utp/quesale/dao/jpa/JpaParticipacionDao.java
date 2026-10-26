package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.utp.quesale.dao.ParticipacionDao;
import com.utp.quesale.model.*;

/**
 * Implementación de ParticipacionDao con Spring Data JPA.
 */
@Repository
public class JpaParticipacionDao implements ParticipacionDao {

    private final ParticipacionRepositorioJpa repositorio;

    public JpaParticipacionDao(ParticipacionRepositorioJpa repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Participacion guardar(Participacion participacion) {
        return repositorio.save(participacion);
    }

    @Override
    public Optional<Participacion> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public Optional<Participacion> buscarPorEstudianteYMeetup(Long estudianteId, Long meetupId) {
        return repositorio.findByEstudianteIdAndMeetupId(estudianteId, meetupId);
    }

    @Override
    public long contarPorMeetupYEstado(Long meetupId, EstadoParticipacion estado) {
        return repositorio.countByMeetupIdAndEstado(meetupId, estado);
    }

    @Override
    public List<Participacion> listarPorMeetup(Long meetupId) {
        return repositorio.findByMeetupIdOrderByRegistradaEn(meetupId);
    }

    @Override
    public List<Participacion> listarPorEstudiante(Long estudianteId) {
        return repositorio.findByEstudianteIdOrderByRegistradaEnDesc(estudianteId);
    }
}
