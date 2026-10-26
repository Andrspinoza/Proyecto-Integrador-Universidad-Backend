package com.utp.quesale.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class JwtPropertiesTest {

    @Test
    void aceptaUnSecretoDeAlMenos32Bytes() {
        JwtProperties p = new JwtProperties("0123456789abcdef0123456789abcdef", Duration.ofMinutes(30));

        assertThat(p.jwtSecret()).hasSize(32);
    }

    @Test
    void rechazaUnSecretoCorto() {
        assertThatThrownBy(() -> new JwtProperties("corto", Duration.ofMinutes(30)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET");
    }

    @Test
    void rechazaUnSecretoVacioONulo() {
        assertThatThrownBy(() -> new JwtProperties("", Duration.ofMinutes(30))).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new JwtProperties(null, Duration.ofMinutes(30))).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void usaUnaVigenciaPorDefectoSiNoSeConfigura() {
        JwtProperties p = new JwtProperties("0123456789abcdef0123456789abcdef", null);

        assertThat(p.jwtExpiracion()).isEqualTo(Duration.ofHours(2));
    }
}
