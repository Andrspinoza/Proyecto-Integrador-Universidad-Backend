package com.utp.quesale.service.impl;

import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.MeetupDao;
import com.utp.quesale.dao.ParticipacionDao;
import com.utp.quesale.dto.MeetupRequest;
import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.model.TipoMeetup;
import com.utp.quesale.service.MeetupService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link MeetupService}.
 */
@Service
public class MeetupServiceImpl implements MeetupService {

    /**
     * Crea el servicio con sus colaboradores.
     *
     * @param meetups acceso a meetups
     * @param estudiantes acceso a estudiantes
     * @param participaciones acceso a participaciones
     */
    public MeetupServiceImpl(MeetupDao meetups, EstudianteDao estudiantes, ParticipacionDao participaciones) {
    }

    @Override
    public MeetupRespuesta crear(Long estudianteId, MeetupRequest solicitud) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<MeetupRespuesta> listar(Long estudianteId, TipoMeetup tipo, Long universidadId, String texto) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<MeetupRespuesta> organizados(Long estudianteId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public MeetupRespuesta obtener(Long estudianteId, Long meetupId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public MeetupRespuesta actualizar(Long estudianteId, Long meetupId, MeetupRequest solicitud) {
        throw new UnsupportedOperationException();
    }

    @Override
    public MeetupRespuesta cancelar(Long estudianteId, Long meetupId) {
        throw new UnsupportedOperationException();
    }
}
