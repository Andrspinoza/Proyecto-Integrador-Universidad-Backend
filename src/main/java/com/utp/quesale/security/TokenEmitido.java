package com.utp.quesale.security;

/**
 * Token de acceso emitido para un usuario.
 *
 * @param valor cadena JWT firmada
 * @param expiraEnSegundos vigencia del token en segundos
 */
public record TokenEmitido(String valor, long expiraEnSegundos) {
}
