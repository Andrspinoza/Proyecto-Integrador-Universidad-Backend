package com.utp.quesale.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.utp.quesale.model.EstadoMeetup;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Meetup;
import com.utp.quesale.model.TipoMeetup;
import com.utp.quesale.model.Universidad;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MeetupDaoTest extends DaoPruebaBase {

    private Universidad utp;
    private Estudiante ana;
    private Estudiante carla;
    private final LocalDateTime base = LocalDateTime.of(2026, 10, 30, 18, 0);

    @BeforeEach
    void datos() {
        utp = universidad("UTP", "utp.edu.pe");
        Universidad upc = universidad("UPC", "upc.edu.pe");
        ana = estudiante(utp, "ana@utp.edu.pe", "Ana");
        carla = estudiante(upc, "carla@upc.edu.pe", "Carla");
        meetup(ana, "Repaso de Base de Datos", TipoMeetup.ACADEMICO, base, 10);
        meetup(ana, "Cafe de integracion", TipoMeetup.SOCIAL, base.plusDays(1), 20);
        Meetup cancelado = meetup(carla, "Taller de Power BI", TipoMeetup.ACADEMICO, base.plusDays(2), 15);
        cancelado.setEstado(EstadoMeetup.CANCELADO);
        meetups.guardar(cancelado);
        em.flush();
        em.clear();
    }

    @Test
    void sinFiltrosListaTodosOrdenadosPorFecha() {
        List<Meetup> todos = meetups.buscar(null, null, null, null, null);

        assertThat(todos).extracting(Meetup::getTitulo)
                .containsExactly("Repaso de Base de Datos", "Cafe de integracion", "Taller de Power BI");
    }

    @Test
    void filtraPorTipo() {
        assertThat(meetups.buscar(TipoMeetup.SOCIAL, null, null, null, null)).hasSize(1);
    }

    @Test
    void filtraPorEstado() {
        assertThat(meetups.buscar(null, EstadoMeetup.CANCELADO, null, null, null)).hasSize(1);
    }

    @Test
    void filtraPorUniversidad() {
        assertThat(meetups.buscar(null, null, utp.getId(), null, null)).hasSize(2);
    }

    @Test
    void filtraPorTextoEnElTituloSinDistinguirMayusculas() {
        assertThat(meetups.buscar(null, null, null, "base de datos", null)).hasSize(1);
    }

    @Test
    void filtraPorFechaDesde() {
        assertThat(meetups.buscar(null, null, null, null, base.plusDays(1))).hasSize(2);
    }

    @Test
    void listaLosMeetupsDeUnOrganizador() {
        assertThat(meetups.listarPorOrganizador(ana.getId())).hasSize(2);
        assertThat(meetups.listarPorOrganizador(carla.getId())).hasSize(1);
    }
}
