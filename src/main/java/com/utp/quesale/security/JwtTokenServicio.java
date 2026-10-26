package com.utp.quesale.security;

import com.google.common.base.Preconditions;
import com.utp.quesale.model.Cuenta;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

/**
 * Emite tokens JWT firmados con HMAC-SHA256.
 */
public class JwtTokenServicio implements TokenServicio {

    private static final String EMISOR = "quesale-backend";

    private final JwtEncoder codificador;
    private final Duration vigencia;

    /**
     * Crea el servicio con el codificador de tokens y la vigencia de cada token.
     *
     * @param codificador codificador que firma los tokens
     * @param vigencia tiempo de vida de cada token
     */
    public JwtTokenServicio(JwtEncoder codificador, Duration vigencia) {
        this.codificador = codificador;
        this.vigencia = vigencia;
    }

    @Override
    public TokenEmitido emitir(Cuenta cuenta, Long estudianteId) {
        Preconditions.checkNotNull(cuenta, "La cuenta es obligatoria");
        Preconditions.checkNotNull(cuenta.getId(), "La cuenta debe estar guardada");
        Preconditions.checkNotNull(cuenta.getRol(), "La cuenta debe tener rol");
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(vigencia))
                .subject(String.valueOf(cuenta.getId()))
                .claim("rol", cuenta.getRol().name())
                .claim("estudianteId", estudianteId)
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        String valor = codificador.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
        return new TokenEmitido(valor, vigencia.toSeconds());
    }
}
