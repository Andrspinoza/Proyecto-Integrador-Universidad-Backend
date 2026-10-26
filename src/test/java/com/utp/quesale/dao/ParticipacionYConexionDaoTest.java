package com.utp.quesale.dao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.utp.quesale.model.Conexion;
import com.utp.quesale.model.EstadoConexion;
import com.utp.quesale.model.EstadoParticipacion;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Meetup;
import com.utp.quesale.model.Participacion;
import com.utp.quesale.model.TipoMeetup;
import com.utp.quesale.model.Universidad;
import java.time.Instant;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class ParticipacionYConexionDaoTest extends DaoPruebaBase {

    private Estudiante ana;
    private Estudiante bruno;
    private Estudiante carla;
    private Meetup repaso;

    @BeforeEach
    void datos() {
        Universidad utp = universidad("UTP", "utp.edu.pe");
        ana = estudiante(utp, "ana@utp.edu.pe", "Ana");
        bruno = estudiante(utp, "bruno@utp.edu.pe", "Bruno");
        carla = estudiante(utp, "carla@utp.edu.pe", "Carla");
        repaso = meetup(ana, "Repaso", TipoMeetup.ACADEMICO, LocalDateTime.of(2026, 10, 30, 18, 0), 10);
    }

    private Participacion participacion(Estudiante e, EstadoParticipacion estado) {
        Participacion p = new Participacion();
        p.setEstudiante(e);
        p.setMeetup(repaso);
        p.setEstado(estado);
        p.setRegistradaEn(Instant.now());
        return participaciones.guardar(p);
    }

    private Conexion conexion(Estudiante de, Estudiante a, EstadoConexion estado) {
        Conexion c = new Conexion();
        c.setSolicitante(de);
        c.setDestinatario(a);
        c.setEstado(estado);
        c.setCreadaEn(Instant.now());
        return conexiones.guardar(c);
    }

    @Test
    void cuentaLasParticipacionesPorEstado() {
        participacion(ana, EstadoParticipacion.CONFIRMADA);
        participacion(bruno, EstadoParticipacion.CONFIRMADA);
        participacion(carla, EstadoParticipacion.SOLICITADA);

        assertThat(participaciones.contarPorMeetupYEstado(repaso.getId(), EstadoParticipacion.CONFIRMADA)).isEqualTo(2);
        assertThat(participaciones.contarPorMeetupYEstado(repaso.getId(), EstadoParticipacion.SOLICITADA)).isEqualTo(1);
    }

    @Test
    void encuentraLaParticipacionDeUnEstudianteEnUnMeetup() {
        participacion(bruno, EstadoParticipacion.SOLICITADA);

        assertThat(participaciones.buscarPorEstudianteYMeetup(bruno.getId(), repaso.getId())).isPresent();
        assertThat(participaciones.buscarPorEstudianteYMeetup(carla.getId(), repaso.getId())).isEmpty();
    }

    @Test
    void noPermiteQueUnEstudianteParticipeDosVecesEnElMismoMeetup() {
        participacion(bruno, EstadoParticipacion.SOLICITADA);

        assertThatThrownBy(() -> {
            participacion(bruno, EstadoParticipacion.CONFIRMADA);
            em.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void listaLasParticipacionesPorMeetupYPorEstudiante() {
        participacion(bruno, EstadoParticipacion.SOLICITADA);
        participacion(carla, EstadoParticipacion.CONFIRMADA);

        assertThat(participaciones.listarPorMeetup(repaso.getId())).hasSize(2);
        assertThat(participaciones.listarPorEstudiante(bruno.getId())).hasSize(1);
    }

    @Test
    void encuentraLaConexionEntreDosEstudiantesEnCualquierSentido() {
        conexion(ana, bruno, EstadoConexion.PENDIENTE);

        assertThat(conexiones.buscarEntre(ana.getId(), bruno.getId())).isPresent();
        assertThat(conexiones.buscarEntre(bruno.getId(), ana.getId())).isPresent();
        assertThat(conexiones.buscarEntre(ana.getId(), carla.getId())).isEmpty();
    }

    @Test
    void listaLasSolicitudesRecibidasEnUnEstado() {
        conexion(ana, carla, EstadoConexion.PENDIENTE);
        conexion(bruno, carla, EstadoConexion.PENDIENTE);
        conexion(ana, bruno, EstadoConexion.ACEPTADA);

        assertThat(conexiones.listarPorDestinatarioYEstado(carla.getId(), EstadoConexion.PENDIENTE)).hasSize(2);
    }

    @Test
    void listaLasConexionesAceptadasSinImportarQuienSolicito() {
        conexion(ana, bruno, EstadoConexion.ACEPTADA);
        conexion(carla, ana, EstadoConexion.ACEPTADA);
        conexion(bruno, carla, EstadoConexion.PENDIENTE);

        assertThat(conexiones.listarAceptadasDe(ana.getId())).hasSize(2);
        assertThat(conexiones.listarAceptadasDe(carla.getId())).hasSize(1);
    }

    @Test
    void listaLasSolicitudesEnviadasPorUnEstudiante() {
        conexion(ana, bruno, EstadoConexion.PENDIENTE);
        conexion(ana, carla, EstadoConexion.PENDIENTE);

        assertThat(conexiones.listarEnviadasPor(ana.getId())).hasSize(2);
    }
}
