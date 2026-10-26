package com.utp.quesale.service.impl;

import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.MeetupDao;
import com.utp.quesale.dao.ParticipacionDao;
import com.utp.quesale.dto.MeetupRequest;
import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.exception.AccesoDenegadoException;
import com.utp.quesale.exception.RecursoNoEncontradoException;
import com.utp.quesale.exception.ReglaNegocioException;
import com.utp.quesale.mapper.MeetupMapper;
import com.utp.quesale.model.EstadoMeetup;
import com.utp.quesale.model.EstadoParticipacion;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Meetup;
import com.utp.quesale.model.TipoMeetup;
import com.utp.quesale.service.MeetupService;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link MeetupService}: solo el organizador modifica o cancela y el cupo nunca baja de los
 * participantes ya confirmados.
 */
@Service
@Transactional
public class MeetupServiceImpl implements MeetupService {

    private static final Logger AUDITORIA = LoggerFactory.getLogger("auditoria");

    private final MeetupDao meetups;
    private final EstudianteDao estudiantes;
    private final ParticipacionDao participaciones;

    /**
     * Crea el servicio con sus colaboradores.
     *
     * @param meetups acceso a meetups
     * @param estudiantes acceso a estudiantes
     * @param participaciones acceso a participaciones
     */
    public MeetupServiceImpl(MeetupDao meetups, EstudianteDao estudiantes, ParticipacionDao participaciones) {
        this.meetups = meetups;
        this.estudiantes = estudiantes;
        this.participaciones = participaciones;
    }

    @Override
    public MeetupRespuesta crear(Long estudianteId, MeetupRequest solicitud) {
        Estudiante organizador = estudiantes.buscarPorId(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estudiante no encontrado"));
        validarFecha(solicitud);
        Meetup meetup = new Meetup();
        meetup.setOrganizador(organizador);
        meetup.setUniversidad(organizador.getUniversidad());
        meetup.setEstado(EstadoMeetup.PROGRAMADO);
        meetup.setCreadoEn(Instant.now());
        aplicar(meetup, solicitud);
        meetup = meetups.guardar(meetup);
        AUDITORIA.info("meetup creado meetupId={} organizadorId={}", meetup.getId(), estudianteId);
        return respuesta(meetup, estudianteId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MeetupRespuesta> listar(Long estudianteId, TipoMeetup tipo, Long universidadId, String texto) {
        return meetups.buscar(tipo, EstadoMeetup.PROGRAMADO, universidadId, StringUtils.trimToNull(texto),
                        LocalDateTime.now()).stream()
                .map(m -> respuesta(m, estudianteId))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MeetupRespuesta> organizados(Long estudianteId) {
        return meetups.listarPorOrganizador(estudianteId).stream()
                .map(m -> respuesta(m, estudianteId))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MeetupRespuesta obtener(Long estudianteId, Long meetupId) {
        return respuesta(buscar(meetupId), estudianteId);
    }

    @Override
    public MeetupRespuesta actualizar(Long estudianteId, Long meetupId, MeetupRequest solicitud) {
        Meetup meetup = buscar(meetupId);
        exigirOrganizador(meetup, estudianteId);
        if (meetup.getEstado() != EstadoMeetup.PROGRAMADO) {
            throw new ReglaNegocioException("Solo se puede modificar un meetup programado");
        }
        validarFecha(solicitud);
        long confirmados = participaciones.contarPorMeetupYEstado(meetupId, EstadoParticipacion.CONFIRMADA);
        if (solicitud.cupoMaximo() < confirmados) {
            throw new ReglaNegocioException("El cupo no puede ser menor a los " + confirmados
                    + " participantes ya confirmados");
        }
        aplicar(meetup, solicitud);
        return respuesta(meetups.guardar(meetup), estudianteId);
    }

    @Override
    public MeetupRespuesta cancelar(Long estudianteId, Long meetupId) {
        Meetup meetup = buscar(meetupId);
        exigirOrganizador(meetup, estudianteId);
        if (meetup.getEstado() == EstadoMeetup.CANCELADO) {
            throw new ReglaNegocioException("El meetup ya esta cancelado");
        }
        meetup.setEstado(EstadoMeetup.CANCELADO);
        AUDITORIA.info("meetup cancelado meetupId={} organizadorId={}", meetupId, estudianteId);
        return respuesta(meetups.guardar(meetup), estudianteId);
    }

    private Meetup buscar(Long meetupId) {
        return meetups.buscarPorId(meetupId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Meetup no encontrado"));
    }

    private void exigirOrganizador(Meetup meetup, Long estudianteId) {
        if (!meetup.getOrganizador().getId().equals(estudianteId)) {
            throw new AccesoDenegadoException("Solo el organizador puede realizar esta accion");
        }
    }

    private void validarFecha(MeetupRequest solicitud) {
        if (!solicitud.fechaHora().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("La fecha del meetup debe ser futura");
        }
    }

    private void aplicar(Meetup meetup, MeetupRequest solicitud) {
        meetup.setTitulo(StringUtils.normalizeSpace(solicitud.titulo()));
        meetup.setDescripcion(StringUtils.trimToNull(solicitud.descripcion()));
        meetup.setTipo(solicitud.tipo());
        meetup.setFechaHora(solicitud.fechaHora());
        meetup.setLugar(StringUtils.normalizeSpace(solicitud.lugar()));
        meetup.setCupoMaximo(solicitud.cupoMaximo());
    }

    private MeetupRespuesta respuesta(Meetup meetup, Long estudianteId) {
        long confirmados = participaciones.contarPorMeetupYEstado(meetup.getId(), EstadoParticipacion.CONFIRMADA);
        EstadoParticipacion propia = participaciones.buscarPorEstudianteYMeetup(estudianteId, meetup.getId())
                .map(p -> p.getEstado())
                .orElse(null);
        return MeetupMapper.respuesta(meetup, confirmados, estudianteId, propia);
    }
}
