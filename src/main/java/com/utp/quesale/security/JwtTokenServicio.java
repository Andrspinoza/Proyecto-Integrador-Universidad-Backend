package com.utp.quesale.security;

import com.utp.quesale.model.Cuenta;
import java.time.Duration;
import org.springframework.security.oauth2.jwt.JwtEncoder;

/**
 * Emite tokens JWT firmados con HMAC-SHA256.
 */
public class JwtTokenServicio implements TokenServicio {

    public JwtTokenServicio(JwtEncoder codificador, Duration vigencia) {
    }

    @Override
    public TokenEmitido emitir(Cuenta cuenta, Long estudianteId) {
        throw new UnsupportedOperationException();
    }
}
