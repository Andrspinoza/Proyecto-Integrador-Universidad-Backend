package com.utp.quesale.service;

import com.utp.quesale.dto.ItemCatalogo;
import com.utp.quesale.dto.PerfilRequest;
import com.utp.quesale.dto.PerfilRespuesta;
import java.util.List;

/**
 * Casos de uso del perfil y de los catálogos de intereses y habilidades.
 */
public interface PerfilService {

    /**
     * Devuelve el perfil propio; si aún no existe lo crea vacío y público.
     *
     * @param estudianteId estudiante autenticado
     * @return perfil completo
     */
    PerfilRespuesta obtenerPropio(Long estudianteId);

    /**
     * Actualiza el perfil propio.
     *
     * @param estudianteId estudiante autenticado
     * @param solicitud nuevos datos
     * @return perfil actualizado
     */
    PerfilRespuesta actualizar(Long estudianteId, PerfilRequest solicitud);

    /**
     * Consulta el perfil de otro estudiante respetando su visibilidad.
     *
     * @param solicitanteId quien consulta
     * @param estudianteId dueño del perfil
     * @return perfil completo si es público o propio, vista reducida si es privado
     */
    PerfilRespuesta verDe(Long solicitanteId, Long estudianteId);

    /**
     * Lista los intereses disponibles.
     *
     * @return intereses ordenados por nombre
     */
    List<ItemCatalogo> intereses();

    /**
     * Lista las habilidades disponibles.
     *
     * @return habilidades ordenadas por nombre
     */
    List<ItemCatalogo> habilidades();
}
