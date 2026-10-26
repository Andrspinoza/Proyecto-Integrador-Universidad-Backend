package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.utp.quesale.model.*;

/**
 * Repositorio de Spring Data para meetup; lo usa MeetupDao.
 */
public interface MeetupRepositorioJpa extends JpaRepository<Meetup, Long> {

    @Query("select m from Meetup m where (:tipo is null or m.tipo = :tipo) and (:estado is null or m.estado = :estado) and (:universidadId is null or m.universidad.id = :universidadId) and (:texto is null or lower(m.titulo) like lower(concat('%', :texto, '%')) or lower(m.descripcion) like lower(concat('%', :texto, '%'))) and (:desde is null or m.fechaHora >= :desde) order by m.fechaHora")
    List<Meetup> buscar(@Param("tipo") TipoMeetup tipo, @Param("estado") EstadoMeetup estado, @Param("universidadId") Long universidadId, @Param("texto") String texto, @Param("desde") LocalDateTime desde);

    List<Meetup> findByOrganizadorIdOrderByFechaHora(Long organizadorId);
}
