package com.utp.quesale.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.MeetupDao;
import com.utp.quesale.dao.ParticipacionDao;
import com.utp.quesale.dto.MeetupRequest;
import com.utp.quesale.dto.MeetupRespuesta;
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
import com.utp.quesale.service.impl.MeetupServiceImpl;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MeetupServiceTest {

    @Mock
    private MeetupDao meetups;
    @Mock
    private EstudianteDao estudiantes;
    @Mock
    private ParticipacionDao participaciones;

    private MeetupService servicio;
    private Estudiante ana;
    private Estudiante luis;
    private Universidad utp;

    @BeforeEach
    void preparar() {
        servicio = new MeetupServiceImpl(meetups, estudiantes, participaciones);
        utp = new Universidad();
        utp.setId(1L);
        utp.setNombre("UTP");
        ana = estudiante(1L, "Ana");
        luis = estudiante(2L, "Luis");
        when(estudiantes.buscarPorId(1L)).thenReturn(Optional.of(ana));
        when(estudiantes.buscarPorId(2L)).thenReturn(Optional.of(luis));
        when(meetups.guardar(any(Meetup.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Estudiante estudiante(Long id, String nombres) {
        Estudiante e = new Estudiante();
        e.setId(id);
        e.setNombres(nombres);
        e.setApellidos("Prueba");
        e.setUniversidad(utp);
        return e;
    }

    private Meetup meetup(Long id, Estudiante organizador, EstadoMeetup estado) {
        Meetup m = new Meetup();
        m.setId(id);
        m.setTitulo("Estudio de calculo");
        m.setTipo(TipoMeetup.ACADEMICO);
        m.setFechaHora(LocalDateTime.now().plusDays(3));
        m.setLugar("Biblioteca");
        m.setCupoMaximo(5);
        m.setEstado(estado);
        m.setOrganizador(organizador);
        m.setUniversidad(utp);
        return m;
    }

    private MeetupRequest solicitud(LocalDateTime fecha, int cupo) {
        return new MeetupRequest("Hackathon", "Equipos de cuatro", TipoMeetup.SOCIAL, fecha, "Campus", cupo);
    }

    @Test
    void creaUnMeetupProgramadoConElOrganizadorYSuUniversidad() {
        MeetupRespuesta respuesta = servicio.crear(1L, solicitud(LocalDateTime.now().plusDays(2), 10));

        ArgumentCaptor<Meetup> captura = ArgumentCaptor.forClass(Meetup.class);
        verify(meetups).guardar(captura.capture());
        assertThat(captura.getValue().getEstado()).isEqualTo(EstadoMeetup.PROGRAMADO);
        assertThat(captura.getValue().getOrganizador()).isSameAs(ana);
        assertThat(captura.getValue().getUniversidad()).isSameAs(utp);
        assertThat(respuesta.esOrganizador()).isTrue();
        assertThat(respuesta.cupoMaximo()).isEqualTo(10);
    }

    @Test
    void rechazaUnaFechaPasada() {
        assertThatThrownBy(() -> servicio.crear(1L, solicitud(LocalDateTime.now().minusHours(1), 10)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void obtenerUnMeetupInexistenteFallaConNoEncontrado() {
        when(meetups.buscarPorId(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.obtener(1L, 77L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void laRespuestaIncluyeLosConfirmadosYLaParticipacionDelUsuario() {
        Meetup m = meetup(5L, ana, EstadoMeetup.PROGRAMADO);
        Participacion propia = new Participacion();
        propia.setEstado(EstadoParticipacion.SOLICITADA);
        when(meetups.buscarPorId(5L)).thenReturn(Optional.of(m));
        when(participaciones.contarPorMeetupYEstado(5L, EstadoParticipacion.CONFIRMADA)).thenReturn(3L);
        when(participaciones.buscarPorEstudianteYMeetup(2L, 5L)).thenReturn(Optional.of(propia));

        MeetupRespuesta respuesta = servicio.obtener(2L, 5L);

        assertThat(respuesta.confirmados()).isEqualTo(3L);
        assertThat(respuesta.miParticipacion()).isEqualTo(EstadoParticipacion.SOLICITADA);
        assertThat(respuesta.esOrganizador()).isFalse();
    }

    @Test
    void soloElOrganizadorPuedeActualizar() {
        when(meetups.buscarPorId(5L)).thenReturn(Optional.of(meetup(5L, ana, EstadoMeetup.PROGRAMADO)));

        assertThatThrownBy(() -> servicio.actualizar(2L, 5L, solicitud(LocalDateTime.now().plusDays(2), 10)))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void actualizaLosDatosDelMeetup() {
        Meetup m = meetup(5L, ana, EstadoMeetup.PROGRAMADO);
        when(meetups.buscarPorId(5L)).thenReturn(Optional.of(m));

        MeetupRespuesta respuesta = servicio.actualizar(1L, 5L, solicitud(LocalDateTime.now().plusDays(2), 12));

        assertThat(respuesta.titulo()).isEqualTo("Hackathon");
        assertThat(respuesta.cupoMaximo()).isEqualTo(12);
        assertThat(respuesta.tipo()).isEqualTo(TipoMeetup.SOCIAL);
    }

    @Test
    void noPermiteBajarElCupoPorDebajoDeLosConfirmados() {
        when(meetups.buscarPorId(5L)).thenReturn(Optional.of(meetup(5L, ana, EstadoMeetup.PROGRAMADO)));
        when(participaciones.contarPorMeetupYEstado(5L, EstadoParticipacion.CONFIRMADA)).thenReturn(4L);

        assertThatThrownBy(() -> servicio.actualizar(1L, 5L, solicitud(LocalDateTime.now().plusDays(2), 3)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void noPermiteModificarUnMeetupCancelado() {
        when(meetups.buscarPorId(5L)).thenReturn(Optional.of(meetup(5L, ana, EstadoMeetup.CANCELADO)));

        assertThatThrownBy(() -> servicio.actualizar(1L, 5L, solicitud(LocalDateTime.now().plusDays(2), 10)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void elOrganizadorCancelaSuMeetup() {
        Meetup m = meetup(5L, ana, EstadoMeetup.PROGRAMADO);
        when(meetups.buscarPorId(5L)).thenReturn(Optional.of(m));

        MeetupRespuesta respuesta = servicio.cancelar(1L, 5L);

        assertThat(respuesta.estado()).isEqualTo(EstadoMeetup.CANCELADO);
        assertThat(m.getEstado()).isEqualTo(EstadoMeetup.CANCELADO);
    }

    @Test
    void unNoOrganizadorNoPuedeCancelar() {
        Meetup m = meetup(5L, ana, EstadoMeetup.PROGRAMADO);
        when(meetups.buscarPorId(5L)).thenReturn(Optional.of(m));

        assertThatThrownBy(() -> servicio.cancelar(2L, 5L)).isInstanceOf(AccesoDenegadoException.class);
        assertThat(m.getEstado()).isEqualTo(EstadoMeetup.PROGRAMADO);
    }

    @Test
    void cancelarUnMeetupYaCanceladoEsUnConflicto() {
        when(meetups.buscarPorId(5L)).thenReturn(Optional.of(meetup(5L, ana, EstadoMeetup.CANCELADO)));

        assertThatThrownBy(() -> servicio.cancelar(1L, 5L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void listaSoloMeetupsProgramadosConLosFiltrosRecibidos() {
        when(meetups.buscar(eq(TipoMeetup.SOCIAL), eq(EstadoMeetup.PROGRAMADO), eq(1L), eq("cafe"), any()))
                .thenReturn(List.of(meetup(5L, ana, EstadoMeetup.PROGRAMADO)));

        assertThat(servicio.listar(2L, TipoMeetup.SOCIAL, 1L, " cafe ")).hasSize(1);
    }

    @Test
    void listaLosMeetupsOrganizadosPorElEstudiante() {
        when(meetups.listarPorOrganizador(1L)).thenReturn(List.of(meetup(5L, ana, EstadoMeetup.CANCELADO)));

        assertThat(servicio.organizados(1L)).extracting(MeetupRespuesta::estado)
                .containsExactly(EstadoMeetup.CANCELADO);
    }
}
