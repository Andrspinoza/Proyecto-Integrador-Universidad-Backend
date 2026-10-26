package com.utp.quesale.dto;

/**
 * Datos públicos de una universidad.
 *
 * @param id identificador
 * @param nombre nombre de la universidad
 * @param dominioCorreo dominio de su correo institucional
 */
public record UniversidadRespuesta(Long id, String nombre, String dominioCorreo) {
}
