package com.utp.quesale.service.impl;

import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.MeetupDao;
import com.utp.quesale.dao.ParticipacionDao;
import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.dto.ParticipacionRespuesta;
import com.utp.quesale.dto.ParticipanteRespuesta;
import com.utp.quesale.service.ParticipacionService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link ParticipacionService}.
 */
@Service
public class ParticipacionServiceImpl implements ParticipacionService {

    /**
     * Crea el servicio con sus colaboradores.
     *
     * @param participaciones acceso a participaciones
     * @param meetups acceso a meetups
     * @param estudiantes acceso a estudiantes
     */
    public ParticipacionServiceImpl(ParticipacionDao participaciones, MeetupDao meetups, EstudianteDao estudiantes) {
    }

    @Override
    public ParticipacionRespuesta solicitar(Long estudianteId, Long meetupId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ParticipacionRespuesta decidir(Long organizadorId, Long participacionId, boolean aprobar) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ParticipacionRespuesta retirar(Long estudianteId, Long meetupId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<ParticipanteRespuesta> participantes(Long organizadorId, Long meetupId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<MeetupRespuesta> misParticipaciones(Long estudianteId) {
        throw new UnsupportedOperationException();
    }
}
