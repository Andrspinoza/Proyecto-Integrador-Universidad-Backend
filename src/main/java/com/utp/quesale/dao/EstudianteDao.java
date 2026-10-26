package com.utp.quesale.dao;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.utp.quesale.model.*;

/**
 * Acceso a datos de estudiante.
 */
public interface EstudianteDao {

    /**
     * Guarda o actualiza un estudiante.
     */
    Estudiante guardar(Estudiante estudiante);

    /**
     * Busca un estudiante por su identificador.
     */
    Optional<Estudiante> buscarPorId(Long id);

    /**
     * Busca el estudiante asociado a una cuenta.
     */
    Optional<Estudiante> buscarPorCuentaId(Long cuentaId);
}
