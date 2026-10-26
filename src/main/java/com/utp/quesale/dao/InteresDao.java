package com.utp.quesale.dao;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.utp.quesale.model.*;

/**
 * Acceso a datos de interes.
 */
public interface InteresDao {

    /**
     * Guarda o actualiza un interés.
     */
    Interes guardar(Interes interes);

    /**
     * Busca un interés por su identificador.
     */
    Optional<Interes> buscarPorId(Long id);

    /**
     * Lista todos los intereses.
     */
    List<Interes> listar();

    /**
     * Busca intereses por sus identificadores.
     */
    List<Interes> buscarPorIds(Collection<Long> ids);
}
