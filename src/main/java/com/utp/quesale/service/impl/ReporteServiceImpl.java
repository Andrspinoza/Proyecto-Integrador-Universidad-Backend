package com.utp.quesale.service.impl;

import com.utp.quesale.dto.ArchivoGenerado;
import com.utp.quesale.service.MeetupService;
import com.utp.quesale.service.ParticipacionService;
import com.utp.quesale.service.ReporteService;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link ReporteService}.
 */
@Service
public class ReporteServiceImpl implements ReporteService {

    /**
     * Crea el servicio con sus colaboradores.
     *
     * @param participaciones servicio de participación
     * @param meetups servicio de meetups
     */
    public ReporteServiceImpl(ParticipacionService participaciones, MeetupService meetups) {
    }

    @Override
    public ArchivoGenerado participantesExcel(Long organizadorId, Long meetupId) {
        throw new UnsupportedOperationException();
    }
}
