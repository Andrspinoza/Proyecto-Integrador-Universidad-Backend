package com.utp.quesale.exception;

/**
 * Se lanza cuando el usuario autenticado no tiene permiso sobre el recurso (respuesta 403).
 */
public class AccesoDenegadoException extends RuntimeException {

    /**
     * Crea la excepción con el mensaje que verá el cliente.
     *
     * @param mensaje motivo de la denegación
     */
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
