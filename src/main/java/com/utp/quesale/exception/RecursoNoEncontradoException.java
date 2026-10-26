package com.utp.quesale.exception;

/**
 * Se lanza cuando un recurso solicitado no existe (respuesta 404).
 */
public class RecursoNoEncontradoException extends RuntimeException {

    /**
     * Crea la excepción con el mensaje que verá el cliente.
     *
     * @param mensaje descripción del recurso que no se encontró
     */
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
