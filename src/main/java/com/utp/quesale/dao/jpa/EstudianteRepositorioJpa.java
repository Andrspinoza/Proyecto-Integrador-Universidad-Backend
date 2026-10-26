package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.utp.quesale.model.*;

/**
 * Repositorio de Spring Data para estudiante; lo usa EstudianteDao.
 */
public interface EstudianteRepositorioJpa extends JpaRepository<Estudiante, Long> {

    Optional<Estudiante> findByCuentaId(Long cuentaId);
}
