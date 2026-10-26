package com.utp.quesale.dao;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.utp.quesale.model.*;

/**
 * Acceso a datos de cuenta.
 */
public interface CuentaDao {

    /**
     * Guarda o actualiza una cuenta.
     */
    Cuenta guardar(Cuenta cuenta);

    /**
     * Busca una cuenta por su identificador.
     */
    Optional<Cuenta> buscarPorId(Long id);

    /**
     * Busca una cuenta por su correo.
     */
    Optional<Cuenta> buscarPorCorreo(String correo);

    /**
     * Indica si ya existe una cuenta con ese correo.
     */
    boolean existePorCorreo(String correo);
}
