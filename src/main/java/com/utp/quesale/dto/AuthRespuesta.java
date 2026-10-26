package com.utp.quesale.dto;

/**
 * Respuesta de registro e inicio de sesión.
 *
 * @param token token de acceso JWT
 * @param tipo esquema de autorización, siempre Bearer
 * @param expiraEnSegundos vigencia del token en segundos
 * @param usuario datos del usuario autenticado
 */
public record AuthRespuesta(String token, String tipo, long expiraEnSegundos, UsuarioRespuesta usuario) {
}
