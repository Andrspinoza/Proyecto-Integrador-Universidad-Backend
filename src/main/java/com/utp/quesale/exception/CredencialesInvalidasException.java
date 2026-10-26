package com.utp.quesale.exception;

/**
 * Se lanza cuando el correo o la contraseña no son válidos (respuesta 401).
 */
public class CredencialesInvalidasException extends RuntimeException {

    /** Crea la excepción con un mensaje genérico que no revela qué dato falló. */
    public CredencialesInvalidasException() {
        super("Credenciales invalidas");
    }
}
