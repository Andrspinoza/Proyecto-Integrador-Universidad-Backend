package com.utp.quesale.dao;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.utp.quesale.model.*;

/**
 * Acceso a datos de perfil.
 */
public interface PerfilDao {

    /**
     * Guarda o actualiza un perfil.
     */
    Perfil guardar(Perfil perfil);

    /**
     * Busca el perfil de un estudiante.
     */
    Optional<Perfil> buscarPorEstudianteId(Long estudianteId);

    /**
     * Busca perfiles aplicando los filtros no nulos.
     */
    List<Perfil> buscar(Long universidadId, String carrera, Integer ciclo, Long interesId, Long habilidadId);
}
