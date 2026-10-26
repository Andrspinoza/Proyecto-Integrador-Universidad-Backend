package com.utp.quesale.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.MeetupDao;
import com.utp.quesale.dao.ParticipacionDao;
import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.dto.ParticipacionRespuesta;
import com.utp.quesale.dto.ParticipanteRespuesta;
import com.utp.quesale.exception.AccesoDenegadoException;
import com.utp.quesale.exception.RecursoNoEncontradoException;
import com.utp.quesale.exception.ReglaNegocioException;
import com.utp.quesale.model.EstadoMeetup;
import com.utp.quesale.model.EstadoParticipacion;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Meetup;
import com.utp.quesale.model.Participacion;
import com.utp.quesale.model.TipoMeetup;
import com.utp.quesale.model.Universidad;
import com.utp.quesale.service.impl.ParticipacionServiceImpl;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ParticipacionServiceTest {

    @Mock
    private ParticipacionDao participaciones;
    @Mock
    private MeetupDao meetups;
    @Mock
    private EstudianteDao estudiantes;

    private ParticipacionService servicio;
    private Estudiante ana;
    private Estudiante luis;
    private Meetup meetup;

    @BeforeEach
    void preparar() {
        servicio = new ParticipacionServiceImpl(participaciones, meetups, estudiantes);
        Universidad utp = new Universidad();
        utp.setId(1L);
        utp.setNombre("UTP");
        ana = estudiante(1L, "Ana", utp);
        luis = estudiante(2L, "Luis", utp);
        meetup = new Meetup();
        meetup.setId(5L);
        meetup.setTitulo("Estudio");
        meetup.setTipo(TipoMeetup.ACADEMICO);
        meetup.setFechaHora(LocalDateTime.now().plusDays(2));
        meetup.setLugar("Biblioteca");
        meetup.setCupoMaximo(2);
        meetup.setEstado(EstadoMeetup.PROGRAMADO);
        meetup.setOrganizador(ana);
        meetup.setUniversidad(utp);
        when(estudiantes.buscarPorId(1L)).thenReturn(Optional.of(ana));
        when(estudiantes.buscarPorId(2L)).thenReturn(Optional.of(luis));
        when(meetups.buscarPorId(5L)).thenReturn(Optional.of(meetup));
        when(participaciones.guardar(any(Participacion.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Estudiante estudiante(Long id, String nombres, Universidad universidad) {
        Estudiante e = new Estudiante();
        e.setId(id);
        e.setNombres(nombres);
        e.setApellidos("Prueba");
        e.setUniversidad(universidad);
        return e;
    }

    private Participacion participacion(Long id, Estudiante dueno, EstadoParticipacion estado) {
        Participacion p = new Participacion();
        p.setId(id);
        p.setEstudiante(dueno);
        p.setMeetup(meetup);
        p.setEstado(estado);
        p.setRegistradaEn(Instant.now());
        return p;
    }

    @Test
    void solicitaParticiparYQuedaEnEstadoSolicitada() {
        ParticipacionRespuesta respuesta = servicio.solicitar(2L, 5L);

        assertThat(respuesta.estado()).isEqualTo(EstadoParticipacion.SOLICITADA);
        assertThat(respuesta.meetupId()).isEqualTo(5L);
    }

    @Test
    void elOrganizadorNoPuedeSolicitarEnSuPropioMeetup() {
        assertThatThrownBy(() -> servicio.solicitar(1L, 5L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void noPermiteSolicitarEnUnMeetupCancelado() {
        meetup.setEstado(EstadoMeetup.CANCELADO);

        assertThatThrownBy(() -> servicio.solicitar(2L, 5L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void noPermiteSolicitarDosVeces() {
        when(participaciones.buscarPorEstudianteYMeetup(2L, 5L))
                .thenReturn(Optional.of(participacion(9L, luis, EstadoParticipacion.SOLICITADA)));

        assertThatThrownBy(() -> servicio.solicitar(2L, 5L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void noPermiteSolicitarSiElCupoEstaLleno() {
        when(participaciones.contarPorMeetupYEstado(5L, EstadoParticipacion.CONFIRMADA)).thenReturn(2L);

        assertThatThrownBy(() -> servicio.solicitar(2L, 5L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void quienSeRetiroPuedeVolverASolicitar() {
        Participacion previa = participacion(9L, luis, EstadoParticipacion.RETIRADA);
        when(participaciones.buscarPorEstudianteYMeetup(2L, 5L)).thenReturn(Optional.of(previa));

        ParticipacionRespuesta respuesta = servicio.solicitar(2L, 5L);

        assertThat(respuesta.id()).isEqualTo(9L);
        assertThat(respuesta.estado()).isEqualTo(EstadoParticipacion.SOLICITADA);
    }

    @Test
    void quienFueRechazadoNoPuedeVolverASolicitar() {
        when(participaciones.buscarPorEstudianteYMeetup(2L, 5L))
                .thenReturn(Optional.of(participacion(9L, luis, EstadoParticipacion.RECHAZADA)));

        assertThatThrownBy(() -> servicio.solicitar(2L, 5L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void elOrganizadorApruebaUnaSolicitud() {
        when(participaciones.buscarPorId(9L))
                .thenReturn(Optional.of(participacion(9L, luis, EstadoParticipacion.SOLICITADA)));

        ParticipacionRespuesta respuesta = servicio.decidir(1L, 9L, true);

        assertThat(respuesta.estado()).isEqualTo(EstadoParticipacion.CONFIRMADA);
    }

    @Test
    void elOrganizadorRechazaUnaSolicitud() {
        when(participaciones.buscarPorId(9L))
                .thenReturn(Optional.of(participacion(9L, luis, EstadoParticipacion.SOLICITADA)));

        assertThat(servicio.decidir(1L, 9L, false).estado()).isEqualTo(EstadoParticipacion.RECHAZADA);
    }

    @Test
    void noSePuedeAprobarSiElCupoYaSeCompleto() {
        Participacion solicitud = participacion(9L, luis, EstadoParticipacion.SOLICITADA);
        when(participaciones.buscarPorId(9L)).thenReturn(Optional.of(solicitud));
        when(participaciones.contarPorMeetupYEstado(5L, EstadoParticipacion.CONFIRMADA)).thenReturn(2L);

        assertThatThrownBy(() -> servicio.decidir(1L, 9L, true)).isInstanceOf(ReglaNegocioException.class);
        assertThat(solicitud.getEstado()).isEqualTo(EstadoParticipacion.SOLICITADA);
    }

    @Test
    void soloElOrganizadorPuedeDecidir() {
        when(participaciones.buscarPorId(9L))
                .thenReturn(Optional.of(participacion(9L, luis, EstadoParticipacion.SOLICITADA)));

        assertThatThrownBy(() -> servicio.decidir(2L, 9L, true)).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void soloSePuedeDecidirUnaSolicitudPendiente() {
        when(participaciones.buscarPorId(9L))
                .thenReturn(Optional.of(participacion(9L, luis, EstadoParticipacion.CONFIRMADA)));

        assertThatThrownBy(() -> servicio.decidir(1L, 9L, false)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void decidirUnaSolicitudInexistenteDevuelveNoEncontrado() {
        when(participaciones.buscarPorId(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.decidir(1L, 77L, true)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void elParticipanteSePuedeRetirar() {
        Participacion propia = participacion(9L, luis, EstadoParticipacion.CONFIRMADA);
        when(participaciones.buscarPorEstudianteYMeetup(2L, 5L)).thenReturn(Optional.of(propia));

        assertThat(servicio.retirar(2L, 5L).estado()).isEqualTo(EstadoParticipacion.RETIRADA);
    }

    @Test
    void retirarseSinParticiparDevuelveNoEncontrado() {
        assertThatThrownBy(() -> servicio.retirar(2L, 5L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void noSePuedeRetirarQuienYaFueRechazado() {
        when(participaciones.buscarPorEstudianteYMeetup(2L, 5L))
                .thenReturn(Optional.of(participacion(9L, luis, EstadoParticipacion.RECHAZADA)));

        assertThatThrownBy(() -> servicio.retirar(2L, 5L)).isInstanceOf(ReglaNegocioException.class);
        verify(participaciones, never()).guardar(any());
    }

    @Test
    void soloElOrganizadorVeLosParticipantes() {
        when(participaciones.listarPorMeetup(5L))
                .thenReturn(List.of(participacion(9L, luis, EstadoParticipacion.SOLICITADA)));

        assertThatThrownBy(() -> servicio.participantes(2L, 5L)).isInstanceOf(AccesoDenegadoException.class);
        List<ParticipanteRespuesta> lista = servicio.participantes(1L, 5L);
        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).nombres()).isEqualTo("Luis");
    }

    @Test
    void listaLosMeetupsConParticipacionActivaDelEstudiante() {
        when(participaciones.listarPorEstudiante(2L)).thenReturn(List.of(
                participacion(9L, luis, EstadoParticipacion.CONFIRMADA),
                participacion(10L, luis, EstadoParticipacion.RETIRADA)));

        List<MeetupRespuesta> lista = servicio.misParticipaciones(2L);

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).miParticipacion()).isEqualTo(EstadoParticipacion.CONFIRMADA);
    }
}
