package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.utp.quesale.model.*;

/**
 * Repositorio de Spring Data para perfil; lo usa PerfilDao.
 */
public interface PerfilRepositorioJpa extends JpaRepository<Perfil, Long> {

    Optional<Perfil> findByEstudianteId(Long estudianteId);

    @Query("select distinct p from Perfil p left join p.intereses i left join p.habilidades h where (:universidadId is null or p.estudiante.universidad.id = :universidadId) and (:carrera is null or lower(p.carrera) like lower(concat('%', :carrera, '%'))) and (:ciclo is null or p.ciclo = :ciclo) and (:interesId is null or i.id = :interesId) and (:habilidadId is null or h.id = :habilidadId) order by p.id")
    List<Perfil> buscar(@Param("universidadId") Long universidadId, @Param("carrera") String carrera, @Param("ciclo") Integer ciclo, @Param("interesId") Long interesId, @Param("habilidadId") Long habilidadId);
}
