package com.utp.quesale.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.utp.quesale.model.Cuenta;
import com.utp.quesale.model.Rol;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class JwtTokenServicioTest {

    private static final String SECRETO = "secreto-de-prueba-con-mas-de-32-bytes!!";

    private JwtTokenServicio servicio;
    private JwtDecoder decodificador;
    private Cuenta cuenta;

    private static SecretKey clave(String secreto) {
        return new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    private static JwtDecoder decodificador(String secreto) {
        return NimbusJwtDecoder.withSecretKey(clave(secreto)).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @BeforeEach
    void preparar() {
        servicio = new JwtTokenServicio(new NimbusJwtEncoder(new ImmutableSecret<>(clave(SECRETO))), Duration.ofMinutes(30));
        decodificador = decodificador(SECRETO);
        cuenta = new Cuenta();
        cuenta.setId(5L);
        cuenta.setCorreo("ana@utp.edu.pe");
        cuenta.setRol(Rol.ESTUDIANTE);
    }

    @Test
    void emiteUnTokenQueSeDecodificaConElMismoSecreto() {
        TokenEmitido token = servicio.emitir(cuenta, 9L);

        Jwt jwt = decodificador.decode(token.valor());

        assertThat(jwt.getSubject()).isEqualTo("5");
    }

    @Test
    void incluyeElRolYElEstudianteEnLosClaims() {
        Jwt jwt = decodificador.decode(servicio.emitir(cuenta, 9L).valor());

        assertThat(jwt.getClaimAsString("rol")).isEqualTo("ESTUDIANTE");
        assertThat(jwt.<Long>getClaim("estudianteId")).isEqualTo(9L);
    }

    @Test
    void nuncaIncluyeLaContrasenaNiElHashEnElToken() {
        cuenta.setPasswordHash("{bcrypt}no-debe-salir");

        Jwt jwt = decodificador.decode(servicio.emitir(cuenta, 9L).valor());

        assertThat(jwt.getClaims().toString()).doesNotContain("bcrypt").doesNotContain("no-debe-salir");
    }

    @Test
    void expiraSegunLaVigenciaConfigurada() {
        TokenEmitido token = servicio.emitir(cuenta, 9L);
        Jwt jwt = decodificador.decode(token.valor());

        assertThat(token.expiraEnSegundos()).isEqualTo(1800);
        assertThat(jwt.getExpiresAt()).isAfter(Instant.now().plusSeconds(1700)).isBefore(Instant.now().plusSeconds(1900));
    }

    @Test
    void unTokenFirmadoConOtroSecretoSeRechaza() {
        String token = servicio.emitir(cuenta, 9L).valor();

        assertThatThrownBy(() -> decodificador("otro-secreto-distinto-de-32-bytes-o-mas!").decode(token))
                .isInstanceOf(BadJwtException.class);
    }
}
