package com.utp.quesale.dto;

import com.utp.quesale.model.Rol;

/**
 * Datos públicos del usuario autenticado.
 *
 * @param estudianteId identificador del estudiante
 * @param correo correo institucional
 * @param nombres nombres
 * @param apellidos apellidos
 * @param universidadId identificador de la universidad
 * @param universidad nombre de la universidad
 * @param rol rol de seguridad
 */
public record UsuarioRespuesta(Long estudianteId, String correo, String nombres, String apellidos,
                               Long universidadId, String universidad, Rol rol) {
}
