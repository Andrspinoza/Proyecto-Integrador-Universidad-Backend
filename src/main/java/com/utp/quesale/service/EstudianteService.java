package com.utp.quesale.service;

import com.utp.quesale.dto.PerfilRespuesta;
import java.util.List;

/**
 * Búsqueda de estudiantes por universidad, carrera, ciclo, intereses y habilidades.
 */
public interface EstudianteService {

    /**
     * Busca perfiles públicos aplicando los filtros no nulos; nunca incluye al solicitante.
     *
     * @param solicitanteId quien busca
     * @param universidadId universidad del estudiante
     * @param carrera texto contenido en la carrera
     * @param ciclo ciclo exacto
     * @param interesId interés que debe tener
     * @param habilidadId habilidad que debe tener
     * @return hasta 50 perfiles
     */
    List<PerfilRespuesta> buscar(Long solicitanteId, Long universidadId, String carrera, Integer ciclo,
                                 Long interesId, Long habilidadId);
}
