package com.utp.quesale.util;

import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Obtiene los datos del usuario autenticado a partir de su token.
 */
public final class Identidad {

    private Identidad() {
    }

    /**
     * Devuelve el identificador del estudiante dueño del token.
     *
     * @param jwt token validado
     * @return identificador del estudiante
     */
    public static Long estudianteId(Jwt jwt) {
        Number valor = jwt.getClaim("estudianteId");
        return valor.longValue();
    }
}
