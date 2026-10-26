package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.utp.quesale.model.*;

/**
 * Repositorio de Spring Data para participacion; lo usa ParticipacionDao.
 */
public interface ParticipacionRepositorioJpa extends JpaRepository<Participacion, Long> {

    Optional<Participacion> findByEstudianteIdAndMeetupId(Long estudianteId, Long meetupId);

    long countByMeetupIdAndEstado(Long meetupId, EstadoParticipacion estado);

    List<Participacion> findByMeetupIdOrderByRegistradaEn(Long meetupId);

    List<Participacion> findByEstudianteIdOrderByRegistradaEnDesc(Long estudianteId);
}
