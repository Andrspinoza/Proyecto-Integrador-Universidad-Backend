package com.utp.quesale.service.impl;

import com.utp.quesale.dto.ArchivoGenerado;
import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.dto.ParticipanteRespuesta;
import com.utp.quesale.service.MeetupService;
import com.utp.quesale.service.ParticipacionService;
import com.utp.quesale.service.ReporteService;
import com.utp.quesale.util.ExcelParticipantes;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link ReporteService}: la verificación del organizador la hace el servicio de participación.
 */
@Service
public class ReporteServiceImpl implements ReporteService {

    private final ParticipacionService participaciones;
    private final MeetupService meetups;

    /**
     * Crea el servicio con sus colaboradores.
     *
     * @param participaciones servicio de participación
     * @param meetups servicio de meetups
     */
    public ReporteServiceImpl(ParticipacionService participaciones, MeetupService meetups) {
        this.participaciones = participaciones;
        this.meetups = meetups;
    }

    @Override
    public ArchivoGenerado participantesExcel(Long organizadorId, Long meetupId) {
        MeetupRespuesta meetup = meetups.obtener(organizadorId, meetupId);
        List<ParticipanteRespuesta> participantes = participaciones.participantes(organizadorId, meetupId);
        return new ArchivoGenerado("participantes-meetup-" + meetupId + ".xlsx",
                ExcelParticipantes.generar(meetup.titulo(), participantes));
    }
}
