package com.utp.quesale.service;

import com.utp.quesale.dto.ArchivoGenerado;

/**
 * Reportes descargables de los meetups.
 */
public interface ReporteService {

    /**
     * Genera el Excel con los participantes de un meetup; solo el organizador puede pedirlo.
     *
     * @param organizadorId quien solicita el reporte
     * @param meetupId meetup a exportar
     * @return archivo .xlsx con su nombre sugerido
     */
    ArchivoGenerado participantesExcel(Long organizadorId, Long meetupId);
}
