package com.utp.quesale.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.utp.quesale.dao.ConexionDao;
import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dto.ConexionRespuesta;
import com.utp.quesale.exception.AccesoDenegadoException;
import com.utp.quesale.exception.RecursoNoEncontradoException;
import com.utp.quesale.exception.ReglaNegocioException;
import com.utp.quesale.model.Conexion;
import com.utp.quesale.model.EstadoConexion;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Universidad;
import com.utp.quesale.service.impl.ConexionServiceImpl;
import java.time.Instant;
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
class ConexionServiceTest {

    @Mock
    private ConexionDao conexiones;
    @Mock
    private EstudianteDao estudiantes;

    private ConexionService servicio;
    private Estudiante ana;
    private Estudiante luis;

    @BeforeEach
    void preparar() {
        servicio = new ConexionServiceImpl(conexiones, estudiantes);
        Universidad utp = new Universidad();
        utp.setId(1L);
        utp.setNombre("UTP");
        ana = estudiante(1L, "Ana", utp);
        luis = estudiante(2L, "Luis", utp);
        when(estudiantes.buscarPorId(1L)).thenReturn(Optional.of(ana));
        when(estudiantes.buscarPorId(2L)).thenReturn(Optional.of(luis));
        when(conexiones.guardar(any(Conexion.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Estudiante estudiante(Long id, String nombres, Universidad universidad) {
        Estudiante e = new Estudiante();
        e.setId(id);
        e.setNombres(nombres);
        e.setApellidos("Prueba");
        e.setUniversidad(universidad);
        return e;
    }

    private Conexion conexion(Long id, Estudiante solicitante, Estudiante destinatario, EstadoConexion estado) {
        Conexion c = new Conexion();
        c.setId(id);
        c.setSolicitante(solicitante);
        c.setDestinatario(destinatario);
        c.setEstado(estado);
        c.setCreadaEn(Instant.now());
        return c;
    }

    @Test
    void enviaUnaSolicitudPendiente() {
        ConexionRespuesta respuesta = servicio.solicitar(1L, 2L);

        assertThat(respuesta.estado()).isEqualTo(EstadoConexion.PENDIENTE);
        assertThat(respuesta.estudianteId()).isEqualTo(2L);
        assertThat(respuesta.enviadaPorMi()).isTrue();
    }

    @Test
    void noPermiteConectarseConUnoMismo() {
        assertThatThrownBy(() -> servicio.solicitar(1L, 1L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void fallaSiElDestinatarioNoExiste() {
        when(estudiantes.buscarPorId(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.solicitar(1L, 9L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void noPermiteSolicitarSiYaHayUnaSolicitudPendienteEnCualquierSentido() {
        when(conexiones.buscarEntre(1L, 2L))
                .thenReturn(Optional.of(conexion(7L, luis, ana, EstadoConexion.PENDIENTE)));

        assertThatThrownBy(() -> servicio.solicitar(1L, 2L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void noPermiteSolicitarSiYaSonContactos() {
        when(conexiones.buscarEntre(1L, 2L))
                .thenReturn(Optional.of(conexion(7L, ana, luis, EstadoConexion.ACEPTADA)));

        assertThatThrownBy(() -> servicio.solicitar(1L, 2L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void permiteSolicitarDeNuevoTrasUnaCancelacion() {
        Conexion previa = conexion(7L, ana, luis, EstadoConexion.CANCELADA);
        when(conexiones.buscarEntre(1L, 2L)).thenReturn(Optional.of(previa));

        ConexionRespuesta respuesta = servicio.solicitar(1L, 2L);

        assertThat(respuesta.id()).isEqualTo(7L);
        assertThat(respuesta.estado()).isEqualTo(EstadoConexion.PENDIENTE);
    }

    @Test
    void elDestinatarioAceptaLaSolicitud() {
        when(conexiones.buscarPorId(7L))
                .thenReturn(Optional.of(conexion(7L, ana, luis, EstadoConexion.PENDIENTE)));

        ConexionRespuesta respuesta = servicio.responder(2L, 7L, true);

        assertThat(respuesta.estado()).isEqualTo(EstadoConexion.ACEPTADA);
        assertThat(respuesta.estudianteId()).isEqualTo(1L);
    }

    @Test
    void elDestinatarioRechazaLaSolicitud() {
        when(conexiones.buscarPorId(7L))
                .thenReturn(Optional.of(conexion(7L, ana, luis, EstadoConexion.PENDIENTE)));

        assertThat(servicio.responder(2L, 7L, false).estado()).isEqualTo(EstadoConexion.RECHAZADA);
    }

    @Test
    void soloElDestinatarioPuedeResponder() {
        when(conexiones.buscarPorId(7L))
                .thenReturn(Optional.of(conexion(7L, ana, luis, EstadoConexion.PENDIENTE)));

        assertThatThrownBy(() -> servicio.responder(1L, 7L, true)).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void soloSePuedeResponderUnaSolicitudPendiente() {
        when(conexiones.buscarPorId(7L))
                .thenReturn(Optional.of(conexion(7L, ana, luis, EstadoConexion.ACEPTADA)));

        assertThatThrownBy(() -> servicio.responder(2L, 7L, false)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void elSolicitanteCancelaSuSolicitudPendiente() {
        when(conexiones.buscarPorId(7L))
                .thenReturn(Optional.of(conexion(7L, ana, luis, EstadoConexion.PENDIENTE)));

        assertThat(servicio.cancelar(1L, 7L).estado()).isEqualTo(EstadoConexion.CANCELADA);
    }

    @Test
    void soloElSolicitantePuedeCancelar() {
        when(conexiones.buscarPorId(7L))
                .thenReturn(Optional.of(conexion(7L, ana, luis, EstadoConexion.PENDIENTE)));

        assertThatThrownBy(() -> servicio.cancelar(2L, 7L)).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void losContactosMuestranSiempreALaOtraPersona() {
        when(conexiones.listarAceptadasDe(1L)).thenReturn(List.of(
                conexion(7L, ana, luis, EstadoConexion.ACEPTADA),
                conexion(8L, luis, ana, EstadoConexion.ACEPTADA)));

        assertThat(servicio.contactos(1L)).extracting(ConexionRespuesta::estudianteId).containsExactly(2L, 2L);
    }

    @Test
    void listaLasSolicitudesRecibidasYEnviadasPendientes() {
        when(conexiones.listarPorDestinatarioYEstado(1L, EstadoConexion.PENDIENTE))
                .thenReturn(List.of(conexion(7L, luis, ana, EstadoConexion.PENDIENTE)));
        when(conexiones.listarEnviadasPor(1L)).thenReturn(List.of(
                conexion(8L, ana, luis, EstadoConexion.PENDIENTE),
                conexion(9L, ana, luis, EstadoConexion.ACEPTADA)));

        assertThat(servicio.recibidas(1L)).extracting(ConexionRespuesta::enviadaPorMi).containsExactly(false);
        assertThat(servicio.enviadas(1L)).extracting(ConexionRespuesta::id).containsExactly(8L);
    }
}
