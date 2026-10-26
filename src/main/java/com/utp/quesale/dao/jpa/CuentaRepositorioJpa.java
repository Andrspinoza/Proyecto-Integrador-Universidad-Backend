package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.utp.quesale.model.*;

/**
 * Repositorio de Spring Data para cuenta; lo usa CuentaDao.
 */
public interface CuentaRepositorioJpa extends JpaRepository<Cuenta, Long> {

    Optional<Cuenta> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}
