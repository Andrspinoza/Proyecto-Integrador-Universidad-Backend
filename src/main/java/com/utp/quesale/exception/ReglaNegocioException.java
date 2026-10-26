package com.utp.quesale.exception;

/**
 * Se lanza cuando una operación viola una regla de negocio (respuesta 409).
 */
public class ReglaNegocioException extends RuntimeException {

    /**
     * Crea la excepción con el mensaje que verá el cliente.
     *
     * @param mensaje descripción de la regla incumplida
     */
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
