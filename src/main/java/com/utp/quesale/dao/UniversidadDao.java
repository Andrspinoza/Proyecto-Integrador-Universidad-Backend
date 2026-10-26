package com.utp.quesale.dao;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.utp.quesale.model.*;

/**
 * Acceso a datos de universidad.
 */
public interface UniversidadDao {

    /**
     * Guarda o actualiza una universidad.
     */
    Universidad guardar(Universidad universidad);

    /**
     * Busca una universidad por su identificador.
     */
    Optional<Universidad> buscarPorId(Long id);

    /**
     * Busca una universidad por el dominio de su correo institucional.
     */
    Optional<Universidad> buscarPorDominioCorreo(String dominio);

    /**
     * Lista todas las universidades.
     */
    List<Universidad> listar();

    /**
     * Indica si ya existe una universidad con ese nombre.
     */
    boolean existePorNombre(String nombre);
}
