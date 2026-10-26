package com.utp.quesale.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Credenciales para iniciar sesión.
 *
 * @param correo correo institucional
 * @param password contraseña en texto plano
 */
public record LoginRequest(@NotBlank String correo, @NotBlank String password) {
}
