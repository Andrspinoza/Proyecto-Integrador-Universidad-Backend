package com.utp.quesale.dao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.utp.quesale.model.Cuenta;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class CuentaYUniversidadDaoTest extends DaoPruebaBase {

    @Test
    void encuentraUnaUniversidadPorElDominioDeSuCorreo() {
        universidad("UTP", "utp.edu.pe");

        assertThat(universidades.buscarPorDominioCorreo("utp.edu.pe")).isPresent();
        assertThat(universidades.buscarPorDominioCorreo("otra.edu.pe")).isEmpty();
    }

    @Test
    void indicaSiYaExisteUnaUniversidadConElMismoNombre() {
        universidad("UTP", "utp.edu.pe");

        assertThat(universidades.existePorNombre("UTP")).isTrue();
        assertThat(universidades.existePorNombre("UPC")).isFalse();
    }

    @Test
    void encuentraUnaCuentaPorCorreo() {
        cuenta("ana@utp.edu.pe");

        assertThat(cuentas.buscarPorCorreo("ana@utp.edu.pe")).isPresent();
        assertThat(cuentas.existePorCorreo("ana@utp.edu.pe")).isTrue();
        assertThat(cuentas.existePorCorreo("nadie@utp.edu.pe")).isFalse();
    }

    @Test
    void noPermiteDosCuentasConElMismoCorreo() {
        cuenta("ana@utp.edu.pe");
        Cuenta repetida = new Cuenta();
        repetida.setCorreo("ana@utp.edu.pe");
        repetida.setPasswordHash("hash");
        repetida.setRol(com.utp.quesale.model.Rol.ESTUDIANTE);
        repetida.setActiva(true);
        repetida.setCreadaEn(java.time.Instant.now());

        assertThatThrownBy(() -> {
            cuentas.guardar(repetida);
            em.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
}
