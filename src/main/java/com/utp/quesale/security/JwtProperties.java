package com.utp.quesale.security;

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
}
