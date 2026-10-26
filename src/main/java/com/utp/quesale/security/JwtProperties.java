package com.utp.quesale.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración del token JWT leída de las propiedades de la aplicación.
 *
 * @param jwtSecret secreto de firma; debe venir de una variable de entorno
 * @param jwtExpiracion vigencia de cada token
 */
@ConfigurationProperties(prefix = "app.seguridad")
public record JwtProperties(String jwtSecret, Duration jwtExpiracion) {

    private static final int LONGITUD_MINIMA = 32;

    public JwtProperties {
        if (jwtSecret == null || jwtSecret.getBytes(StandardCharsets.UTF_8).length < LONGITUD_MINIMA) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos " + LONGITUD_MINIMA
                    + " bytes y definirse como variable de entorno");
        }
        if (jwtExpiracion == null) {
            jwtExpiracion = Duration.ofHours(2);
        }
    }
}
