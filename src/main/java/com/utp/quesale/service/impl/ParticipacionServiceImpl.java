package com.utp.quesale.service.impl;

import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.MeetupDao;
import com.utp.quesale.dao.ParticipacionDao;
import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.dto.ParticipacionRespuesta;
import com.utp.quesale.dto.ParticipanteRespuesta;
import com.utp.quesale.exception.AccesoDenegadoException;
import com.utp.quesale.exception.RecursoNoEncontradoException;
import com.utp.quesale.exception.ReglaNegocioException;
import com.utp.quesale.mapper.MeetupMapper;
import com.utp.quesale.model.EstadoMeetup;
import com.utp.quesale.model.EstadoParticipacion;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Meetup;
import com.utp.quesale.model.Participacion;
import com.utp.quesale.service.ParticipacionService;
import java.time.Instant;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link ParticipacionService}: el cupo se comprueba al solicitar y al aprobar, y solo el
 * organizador resuelve las solicitudes.
 */
@Service
@Transactional
public class ParticipacionServiceImpl implements ParticipacionService {

    private static final Logger AUDITORIA = LoggerFactory.getLogger("auditoria");
    private static final Set<EstadoParticipacion> ACTIVAS =
            EnumSet.of(EstadoParticipacion.SOLICITADA, EstadoParticipacion.CONFIRMADA);

    private final ParticipacionDao participaciones;
    private final MeetupDao meetups;
    private final EstudianteDao estudiantes;

    /**
     * Crea el servicio con sus colaboradores.
     *
     * @param participaciones acceso a participaciones
     * @param meetups acceso a meetups
     * @param estudiantes acceso a estudiantes
     */
    public ParticipacionServiceImpl(ParticipacionDao participaciones, MeetupDao meetups, EstudianteDao estudiantes) {
        this.participaciones = participaciones;
        this.meetups = meetups;
        this.estudiantes = estudiantes;
    }

    @Override
    public ParticipacionRespuesta solicitar(Long estudianteId, Long meetupId) {
        Meetup meetup = meetup(meetupId);
        Estudiante estudiante = estudiantes.buscarPorId(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estudiante no encontrado"));
        if (meetup.getEstado() != EstadoMeetup.PROGRAMADO) {
            throw new ReglaNegocioException("El meetup no esta disponible");
        }
        if (meetup.getOrganizador().getId().equals(estudianteId)) {
            throw new ReglaNegocioException("El organizador no puede solicitar participar en su propio meetup");
        }
        Optional<Participacion> previa = participaciones.buscarPorEstudianteYMeetup(estudianteId, meetupId);
        if (previa.isPresent() && previa.get().getEstado() != EstadoParticipacion.RETIRADA) {
            throw new ReglaNegocioException(previa.get().getEstado() == EstadoParticipacion.RECHAZADA
                    ? "El organizador rechazo tu solicitud" : "Ya tienes una participacion en este meetup");
        }
        if (confirmados(meetup) >= meetup.getCupoMaximo()) {
            throw new ReglaNegocioException("El meetup no tiene cupo disponible");
        }
        Participacion participacion = previa.orElseGet(Participacion::new);
        participacion.setEstudiante(estudiante);
        participacion.setMeetup(meetup);
        participacion.setEstado(EstadoParticipacion.SOLICITADA);
        participacion.setRegistradaEn(Instant.now());
        participacion = participaciones.guardar(participacion);
        AUDITORIA.info("participacion solicitada meetupId={} estudianteId={}", meetupId, estudianteId);
        return respuesta(participacion);
    }

    @Override
    public ParticipacionRespuesta decidir(Long organizadorId, Long participacionId, boolean aprobar) {
        Participacion participacion = participaciones.buscarPorId(participacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada"));
        Meetup meetup = participacion.getMeetup();
        exigirOrganizador(meetup, organizadorId);
        if (participacion.getEstado() != EstadoParticipacion.SOLICITADA) {
            throw new ReglaNegocioException("La solicitud ya fue resuelta o retirada");
        }
        if (aprobar && confirmados(meetup) >= meetup.getCupoMaximo()) {
            throw new ReglaNegocioException("El meetup ya completo su cupo");
        }
        participacion.setEstado(aprobar ? EstadoParticipacion.CONFIRMADA : EstadoParticipacion.RECHAZADA);
        AUDITORIA.info("solicitud resuelta participacionId={} aprobada={}", participacionId, aprobar);
        return respuesta(participaciones.guardar(participacion));
    }

    @Override
    public ParticipacionRespuesta retirar(Long estudianteId, Long meetupId) {
        Participacion participacion = participaciones.buscarPorEstudianteYMeetup(estudianteId, meetupId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No participas en este meetup"));
        if (!ACTIVAS.contains(participacion.getEstado())) {
            throw new ReglaNegocioException("No tienes una participacion activa en este meetup");
        }
        participacion.setEstado(EstadoParticipacion.RETIRADA);
        return respuesta(participaciones.guardar(participacion));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParticipanteRespuesta> participantes(Long organizadorId, Long meetupId) {
        exigirOrganizador(meetup(meetupId), organizadorId);
        return participaciones.listarPorMeetup(meetupId).stream()
                .sorted(Comparator.comparing(Participacion::getRegistradaEn))
                .map(p -> new ParticipanteRespuesta(p.getId(), p.getEstudiante().getId(),
                        p.getEstudiante().getNombres(), p.getEstudiante().getApellidos(),
                        p.getEstudiante().getUniversidad().getNombre(), p.getEstado(), p.getRegistradaEn()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MeetupRespuesta> misParticipaciones(Long estudianteId) {
        return participaciones.listarPorEstudiante(estudianteId).stream()
                .filter(p -> ACTIVAS.contains(p.getEstado()))
                .sorted(Comparator.comparing(p -> p.getMeetup().getFechaHora()))
                .map(p -> MeetupMapper.respuesta(p.getMeetup(), confirmados(p.getMeetup()), estudianteId,
                        p.getEstado()))
                .toList();
    }

    private Meetup meetup(Long meetupId) {
        return meetups.buscarPorId(meetupId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Meetup no encontrado"));
    }

    private void exigirOrganizador(Meetup meetup, Long estudianteId) {
        if (!meetup.getOrganizador().getId().equals(estudianteId)) {
            throw new AccesoDenegadoException("Solo el organizador puede realizar esta accion");
        }
    }

    private long confirmados(Meetup meetup) {
        return participaciones.contarPorMeetupYEstado(meetup.getId(), EstadoParticipacion.CONFIRMADA);
    }

    private ParticipacionRespuesta respuesta(Participacion participacion) {
        return new ParticipacionRespuesta(participacion.getId(), participacion.getMeetup().getId(),
                participacion.getEstado());
    }
}
