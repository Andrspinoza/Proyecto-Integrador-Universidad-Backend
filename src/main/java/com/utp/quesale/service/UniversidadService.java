package com.utp.quesale.service;

import com.utp.quesale.dto.UniversidadRespuesta;
import java.util.List;

/**
 * Consulta de las universidades registradas.
 */
public interface UniversidadService {

    /**
     * Lista todas las universidades, ordenadas por nombre.
     *
     * @return universidades registradas
     */
    List<UniversidadRespuesta> listar();
}
