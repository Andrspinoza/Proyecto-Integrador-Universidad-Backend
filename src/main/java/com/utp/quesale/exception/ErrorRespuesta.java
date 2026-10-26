package com.utp.quesale.exception;

import java.time.Instant;
import java.util.List;

/**
 * Cuerpo uniforme de las respuestas de error de la API.
 *
 * @param estado codigo HTTP
 * @param mensaje descripción breve del error
 * @param detalles detalles adicionales, por ejemplo errores de validación por campo
 * @param fecha instante en que se produjo el error
 * @param requestId identificador de la petición para rastrearla en el log
 */
public record ErrorRespuesta(int estado, String mensaje, List<String> detalles, Instant fecha, String requestId) {
}
