package com.utp.quesale.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Solicitud de conexión hacia otro estudiante.
 *
 * @param destinatarioId estudiante al que se envía la solicitud
 */
public record ConexionRequest(@NotNull Long destinatarioId) {
}
