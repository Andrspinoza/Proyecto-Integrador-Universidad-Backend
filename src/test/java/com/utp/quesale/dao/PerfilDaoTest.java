package com.utp.quesale.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Habilidad;
import com.utp.quesale.model.Interes;
import com.utp.quesale.model.Perfil;
import com.utp.quesale.model.Universidad;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PerfilDaoTest extends DaoPruebaBase {

    private Universidad utp;
    private Universidad upc;
    private Interes java;
    private Habilidad backend;

    @BeforeEach
    void datos() {
        utp = universidad("UTP", "utp.edu.pe");
        upc = universidad("UPC", "upc.edu.pe");
        java = new Interes();
        java.setNombre("Java");
        java = intereses.guardar(java);
        backend = new Habilidad();
        backend.setNombre("Backend");
        backend = habilidades.guardar(backend);

        Estudiante ana = estudiante(utp, "ana@utp.edu.pe", "Ana");
        Perfil perfilAna = perfil(ana, "Ingenieria de Sistemas", 7);
        perfilAna.getIntereses().add(java);
        perfilAna.getHabilidades().add(backend);
        perfiles.guardar(perfilAna);

        Estudiante bruno = estudiante(utp, "bruno@utp.edu.pe", "Bruno");
        perfil(bruno, "Administracion", 5);

        Estudiante carla = estudiante(upc, "carla@upc.edu.pe", "Carla");
        perfil(carla, "Ingenieria de Software", 7);
        em.flush();
        em.clear();
    }

    @Test
    void sinFiltrosDevuelveTodosLosPerfiles() {
        assertThat(perfiles.buscar(null, null, null, null, null)).hasSize(3);
    }

    @Test
    void filtraPorUniversidad() {
        assertThat(perfiles.buscar(utp.getId(), null, null, null, null)).hasSize(2);
    }

    @Test
    void filtraPorCarreraSinDistinguirMayusculasNiPosicion() {
        List<Perfil> resultado = perfiles.buscar(null, "ingenieria", null, null, null);

        assertThat(resultado).hasSize(2);
    }

    @Test
    void filtraPorCiclo() {
        assertThat(perfiles.buscar(null, null, 7, null, null)).hasSize(2);
    }

    @Test
    void filtraPorInteres() {
        List<Perfil> resultado = perfiles.buscar(null, null, null, java.getId(), null);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getEstudiante().getNombres()).isEqualTo("Ana");
    }

    @Test
    void filtraPorHabilidad() {
        assertThat(perfiles.buscar(null, null, null, null, backend.getId())).hasSize(1);
    }

    @Test
    void combinaVariosFiltros() {
        assertThat(perfiles.buscar(utp.getId(), "sistemas", 7, java.getId(), backend.getId())).hasSize(1);
        assertThat(perfiles.buscar(upc.getId(), "sistemas", 7, null, null)).isEmpty();
    }

    @Test
    void encuentraElPerfilDeUnEstudiante() {
        Estudiante ana = estudiantes.buscarPorCuentaId(cuentas.buscarPorCorreo("ana@utp.edu.pe").orElseThrow().getId()).orElseThrow();

        assertThat(perfiles.buscarPorEstudianteId(ana.getId())).isPresent();
    }
}
