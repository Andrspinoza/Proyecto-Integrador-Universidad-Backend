package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.utp.quesale.model.*;

/**
 * Repositorio de Spring Data para universidad; lo usa UniversidadDao.
 */
public interface UniversidadRepositorioJpa extends JpaRepository<Universidad, Long> {

    Optional<Universidad> findByDominioCorreo(String dominio);

    boolean existsByNombre(String nombre);
}
