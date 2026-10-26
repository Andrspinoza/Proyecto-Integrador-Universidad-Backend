package com.utp.quesale.dto;

import com.utp.quesale.model.EstadoConexion;
import java.time.Instant;

/**
 * Conexión vista desde un estudiante, con los datos de la otra persona.
 *
 * @param id identificador de la conexión
 * @param estudianteId identificador de la otra persona
 * @param nombres nombres de la otra persona
 * @param apellidos apellidos de la otra persona
 * @param universidad universidad de la otra persona
 * @param estado estado de la conexión
 * @param enviadaPorMi verdadero si la solicitud la envió quien consulta
 * @param creadaEn momento en que se creó la solicitud
 */
public record ConexionRespuesta(Long id, Long estudianteId, String nombres, String apellidos, String universidad,
                                EstadoConexion estado, boolean enviadaPorMi, Instant creadaEn) {
}
