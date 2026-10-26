package com.utp.quesale.dao;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.utp.quesale.model.*;

/**
 * Acceso a datos de habilidad.
 */
public interface HabilidadDao {

    /**
     * Guarda o actualiza una habilidad.
     */
    Habilidad guardar(Habilidad habilidad);

    /**
     * Busca una habilidad por su identificador.
     */
    Optional<Habilidad> buscarPorId(Long id);

    /**
     * Lista todas las habilidades.
     */
    List<Habilidad> listar();

    /**
     * Busca habilidades por sus identificadores.
     */
    List<Habilidad> buscarPorIds(Collection<Long> ids);
}
